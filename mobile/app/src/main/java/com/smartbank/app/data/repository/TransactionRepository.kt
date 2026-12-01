package com.smartbank.app.data.repository

import com.smartbank.app.data.local.TransactionDao
import com.smartbank.app.data.model.BankTransaction
import com.smartbank.app.data.remote.ApiService
import com.smartbank.app.util.Resource
import com.smartbank.app.util.safeApiCall
import kotlinx.coroutines.flow.Flow

class TransactionRepository(private val api: ApiService, private val dao: TransactionDao) {
    val transactions: Flow<List<BankTransaction>> = dao.observeAll()
    suspend fun refresh(): Resource<Unit> = when (val r = safeApiCall { api.getTransactions() }) {
        is Resource.Success -> { dao.replaceAll(r.data); Resource.Success(Unit) }
        is Resource.Error -> r
    }
    suspend fun getDetail(id: Long): Resource<BankTransaction> = safeApiCall { api.getTransaction(id) }
    suspend fun refreshRemote(): Resource<com.smartbank.app.data.model.RefreshResult> = safeApiCall { api.refreshTransactions() }
}
