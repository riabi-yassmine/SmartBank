package com.smartbank.app.data.model

data class RefreshResult(val newTransactions: Int, val message: String, val refreshedAt: String?)
data class BudgetAlert(val id: Long, val budgetId: Long, val categoryName: String, val month: String, val level: String, val percent: Int, val createdAt: String?)
data class DashboardSummary(
    val month: String, val totalBalance: Double, val income: Double, val incomeCount: Int,
    val expenses: Double, val net: Double, val balanceChangePercent: Double?,
    val expensesChangePercent: Double?, val budgetUsedPercent: Double?,
    val expensesByCategory: List<DashboardCategoryExpense> = emptyList(),
    val balanceEvolution: List<DashboardBalancePoint> = emptyList(),
    val recentTransactions: List<BankTransaction> = emptyList()
)
data class DashboardCategoryExpense(val categoryId: Long, val name: String, val amount: Double, val percent: Double)
data class DashboardBalancePoint(val month: String, val balance: Double)
