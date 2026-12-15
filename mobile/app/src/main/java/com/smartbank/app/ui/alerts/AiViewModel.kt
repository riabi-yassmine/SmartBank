package com.smartbank.app.ui.alerts

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.smartbank.app.data.model.AnomalyReport
import com.smartbank.app.data.model.Forecast
import com.smartbank.app.data.model.Insights
import com.smartbank.app.data.repository.AiRepository
import com.smartbank.app.ui.common.BaseViewModel
import com.smartbank.app.util.Resource
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

/** US27 : prévisions et alertes IA affichées dans l'écran « Alertes & IA ». */
class AiViewModel(private val repo: AiRepository) : BaseViewModel() {

    private val _forecast = MutableLiveData<Forecast?>()
    val forecast: LiveData<Forecast?> = _forecast

    // Message affiché à la place de la prévision (ex. aucun compte connecté)
    private val _forecastError = MutableLiveData<String?>()
    val forecastError: LiveData<String?> = _forecastError

    private val _anomalies = MutableLiveData<AnomalyReport?>()
    val anomalies: LiveData<AnomalyReport?> = _anomalies

    private val _insights = MutableLiveData<Insights?>()
    val insights: LiveData<Insights?> = _insights

    init { refresh() }

    fun refresh() = launchLoading {
        coroutineScope {
            val f = async { repo.forecast() }
            val a = async { repo.anomalies() }
            val i = async { repo.insights() }

            when (val r = f.await()) {
                is Resource.Success -> { _forecast.value = r.data; _forecastError.value = null }
                is Resource.Error -> { _forecast.value = null; _forecastError.value = r.message }
            }
            when (val r = a.await()) {
                is Resource.Success -> _anomalies.value = r.data
                is Resource.Error -> showMessage(r.message)
            }
            when (val r = i.await()) {
                is Resource.Success -> _insights.value = r.data
                is Resource.Error -> showMessage(r.message)
            }
        }
    }
}
