package com.smartbank.backend.dto;

import java.math.BigDecimal;
import java.util.List;

public record AdminDashboardDto(
        long totalUsers,
        long activeUsers,
        long disabledUsers,
        long adminCount,
        long clientCount,
        BigDecimal activePercent,
        long connectedAccounts,
        long transactionsCount,
        long incomeCount,
        long expenseCount,
        BigDecimal totalIncome,
        BigDecimal totalExpenses,
        BigDecimal averageAmount,
        long suspiciousCount,
        List<UserDto> latestUsers,
        List<CategoryStat> byCategory,
        List<MonthStat> byMonth
) {
    public record CategoryStat(String name, long count, BigDecimal total) {
    }

    public record MonthStat(String month, long count, BigDecimal income, BigDecimal expenses) {
    }
}