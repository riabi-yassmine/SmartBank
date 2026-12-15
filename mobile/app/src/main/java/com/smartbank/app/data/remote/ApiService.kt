package com.smartbank.app.data.remote

import com.smartbank.app.data.model.*
import com.smartbank.app.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @POST("auth/register") suspend fun register(@Body body: RegisterRequest): Response<UserDto>
    @POST("auth/login") suspend fun login(@Body body: LoginRequest): Response<AuthResponse>
    @GET("auth/me") suspend fun me(): Response<UserDto>
    @GET("banks") suspend fun getBanks(): Response<List<Bank>>
    @GET("categories") suspend fun getCategories(): Response<List<Category>>
    @GET("accounts") suspend fun getAccounts(): Response<List<Account>>
    @POST("accounts/connect") suspend fun connectAccount(@Body body: ConnectAccountRequest): Response<Account>
    @GET("transactions") suspend fun getTransactions(): Response<List<BankTransaction>>
    @GET("transactions/{id}") suspend fun getTransaction(@Path("id") id: Long): Response<BankTransaction>
    @POST("transactions/refresh") suspend fun refreshTransactions(): Response<RefreshResult>
    @GET("budgets") suspend fun getBudgets(): Response<List<Budget>>
    @POST("budgets") suspend fun createBudget(@Body body: CreateBudgetRequest): Response<Budget>
    @PUT("budgets/{id}") suspend fun updateBudget(@Path("id") id: Long, @Body body: UpdateBudgetRequest): Response<Budget>
    @DELETE("budgets/{id}") suspend fun deleteBudget(@Path("id") id: Long): Response<Unit>
    @GET("dashboard/summary") suspend fun getDashboardSummary(@Query("month") month: String? = null): Response<DashboardSummary>
    @GET("alerts") suspend fun getAlerts(): Response<List<BudgetAlert>>
    // US27 : prévisions et alertes IA sur mobile
    @GET("forecast") suspend fun getForecast(): Response<Forecast>
    @GET("ai/anomalies") suspend fun getAnomalies(): Response<AnomalyReport>
    @GET("ai/insights") suspend fun getInsights(): Response<Insights>
}
