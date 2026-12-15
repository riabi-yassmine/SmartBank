package com.smartbank.backend.service;

import com.smartbank.backend.dto.InsightsDto;
import com.smartbank.backend.entity.Account;
import com.smartbank.backend.entity.Category;
import com.smartbank.backend.entity.Transaction;
import com.smartbank.backend.entity.TransactionType;
import com.smartbank.backend.repository.BudgetRepository;
import com.smartbank.backend.repository.TransactionRepository;
import org.junit.jupiter.api.Test;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// CDC §6 : analyse des habitudes de dépenses et recommandations
class InsightServiceTest {

    private final TransactionRepository transactionRepository = mock(TransactionRepository.class);
    private final BudgetRepository budgetRepository = mock(BudgetRepository.class);
    private final InsightService service = new InsightService(transactionRepository, budgetRepository);

    private final YearMonth current = YearMonth.of(2026, 12);
    private final Account account = TestData.account(TestData.user(1), "1000.00");
    private final Category salary = TestData.category(1, "Salaire");
    private final Category food = TestData.category(2, "Alimentation");
    private final Category leisure = TestData.category(3, "Loisirs");

    @Test
    void computesAveragesSharesTrendsAndTips() {
        List<Transaction> txs = new ArrayList<>();
        long id = 1;
        for (int m = 1; m <= 6; m++) {
            YearMonth ym = current.minusMonths(m);
            txs.add(TestData.tx(id++, account, TransactionType.REVENU, "1000.00", ym.atDay(1), salary));
            txs.add(TestData.tx(id++, account, TransactionType.DEPENSE, "600.00", ym.atDay(5), food));
            // Loisirs : 100 par mois, puis 200 le mois dernier
            txs.add(TestData.tx(id++, account, TransactionType.DEPENSE, m == 1 ? "200.00" : "100.00", ym.atDay(9), leisure));
        }
        // Achat exceptionnel signalé par l'IA : exclu de l'analyse des habitudes
        Category other = TestData.category(4, "Autres");
        Transaction unusual = TestData.tx(id++, account, TransactionType.DEPENSE, "1500.00", current.minusMonths(2).atDay(3), other);
        unusual.setSuspicious(true);
        txs.add(unusual);
        // Dépense ponctuelle (un seul mois) : pas de budget suggéré
        txs.add(TestData.tx(id, account, TransactionType.DEPENSE, "240.00", current.minusMonths(1).atDay(20),
                TestData.category(5, "Éducation")));
        when(transactionRepository.search(eq(1L), any(), any(), eq(null), eq(null))).thenReturn(txs);
        when(budgetRepository.findByUserIdAndMonthOrderByIdAsc(anyLong(), anyString())).thenReturn(List.of());
        when(transactionRepository.findSuspiciousByUser(1L)).thenReturn(List.of());

        InsightsDto insights = service.insights(1L, current);

        assertThat(insights.monthsAnalyzed()).isEqualTo(3);
        assertThat(insights.monthlyIncome()).isEqualByComparingTo("1000.00");
        assertThat(insights.monthlyExpenses()).isEqualByComparingTo("813.33");
        assertThat(insights.savingsRate()).isEqualByComparingTo("18.7");
        assertThat(insights.categories()).extracting("category").containsExactly("Alimentation", "Loisirs", "Éducation");
        assertThat(insights.categories().get(1).changePercent()).isEqualByComparingTo("100.0");
        assertThat(insights.recommendations())
                .anyMatch(t -> t.startsWith("Alimentation représente"))
                .anyMatch(t -> t.contains("Loisirs ont augmenté de 100 %"))
                .anyMatch(t -> t.contains("Aucun budget n'est défini pour Alimentation"))
                .noneMatch(t -> t.contains("Autres"))
                .noneMatch(t -> t.contains("Aucun budget n'est défini pour Éducation"));
    }

    @Test
    void withoutHistoryExplainsThatDataIsMissing() {
        when(transactionRepository.search(eq(1L), any(), any(), eq(null), eq(null))).thenReturn(List.of());

        InsightsDto insights = service.insights(1L, current);

        assertThat(insights.monthsAnalyzed()).isZero();
        assertThat(insights.recommendations()).singleElement().asString().contains("Pas encore assez d'historique");
    }
}
