package com.smartbank.app.data.local

import androidx.room.*
import com.smartbank.app.data.model.BankTransaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY date DESC, id DESC")
    abstract fun observeAll(): Flow<List<BankTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insert(transaction: BankTransaction)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertAll(transactions: List<BankTransaction>)

    @Query("DELETE FROM transactions")
    abstract suspend fun deleteAll()

    @Transaction
    open suspend fun replaceAll(transactions: List<BankTransaction>) {
        deleteAll()
        insertAll(transactions)
    }
}
