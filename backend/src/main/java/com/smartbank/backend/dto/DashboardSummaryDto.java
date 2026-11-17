package com.smartbank.backend.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardSummaryDto(
        String month,
        BigDecimal totalBalance,
        BigDecimal income,
        int incomeCount,
        BigDecimal expenses,
        BigDecimal net,
        BigDecimal balanceChangePercent,
        BigDecimal expensesChangePercent,
        BigDecimal budgetUsedPercent,
        List<CategoryExpense> expensesByCategory,
        List<BalancePoint> balanceEvolution,
        List<TransactionDto> recentTransactions
) {
    public record CategoryExpense(Long categoryId, String name, BigDecimal amount, BigDecimal percent) {
    }

    public record BalancePoint(String month, BigDecimal balance) {
    }
}