package com.smartbank.app.domain

import com.smartbank.app.data.model.BankTransaction
import com.smartbank.app.data.model.Budget
import com.smartbank.app.util.Constants
import com.smartbank.app.util.monthKey
import java.time.YearMonth
import kotlin.math.roundToInt

data class MonthSummary(val income: Double, val expense: Double) {
    val net: Double get() = income - expense
}

data class CategoryTotal(val category: String, val total: Double, val percent: Int)

enum class BudgetLevel { OK, WARNING, EXCEEDED }

data class BudgetStatus(
    val budget: Budget,
    val spent: Double,
    val remaining: Double,   // négatif si dépassé
    val percent: Int,
    val level: BudgetLevel
)

/** Mêmes filtres que le Web (US10) : période Du / Au, catégorie, type, plus une recherche texte. */
data class TransactionFilter(
    val query: String = "",
    val category: String? = null,   // null = toutes
    val type: String? = null,       // null = tous
    val from: String? = null,       // AAAA-MM-JJ inclus, null = pas de borne
    val to: String? = null          // AAAA-MM-JJ inclus, toujours >= from
)

/**
 * Fonctionnalités métier avancées (critère II.4) : toutes les règles de calcul sont ici,
 * en fonctions pures, faciles à tester et à lire.
 */
object FinanceCalculator {

    /** Revenus / dépenses / solde net d'un mois. */
    fun monthSummary(txs: List<BankTransaction>, month: YearMonth): MonthSummary {
        val inMonth = txs.filter { it.monthKey() == month.toString() }
        return MonthSummary(
            income = inMonth.filter { it.type == Constants.TYPE_INCOME }.sumOf { it.amount },
            expense = inMonth.filter { it.type == Constants.TYPE_EXPENSE }.sumOf { it.amount }
        )
    }

    /** Répartition des dépenses du mois par catégorie (avec pourcentages), triée. */
    fun expensesByCategory(txs: List<BankTransaction>, month: YearMonth): List<CategoryTotal> {
        val expenses = txs.filter { it.monthKey() == month.toString() && it.type == Constants.TYPE_EXPENSE }
        val total = expenses.sumOf { it.amount }
        if (total == 0.0) return emptyList()

        return expenses.groupBy { it.category }
            .map { (category, list) ->
                val sum = list.sumOf { it.amount }
                CategoryTotal(category, sum, (sum / total * 100).roundToInt())
            }
            .sortedByDescending { it.total }
    }

    /** Pour chaque budget du mois : dépensé, restant, % consommé et niveau d'alerte (80 % / 100 %). */
    fun budgetStatuses(budgets: List<Budget>, txs: List<BankTransaction>, month: YearMonth): List<BudgetStatus> =
        budgets.filter { it.month == month.toString() }.map { budget ->
            val spent = txs
                .filter { it.type == Constants.TYPE_EXPENSE && it.category == budget.category && it.monthKey() == budget.month }
                .sumOf { it.amount }
            val ratio = if (budget.amount > 0) spent / budget.amount * 100 else 0.0
            val level = when {
                ratio >= Constants.BUDGET_EXCEEDED_PERCENT -> BudgetLevel.EXCEEDED
                ratio >= Constants.BUDGET_WARNING_PERCENT -> BudgetLevel.WARNING
                else -> BudgetLevel.OK
            }
            BudgetStatus(budget, spent, budget.amount - spent, ratio.roundToInt(), level)
        }

    /** Filtres dynamiques : texte, catégorie, type et période. */
    fun applyFilter(
        txs: List<BankTransaction>,
        filter: TransactionFilter
    ): List<BankTransaction> =
        txs.filter { t ->
            val day = t.date.take(10)
            val matchesText = filter.query.isBlank() ||
                (t.description ?: "").contains(filter.query, ignoreCase = true) ||
                t.category.contains(filter.query, ignoreCase = true)
            val matchesCategory = filter.category == null || t.category == filter.category
            val matchesType = filter.type == null || t.type == filter.type
            val matchesFrom = filter.from == null || day >= filter.from
            val matchesTo = filter.to == null || day <= filter.to
            matchesText && matchesCategory && matchesType && matchesFrom && matchesTo
        }
}
