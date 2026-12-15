package com.smartbank.app.ui.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.smartbank.app.di.AppContainer
import com.smartbank.app.ui.accounts.AccountViewModel
import com.smartbank.app.ui.alerts.AiViewModel
import com.smartbank.app.ui.auth.AuthViewModel
import com.smartbank.app.ui.budgets.BudgetViewModel
import com.smartbank.app.ui.dashboard.DashboardViewModel
import com.smartbank.app.ui.transactions.TransactionViewModel

/** Instancie chaque ViewModel avec les repositories dont il a besoin. */
class ViewModelFactory(private val c: AppContainer) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when (modelClass) {
        AuthViewModel::class.java -> AuthViewModel(c.authRepository)
        DashboardViewModel::class.java -> DashboardViewModel(c.accountRepository, c.transactionRepository)
        AccountViewModel::class.java -> AccountViewModel(c.accountRepository, c.transactionRepository)
        TransactionViewModel::class.java -> TransactionViewModel(c.transactionRepository)
        BudgetViewModel::class.java -> BudgetViewModel(c.budgetRepository, c.transactionRepository, c.categoryRepository)
        AiViewModel::class.java -> AiViewModel(c.aiRepository)
        else -> throw IllegalArgumentException("ViewModel inconnu : ${modelClass.name}")
    } as T
}
