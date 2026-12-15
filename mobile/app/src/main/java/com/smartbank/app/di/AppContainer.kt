package com.smartbank.app.di

import android.content.Context
import com.smartbank.app.data.local.AppDatabase
import com.smartbank.app.data.remote.RetrofitClient
import com.smartbank.app.data.repository.*

/**
 * Conteneur d'injection manuel (simple, sans Hilt) : crée UNE FOIS la base, l'API et les repositories.
 * Les ViewModels les reçoivent par le constructeur via ViewModelFactory.
 */
class AppContainer(context: Context) {
    private val database = AppDatabase.build(context)
    private val api = RetrofitClient.create(database)

    val authRepository = AuthRepository(api, database.userDao(), database)
    val accountRepository = AccountRepository(api, database.accountDao())
    val transactionRepository = TransactionRepository(api, database.transactionDao())
    val budgetRepository = BudgetRepository(api, database.budgetDao())
    val categoryRepository = CategoryRepository(api)
    val aiRepository = AiRepository(api)
}
