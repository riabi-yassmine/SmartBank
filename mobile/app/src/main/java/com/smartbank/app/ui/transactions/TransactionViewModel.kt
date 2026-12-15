package com.smartbank.app.ui.transactions

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import com.smartbank.app.data.model.BankTransaction
import com.smartbank.app.data.repository.TransactionRepository
import com.smartbank.app.domain.FinanceCalculator
import com.smartbank.app.domain.TransactionFilter
import com.smartbank.app.ui.common.BaseViewModel
import com.smartbank.app.util.Event
import com.smartbank.app.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class TransactionViewModel(private val repo: TransactionRepository) : BaseViewModel() {

    private val filter = MutableStateFlow(TransactionFilter())

    /** Liste déjà filtrée : se met à jour dès que les données ou un filtre changent. */
    val transactions: LiveData<List<BankTransaction>> =
        combine(repo.transactions, filter) { list, f -> FinanceCalculator.applyFilter(list, f) }.asLiveData()

    private val _detail = MutableLiveData<Event<BankTransaction>>()
    val detail: LiveData<Event<BankTransaction>> = _detail

    init { refresh() }

    fun refresh() = launchLoading { repo.refreshRemote().reportError(); repo.refresh().reportError() }

    fun setQuery(query: String) = filter.update { it.copy(query = query) }
    fun setCategory(category: String?) = filter.update { it.copy(category = category) }
    fun setType(type: String?) = filter.update { it.copy(type = type) }
    /** Catégories présentes dans l'historique, pour la liste déroulante. */
    val categories: LiveData<List<String>> =
        repo.transactions.map { list -> list.map { it.category }.distinct().sorted() }.asLiveData()

    val currentFilter: TransactionFilter get() = filter.value

    /** La date de fin ne peut pas précéder la date de début : elle est alors ramenée sur le début. */
    fun setFrom(date: String?): Boolean {
        var adjusted = false
        filter.update {
            if (date != null && it.to != null && it.to < date) { adjusted = true; it.copy(from = date, to = date) }
            else it.copy(from = date)
        }
        return adjusted
    }

    fun setTo(date: String?): Boolean {
        var adjusted = false
        filter.update {
            if (date != null && it.from != null && date < it.from) { adjusted = true; it.copy(to = it.from) }
            else it.copy(to = date)
        }
        return adjusted
    }

    fun resetFilters() = filter.update { TransactionFilter(query = it.query) }

    /** GET /transactions/{id} */
    fun loadDetail(id: Long) = launchLoading {
        when (val result = repo.getDetail(id)) {
            is Resource.Success -> _detail.value = Event(result.data)
            is Resource.Error -> showMessage(result.message)
        }
    }

}
