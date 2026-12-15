
package com.smartbank.backend.service;

import com.smartbank.backend.dto.ForecastDto;
import com.smartbank.backend.entity.Account;
import com.smartbank.backend.entity.Transaction;
import com.smartbank.backend.entity.TransactionType;
import com.smartbank.backend.repository.AccountRepository;
import com.smartbank.backend.repository.TransactionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ForecastService {

    private static final int HORIZON_MONTHS = 3;
    private static final int HISTORY_MONTHS = 6;
    private static final int EVALUATION_MONTHS = 6;

    private static final BigDecimal ZERO = BigDecimal.ZERO;

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public ForecastService(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional(readOnly = true)
    public ForecastDto forecast(Long userId) {

        List<Account> accounts =
                accountRepository.findByUserIdOrderByIdAsc(userId);

        if (accounts.isEmpty()) {
            throw new IllegalArgumentException(
                    "Aucun compte connecté pour cet utilisateur."
            );
        }

        String currency = accounts.get(0).getCurrency();

        if (accounts.stream().anyMatch(
                a -> !currency.equals(a.getCurrency()))) {
            throw new IllegalArgumentException(
                    "Les comptes doivent utiliser la même devise."
            );
        }

        BigDecimal currentBalance = accounts.stream()
                .map(Account::getBalance)
                .reduce(ZERO, BigDecimal::add);

        YearMonth currentMonth = YearMonth.now();
        YearMonth lastClosedMonth = currentMonth.minusMonths(1);

        // Période nécessaire pour le backtesting et la prévision.
        YearMonth firstEvaluationMonth =
                lastClosedMonth.minusMonths(EVALUATION_MONTHS - 1);

        YearMonth firstHistoryMonth =
                firstEvaluationMonth.minusMonths(HISTORY_MONTHS);

        LocalDate from = firstHistoryMonth.atDay(1);
        LocalDate to = lastClosedMonth.atEndOfMonth();

        List<Transaction> transactions =
                transactionRepository.search(
                        userId, from, to, null, null
                );

        // Calcul du flux net pour chaque mois.
        Map<YearMonth, BigDecimal> monthlyFlows = new HashMap<>();

        for (Transaction transaction : transactions) {

            YearMonth month = YearMonth.from(transaction.getDate());

            BigDecimal flow = monthlyFlows.getOrDefault(month, ZERO);

            if (transaction.getType() == TransactionType.REVENU) {
                flow = flow.add(transaction.getAmount());

            } else if (transaction.getType() == TransactionType.DEPENSE) {
                flow = flow.subtract(transaction.getAmount());
            }

            monthlyFlows.put(month, flow);
        }

        // Backtesting : chaque mois est prédit avec les 6 mois précédents.
        BigDecimal absoluteErrorSum = ZERO;
        BigDecimal squaredErrorSum = ZERO;

        for (int i = 0; i < EVALUATION_MONTHS; i++) {

            YearMonth targetMonth =
                    firstEvaluationMonth.plusMonths(i);

            BigDecimal trainingTotal = ZERO;

            for (int j = HISTORY_MONTHS; j >= 1; j--) {

                YearMonth historyMonth =
                        targetMonth.minusMonths(j);

                trainingTotal = trainingTotal.add(
                        monthlyFlows.getOrDefault(historyMonth, ZERO)
                );
            }

            BigDecimal predictedFlow = trainingTotal.divide(
                    BigDecimal.valueOf(HISTORY_MONTHS),
                    8,
                    RoundingMode.HALF_UP
            );

            BigDecimal actualFlow =
                    monthlyFlows.getOrDefault(targetMonth, ZERO);

            BigDecimal error = predictedFlow.subtract(actualFlow);

            absoluteErrorSum = absoluteErrorSum.add(error.abs());

            squaredErrorSum = squaredErrorSum.add(
                    error.multiply(error)
            );
        }

        BigDecimal sampleCount =
                BigDecimal.valueOf(EVALUATION_MONTHS);

        BigDecimal mae = absoluteErrorSum.divide(
                sampleCount, 2, RoundingMode.HALF_UP
        );

        BigDecimal mse = squaredErrorSum.divide(
                sampleCount, 2, RoundingMode.HALF_UP
        );

        BigDecimal rmse = squaredErrorSum
                .divide(sampleCount, 8, RoundingMode.HALF_UP)
                .sqrt(MathContext.DECIMAL128)
                .setScale(2, RoundingMode.HALF_UP);

        // Calcul du flux net moyen des 6 derniers mois clôturés.
        BigDecimal recentFlowsTotal = ZERO;

        for (int i = HISTORY_MONTHS - 1; i >= 0; i--) {

            YearMonth month = lastClosedMonth.minusMonths(i);

            recentFlowsTotal = recentFlowsTotal.add(
                    monthlyFlows.getOrDefault(month, ZERO)
            );
        }

        BigDecimal averageFlow = recentFlowsTotal.divide(
                BigDecimal.valueOf(HISTORY_MONTHS),
                2,
                RoundingMode.HALF_UP
        );

        // Prévision du solde pour les 3 prochains mois.
        List<ForecastDto.ForecastPoint> forecasts =
                new ArrayList<>();

        BigDecimal predictedBalance = currentBalance;

        for (int i = 1; i <= HORIZON_MONTHS; i++) {

            predictedBalance = predictedBalance
                    .add(averageFlow)
                    .setScale(2, RoundingMode.HALF_UP);

            forecasts.add(
                    new ForecastDto.ForecastPoint(
                            currentMonth.plusMonths(i).toString(),
                            predictedBalance
                    )
            );
        }

        return new ForecastDto(
                currentBalance.setScale(2, RoundingMode.HALF_UP),
                HORIZON_MONTHS,
                "Moyenne des flux nets mensuels sur 6 mois",
                "Estimation indicative : les résultats ne garantissent pas le solde futur.",
                mae,
                mse,
                rmse,
                EVALUATION_MONTHS,
                "Évaluation sur 6 mois historiques. Les erreurs mesurent l'écart entre les flux nets mensuels prévus et réels.",
                forecasts
        );
    }
}
