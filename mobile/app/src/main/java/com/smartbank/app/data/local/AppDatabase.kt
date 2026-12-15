package com.smartbank.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.smartbank.app.data.model.Account
import com.smartbank.app.data.model.BankTransaction
import com.smartbank.app.data.model.Budget
import com.smartbank.app.data.model.User

@Database(
    entities = [User::class, Account::class, BankTransaction::class, Budget::class],
    version = 2, // v2 : champs d'alerte IA sur les transactions
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun accountDao(): AccountDao
    abstract fun transactionDao(): TransactionDao
    abstract fun budgetDao(): BudgetDao

    companion object {
        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "smartbank.db")
                .fallbackToDestructiveMigration()
                .build()
    }
}
