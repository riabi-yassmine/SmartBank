package com.smartbank.app.data.local

import androidx.room.*
import com.smartbank.app.data.model.Budget
import kotlinx.coroutines.flow.Flow

@Dao
abstract class BudgetDao {
    @Query("SELECT * FROM budgets ORDER BY category")
    abstract fun observeAll(): Flow<List<Budget>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insert(budget: Budget)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertAll(budgets: List<Budget>)

    @Query("DELETE FROM budgets")
    abstract suspend fun deleteAll()

    @Query("DELETE FROM budgets WHERE id = :id")
    abstract suspend fun deleteById(id: Long)

    @Transaction
    open suspend fun replaceAll(budgets: List<Budget>) {
        deleteAll()
        insertAll(budgets)
    }
}
