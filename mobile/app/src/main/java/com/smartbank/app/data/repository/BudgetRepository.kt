package com.smartbank.app.data.repository

import com.smartbank.app.data.local.BudgetDao
import com.smartbank.app.data.model.Budget
import com.smartbank.app.data.remote.ApiService
import com.smartbank.app.data.remote.dto.CreateBudgetRequest
import com.smartbank.app.data.remote.dto.UpdateBudgetRequest
import com.smartbank.app.util.Resource
import com.smartbank.app.util.safeApiCall
import kotlinx.coroutines.flow.Flow

class BudgetRepository(private val api: ApiService, private val dao: BudgetDao) {
    val budgets: Flow<List<Budget>> = dao.observeAll()
    suspend fun refresh(): Resource<Unit> = when (val r = safeApiCall { api.getBudgets() }) {
        is Resource.Success -> { dao.replaceAll(r.data); Resource.Success(Unit) }
        is Resource.Error -> r
    }
    suspend fun create(request: CreateBudgetRequest): Resource<Budget> = when (val r = safeApiCall { api.createBudget(request) }) {
        is Resource.Success -> { dao.insert(r.data); r }
        is Resource.Error -> r
    }
    suspend fun update(id: Long, amount: Double): Resource<Budget> = when (val r = safeApiCall { api.updateBudget(id, UpdateBudgetRequest(amount)) }) {
        is Resource.Success -> { dao.insert(r.data); r }
        is Resource.Error -> r
    }
    suspend fun delete(id: Long): Resource<Unit> = when (val r = safeApiCall { api.deleteBudget(id) }) {
        is Resource.Success -> { dao.deleteById(id); r }
        is Resource.Error -> r
    }
}
