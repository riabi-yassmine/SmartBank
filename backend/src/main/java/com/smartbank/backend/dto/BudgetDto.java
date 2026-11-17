package com.smartbank.backend.dto;

import java.math.BigDecimal;

public record BudgetDto(
        Long id,
        Long categoryId,
        String categoryName,
        String month,
        BigDecimal amount,
        BigDecimal spent,
        BigDecimal remaining,
        BigDecimal percent,
        String level
) {
}