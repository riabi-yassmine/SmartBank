package com.smartbank.app.data.local

import androidx.room.*
import com.smartbank.app.data.model.Account
import kotlinx.coroutines.flow.Flow

@Dao
abstract class AccountDao {
    @Query("SELECT * FROM accounts ORDER BY id")
    abstract fun observeAll(): Flow<List<Account>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insert(account: Account)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertAll(accounts: List<Account>)

    @Query("DELETE FROM accounts")
    abstract suspend fun deleteAll()

    @Query("DELETE FROM accounts WHERE id = :id")
    abstract suspend fun deleteById(id: Long)

    /** Remplace tout le cache par la liste venant de l'API (en une seule transaction). */
    @Transaction
    open suspend fun replaceAll(accounts: List<Account>) {
        deleteAll()
        insertAll(accounts)
    }
}
