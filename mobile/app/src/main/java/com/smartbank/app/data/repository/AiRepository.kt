package com.smartbank.app.data.repository

import com.smartbank.app.data.model.AnomalyReport
import com.smartbank.app.data.model.Forecast
import com.smartbank.app.data.model.Insights
import com.smartbank.app.data.remote.ApiService
import com.smartbank.app.util.Resource
import com.smartbank.app.util.safeApiCall

/** US27 : prévision du solde, transactions à vérifier et analyse des dépenses (lecture seule, sans cache). */
class AiRepository(private val api: ApiService) {
    suspend fun forecast(): Resource<Forecast> = safeApiCall { api.getForecast() }
    suspend fun anomalies(): Resource<AnomalyReport> = safeApiCall { api.getAnomalies() }
    suspend fun insights(): Resource<Insights> = safeApiCall { api.getInsights() }
}
