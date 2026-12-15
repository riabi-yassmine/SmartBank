package com.smartbank.backend.service;

import com.smartbank.backend.dto.InsightsDto;
import com.smartbank.backend.dto.InsightsDto.CategoryHabit;
import com.smartbank.backend.entity.Budget;
import com.smartbank.backend.entity.Transaction;
import com.smartbank.backend.entity.TransactionType;
import com.smartbank.backend.repository.BudgetRepository;
import com.smartbank.backend.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

// CDC §6 : analyse des habitudes de dépenses et recommandations indicatives
@Service
public class InsightService {

    static final int RECENT_MONTHS = 3;
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final BigDecimal ZERO = BigDecimal.ZERO;

    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;

    public InsightService(TransactionRepository transactionRepository, BudgetRepository budgetRepository) {
        this.transactionRepository = transactionRepository;
        this.budgetRepository = budgetRepository;
    }

    @Transactional(readOnly = true)
    public InsightsDto insights(Long userId) {
        return insights(userId, YearMonth.now());
    }

    @Transactional(readOnly = true)
    public InsightsDto insights(Long userId, YearMonth currentMonth) {
        YearMonth lastClosed = currentMonth.minusMonths(1);
        YearMonth firstRecent = lastClosed.minusMonths(RECENT_MONTHS - 1);
        YearMonth firstPrevious = firstRecent.minusMonths(RECENT_MONTHS);

        List<Transaction> txs = transactionRepository.search(
                userId, firstPrevious.atDay(1), lastClosed.atEndOfMonth(), null, null);

        // Montants par mois : revenus, dépenses, dépenses par catégorie
        Map<YearMonth, BigDecimal> income = new HashMap<>();
        Map<YearMonth, BigDecimal> expenses = new HashMap<>();
        Map<String, Map<YearMonth, BigDecimal>> byCategory = new HashMap<>();
        for (Transaction t : txs) {
            // Une dépense signalée par l'IA est exceptionnelle : ce n'est pas une habitude
            if (t.isSuspicious()) {
                continue;
            }
            YearMonth m = YearMonth.from(t.getDate());
            if (t.getType() == TransactionType.REVENU) {
                income.merge(m, t.getAmount(), BigDecimal::add);
            } else {
                expenses.merge(m, t.getAmount(), BigDecimal::add);
                byCategory.computeIfAbsent(t.getCategory().getName(), k -> new HashMap<>())
                        .merge(m, t.getAmount(), BigDecimal::add);
            }
        }

        // Mois récents réellement couverts par l'historique
        Set<YearMonth> withData = txs.stream().map(t -> YearMonth.from(t.getDate())).collect(Collectors.toSet());
        int months = 0;
        for (YearMonth m = firstRecent; !m.isAfter(lastClosed); m = m.plusMonths(1)) {
            if (withData.contains(m)) {
                months++;
            }
        }
        String period = firstRecent + " → " + lastClosed;
        String notice = "Analyse indicative de vos " + RECENT_MONTHS
                + " derniers mois clôturés, hors transactions inhabituelles : elle ne constitue pas un conseil financier.";

        if (months == 0) {
            return new InsightsDto(period, 0, ZERO, ZERO, null, List.of(),
                    List.of("Pas encore assez d'historique pour analyser vos habitudes : revenez après un mois complet."),
                    notice);
        }

        BigDecimal monthlyIncome = avg(sum(income, firstRecent, lastClosed), months);
        BigDecimal monthlyExpenses = avg(sum(expenses, firstRecent, lastClosed), months);
        BigDecimal savingsRate = monthlyIncome.signum() > 0
                ? monthlyIncome.subtract(monthlyExpenses).multiply(HUNDRED)
                .divide(monthlyIncome, 1, RoundingMode.HALF_UP)
                : null;

        List<CategoryHabit> categories = new ArrayList<>();
        for (var entry : byCategory.entrySet()) {
            Map<YearMonth, BigDecimal> values = entry.getValue();
            BigDecimal recent = sum(values, firstRecent, lastClosed);
            if (recent.signum() == 0) {
                continue;
            }
            BigDecimal monthlyAverage = avg(recent, months);
            BigDecimal share = monthlyExpenses.signum() > 0
                    ? monthlyAverage.multiply(HUNDRED).divide(monthlyExpenses, 1, RoundingMode.HALF_UP)
                    : ZERO;
            BigDecimal lastMonth = values.getOrDefault(lastClosed, ZERO).setScale(2, RoundingMode.HALF_UP);

            // Évolution du dernier mois par rapport à la moyenne des 3 mois précédents
            BigDecimal before = sum(values, lastClosed.minusMonths(RECENT_MONTHS), lastClosed.minusMonths(1));
            BigDecimal beforeAvg = avg(before, RECENT_MONTHS);
            BigDecimal change = beforeAvg.signum() > 0
                    ? lastMonth.subtract(beforeAvg).multiply(HUNDRED).divide(beforeAvg, 1, RoundingMode.HALF_UP)
                    : null;

            categories.add(new CategoryHabit(entry.getKey(), monthlyAverage, share, lastMonth, change));
        }
        categories.sort(Comparator.comparing(CategoryHabit::monthlyAverage).reversed());

        // Catégories utilisées au moins 2 mois sur 3 : dépenses récurrentes
        Set<String> recurring = byCategory.entrySet().stream()
                .filter(e -> e.getValue().entrySet().stream()
                        .filter(v -> !v.getKey().isBefore(firstRecent) && !v.getKey().isAfter(lastClosed))
                        .filter(v -> v.getValue().signum() > 0)
                        .count() >= 2)
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());

        List<String> recommendations = recommendations(userId, currentMonth, categories, savingsRate, recurring);
        return new InsightsDto(period, months, monthlyIncome, monthlyExpenses, savingsRate,
                categories, recommendations, notice);
    }

    private List<String> recommendations(Long userId, YearMonth currentMonth,
                                         List<CategoryHabit> categories, BigDecimal savingsRate,
                                         Set<String> recurring) {
        List<String> tips = new ArrayList<>();

        if (!categories.isEmpty()) {
            CategoryHabit top = categories.get(0);
            if (top.share().compareTo(BigDecimal.valueOf(35)) >= 0) {
                tips.add(top.category() + " représente " + fmt(top.share()) + " % de vos dépenses : "
                        + "c'est le premier poste à surveiller.");
            }
        }

        for (CategoryHabit c : categories) {
            if (c.changePercent() != null && c.changePercent().compareTo(BigDecimal.valueOf(25)) >= 0
                    && c.lastMonth().compareTo(BigDecimal.valueOf(20)) >= 0) {
                tips.add("Vos dépenses en " + c.category() + " ont augmenté de " + fmt(c.changePercent())
                        + " % le mois dernier par rapport à vos habitudes.");
            }
        }

        Map<String, Budget> budgets = budgetRepository
                .findByUserIdAndMonthOrderByIdAsc(userId, currentMonth.toString()).stream()
                .collect(Collectors.toMap(b -> b.getCategory().getName(), b -> b, (a, b) -> a));
        for (CategoryHabit c : categories) {
            Budget b = budgets.get(c.category());
            if (b == null) {
                if (recurring.contains(c.category()) && c.monthlyAverage().compareTo(BigDecimal.valueOf(50)) >= 0) {
                    tips.add("Aucun budget n'est défini pour " + c.category() + " ce mois-ci : vous y dépensez en moyenne "
                            + fmt(c.monthlyAverage()) + " TND par mois. Un budget d'environ "
                            + fmt(roundUpTen(c.monthlyAverage())) + " TND vous aiderait à le suivre.");
                }
            } else if (b.getAmount().compareTo(c.monthlyAverage().multiply(BigDecimal.valueOf(0.8))) < 0) {
                tips.add("Votre budget " + c.category() + " (" + fmt(b.getAmount()) + " TND) est inférieur à votre dépense "
                        + "moyenne (" + fmt(c.monthlyAverage()) + " TND) : il risque d'être dépassé.");
            }
        }

        if (savingsRate != null) {
            if (savingsRate.signum() < 0) {
                tips.add("Vos dépenses dépassent vos revenus en moyenne : réduisez en priorité les postes les plus élevés.");
            } else if (savingsRate.compareTo(BigDecimal.TEN) < 0) {
                tips.add("Vous épargnez " + fmt(savingsRate) + " % de vos revenus : viser au moins 10 % renforcerait votre marge.");
            } else if (savingsRate.compareTo(BigDecimal.valueOf(20)) >= 0) {
                tips.add("Bonne gestion : vous épargnez " + fmt(savingsRate) + " % de vos revenus en moyenne.");
            }
        }

        long suspicious = transactionRepository.findSuspiciousByUser(userId).size();
        if (suspicious > 0) {
            tips.add(suspicious + " transaction(s) inhabituelle(s) à vérifier dans vos alertes IA.");
        }

        if (tips.isEmpty()) {
            tips.add("Vos dépenses sont stables et vos budgets adaptés : continuez ainsi.");
        }
        return tips;
    }

    private static BigDecimal sum(Map<YearMonth, BigDecimal> values, YearMonth from, YearMonth to) {
        BigDecimal total = ZERO;
        for (YearMonth m = from; !m.isAfter(to); m = m.plusMonths(1)) {
            total = total.add(values.getOrDefault(m, ZERO));
        }
        return total;
    }

    private static BigDecimal avg(BigDecimal total, int months) {
        return total.divide(BigDecimal.valueOf(months), 2, RoundingMode.HALF_UP);
    }

    private static BigDecimal roundUpTen(BigDecimal value) {
        return value.divide(BigDecimal.TEN, 0, RoundingMode.CEILING).multiply(BigDecimal.TEN);
    }

    private static String fmt(BigDecimal value) {
        return value.stripTrailingZeros().scale() <= 0
                ? value.setScale(0, RoundingMode.HALF_UP).toPlainString()
                : value.setScale(value.scale() > 1 ? 2 : 1, RoundingMode.HALF_UP).toPlainString().replace('.', ',');
    }
}
