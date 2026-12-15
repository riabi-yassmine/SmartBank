package com.smartbank.backend.service;

import com.smartbank.backend.dto.ForecastDto;
import com.smartbank.backend.entity.Account;
import com.smartbank.backend.entity.Category;
import com.smartbank.backend.entity.Transaction;
import com.smartbank.backend.entity.TransactionType;
import com.smartbank.backend.exception.ApiException;
import com.smartbank.backend.repository.AccountRepository;
import com.smartbank.backend.repository.TransactionRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// US23 : prévision du solde et évaluation MAE / RMSE
class ForecastServiceTest {

    private final AccountRepository accountRepository = mock(AccountRepository.class);
    private final TransactionRepository transactionRepository = mock(TransactionRepository.class);
    private final ForecastService service = new ForecastService(accountRepository, transactionRepository);

    private final Account account = TestData.account(TestData.user(1), "1000.00");
    private final Category salary = TestData.category(1, "Salaire");
    private final Category food = TestData.category(2, "Alimentation");

    // Pour chaque mois clôturé (1 = mois précédent) : +1500 de salaire et une dépense
    private List<Transaction> history(int months, String expense) {
        List<Transaction> txs = new ArrayList<>();
        YearMonth now = YearMonth.now();
        for (int m = 1; m <= months; m++) {
            YearMonth ym = now.minusMonths(m);
            txs.add(TestData.tx(m * 10L, account, TransactionType.REVENU, "1500.00", ym.atDay(1), salary));
            txs.add(TestData.tx(m * 10L + 1, account, TransactionType.DEPENSE, expense, ym.atDay(10), food));
        }
        return txs;
    }

    private void given(List<Transaction> txs) {
        when(accountRepository.findByUserIdOrderByIdAsc(1L)).thenReturn(List.of(account));
        when(transactionRepository.search(eq(1L), any(), any(), eq(null), eq(null))).thenReturn(txs);
    }

    @Test
    void withoutAccountReturnsClearBadRequest() {
        when(accountRepository.findByUserIdOrderByIdAsc(1L)).thenReturn(List.of());

        assertThatThrownBy(() -> service.forecast(1L))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("Connectez d'abord un compte");
    }

    @Test
    void averageIgnoresMonthsBeforeFirstData() {
        // 3 mois de données à +1000 : la moyenne doit rester 1000, pas 500 (division par 6)
        given(history(3, "500.00"));

        ForecastDto f = service.forecast(1L);

        assertThat(f.forecasts()).hasSize(3);
        assertThat(f.forecasts().get(0).predictedBalance()).isEqualByComparingTo("2000.00");
        assertThat(f.forecasts().get(2).predictedBalance()).isEqualByComparingTo("4000.00");
        // Pas assez d'historique pour un backtest fiable
        assertThat(f.mae()).isNull();
        assertThat(f.rmse()).isNull();
        assertThat(f.evaluationSamples()).isZero();
    }

    @Test
    void stableHistoryGivesZeroError() {
        given(history(12, "400.00"));

        ForecastDto f = service.forecast(1L);

        assertThat(f.evaluationSamples()).isEqualTo(6);
        assertThat(f.mae()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(f.rmse()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(f.forecasts().get(0).predictedBalance()).isEqualByComparingTo("2100.00");
        assertThat(f.notice()).contains("Estimation indicative");
    }
}
