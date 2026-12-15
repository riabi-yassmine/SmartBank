package com.smartbank.backend.dto;

import java.math.BigDecimal;
import java.util.List;

// CDC §6 : analyse des habitudes de dépenses et recommandations indicatives
public record InsightsDto(
        String period,
        int monthsAnalyzed,
        BigDecimal monthlyIncome,
        BigDecimal monthlyExpenses,
        BigDecimal savingsRate,
        List<CategoryHabit> categories,
        List<String> recommendations,
        String notice
) {
    public record CategoryHabit(
            String category,
            BigDecimal monthlyAverage,
            BigDecimal share,
            BigDecimal lastMonth,
            BigDecimal changePercent
    ) {
    }
}
