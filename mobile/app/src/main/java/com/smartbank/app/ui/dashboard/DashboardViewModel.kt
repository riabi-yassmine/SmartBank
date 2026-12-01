package com.smartbank.app.ui.dashboard

import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import com.smartbank.app.data.repository.AccountRepository
import com.smartbank.app.data.repository.TransactionRepository
import com.smartbank.app.domain.CategoryTotal
import com.smartbank.app.domain.FinanceCalculator
import com.smartbank.app.domain.MonthSummary
import com.smartbank.app.ui.common.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import java.time.YearMonth

data class DashboardState(
    val totalBalance: Double,
    val summary: MonthSummary,
    val categories: List<CategoryTotal>
)

class DashboardViewModel(
    private val accountRepo: AccountRepository,
    private val transactionRepo: TransactionRepository
) : BaseViewModel() {

    private val month = MutableStateFlow(YearMonth.now())
    val selectedMonth: LiveData<YearMonth> = month.asLiveData()

    /** Se recalcule automatiquement quand les comptes, les transactions ou le mois changent. */
    val state: LiveData<DashboardState> = combine(
        accountRepo.accounts, transactionRepo.transactions, month
    ) { accounts, transactions, m ->
        DashboardState(
            totalBalance = accounts.sumOf { it.balance },
            summary = FinanceCalculator.monthSummary(transactions, m),
            categories = FinanceCalculator.expensesByCategory(transactions, m)
        )
    }.asLiveData()

    init { refresh() }

    fun previousMonth() { month.value = month.value.minusMonths(1) }
    fun nextMonth() { month.value = month.value.plusMonths(1) }

    fun refresh() = launchLoading {
        accountRepo.refresh().reportError()
        transactionRepo.refresh().reportError()
    }
}
