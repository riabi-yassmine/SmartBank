package com.smartbank.backend.dto;

import com.smartbank.backend.entity.BudgetAlert;

import java.time.LocalDateTime;

public record BudgetAlertDto(
        Long id,
        Long budgetId,
        String categoryName,
        String month,
        String level,
        int percent,
        LocalDateTime createdAt
) {
    public static BudgetAlertDto from(BudgetAlert a) {
        return new BudgetAlertDto(a.getId(), a.getBudgetId(), a.getCategoryName(), a.getMonth(),
                a.getLevel().name(), a.getPercent(), a.getCreatedAt());
    }
}