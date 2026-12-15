package com.smartbank.app.data.model

// US27 : réponses de l'API pour la prévision et les alertes IA

data class ForecastPoint(val month: String, val predictedBalance: Double)

data class Forecast(
    val currentBalance: Double,
    val horizonMonths: Int,
    val method: String,
    val notice: String,
    val mae: Double?,
    val rmse: Double?,
    val evaluationNotice: String,
    val forecasts: List<ForecastPoint> = emptyList()
)

data class AnomalyReport(
    val modelAvailable: Boolean,
    val notice: String,
    val precision: Double?,
    val recall: Double?,
    val transactions: List<BankTransaction> = emptyList()
)

data class CategoryHabit(
    val category: String,
    val monthlyAverage: Double,
    val share: Double,
    val lastMonth: Double,
    val changePercent: Double?
)

data class Insights(
    val period: String,
    val monthsAnalyzed: Int,
    val monthlyIncome: Double,
    val monthlyExpenses: Double,
    val savingsRate: Double?,
    val categories: List<CategoryHabit> = emptyList(),
    val recommendations: List<String> = emptyList(),
    val notice: String
)
