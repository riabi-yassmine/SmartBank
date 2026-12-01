package com.smartbank.app.data.repository

import com.smartbank.app.data.local.AccountDao
import com.smartbank.app.data.model.Account
import com.smartbank.app.data.model.Bank
import com.smartbank.app.data.remote.ApiService
import com.smartbank.app.data.remote.dto.ConnectAccountRequest
import com.smartbank.app.util.Resource
import com.smartbank.app.util.safeApiCall
import kotlinx.coroutines.flow.Flow

class AccountRepository(private val api: ApiService, private val dao: AccountDao) {
    val accounts: Flow<List<Account>> = dao.observeAll()
    suspend fun refresh(): Resource<Unit> = when (val r = safeApiCall { api.getAccounts() }) {
        is Resource.Success -> { dao.replaceAll(r.data); Resource.Success(Unit) }
        is Resource.Error -> r
    }
    suspend fun getBanks(): Resource<List<Bank>> = safeApiCall { api.getBanks() }
    suspend fun connect(bankId: Long, login: String, password: String): Resource<Account> = when (val r = safeApiCall { api.connectAccount(ConnectAccountRequest(bankId, login, password)) }) {
        is Resource.Success -> { dao.insert(r.data); r }
        is Resource.Error -> r
    }
}
