
package com.smartbank.backend.service;

import com.smartbank.backend.dto.ForecastDto;
import com.smartbank.backend.entity.Account;
import com.smartbank.backend.entity.Transaction;
import com.smartbank.backend.entity.TransactionType;
import com.smartbank.backend.exception.ApiException;
import com.smartbank.backend.repository.AccountRepository;
import com.smartbank.backend.repository.TransactionRepository;

import org.springframework.http.HttpStatus;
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
    private static final int MIN_TRAINING_MONTHS = 3;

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
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Connectez d'abord un compte bancaire pour obtenir une prévision."
            );
        }

        String currency = accounts.get(0).getCurrency();

        if (accounts.stream().anyMatch(
                a -> !currency.equals(a.getCurrency()))) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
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

        // Premier mois disposant de données : les mois antérieurs ne sont pas
        // comptés comme des flux nuls (cela fausserait la moyenne).
        YearMonth firstDataMonth = monthlyFlows.keySet().stream()
                .min(YearMonth::compareTo)
                .orElse(null);

        // Backtesting : chaque mois est prédit avec la moyenne des (au plus)
        // 6 mois précédents ; il faut au moins MIN_TRAINING_MONTHS mois d'historique.
        BigDecimal absoluteErrorSum = ZERO;
        BigDecimal squaredErrorSum = ZERO;
        int samples = 0;

        for (int i = 0; i < EVALUATION_MONTHS && firstDataMonth != null; i++) {

            YearMonth targetMonth =
                    firstEvaluationMonth.plusMonths(i);

            BigDecimal predictedFlow =
                    averageFlow(monthlyFlows, firstDataMonth, targetMonth.minusMonths(1));

            if (predictedFlow == null) {
                continue;
            }

            BigDecimal actualFlow =
                    monthlyFlows.getOrDefault(targetMonth, ZERO);

            BigDecimal error = predictedFlow.subtract(actualFlow);

            absoluteErrorSum = absoluteErrorSum.add(error.abs());
            squaredErrorSum = squaredErrorSum.add(error.multiply(error));
            samples++;
        }

        BigDecimal mae = null;
        BigDecimal mse = null;
        BigDecimal rmse = null;

        if (samples > 0) {
            BigDecimal sampleCount = BigDecimal.valueOf(samples);

            mae = absoluteErrorSum.divide(sampleCount, 2, RoundingMode.HALF_UP);
            mse = squaredErrorSum.divide(sampleCount, 2, RoundingMode.HALF_UP);
            rmse = squaredErrorSum
                    .divide(sampleCount, 8, RoundingMode.HALF_UP)
                    .sqrt(MathContext.DECIMAL128)
                    .setScale(2, RoundingMode.HALF_UP);
        }

        // Flux net moyen des derniers mois clôturés disposant de données.
        BigDecimal averageFlow = firstDataMonth == null
                ? ZERO
                : averageFlow(monthlyFlows, firstDataMonth, lastClosedMonth);

        if (averageFlow == null) {
            averageFlow = ZERO;
        }

        averageFlow = averageFlow.setScale(2, RoundingMode.HALF_UP);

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
                "Moyenne des flux nets mensuels (jusqu'à 6 derniers mois)",
                "Estimation indicative : les résultats ne garantissent pas le solde futur.",
                mae,
                mse,
                rmse,
                samples,
                samples > 0
                        ? "Évaluation sur " + samples + " mois historiques. Les erreurs mesurent l'écart entre les flux nets mensuels prévus et réels."
                        : "Historique insuffisant pour évaluer le modèle (au moins " + (MIN_TRAINING_MONTHS + 1) + " mois nécessaires).",
                forecasts
        );
    }

    // Moyenne des flux nets des (au plus) HISTORY_MONTHS mois se terminant à lastMonth,
    // sans remonter avant firstDataMonth. Renvoie null s'il y a moins de MIN_TRAINING_MONTHS mois.
    private static BigDecimal averageFlow(
            Map<YearMonth, BigDecimal> monthlyFlows,
            YearMonth firstDataMonth,
            YearMonth lastMonth) {

        BigDecimal total = ZERO;
        int months = 0;

        for (int j = 0; j < HISTORY_MONTHS; j++) {
            YearMonth month = lastMonth.minusMonths(j);
            if (month.isBefore(firstDataMonth)) {
                break;
            }
            total = total.add(monthlyFlows.getOrDefault(month, ZERO));
            months++;
        }

        if (months < MIN_TRAINING_MONTHS) {
            return null;
        }

        return total.divide(BigDecimal.valueOf(months), 8, RoundingMode.HALF_UP);
    }
}
