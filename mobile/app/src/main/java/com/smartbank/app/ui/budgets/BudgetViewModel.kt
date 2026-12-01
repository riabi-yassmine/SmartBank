package com.smartbank.app.ui.budgets

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.smartbank.app.data.model.Budget
import com.smartbank.app.data.model.Category
import com.smartbank.app.data.remote.dto.CreateBudgetRequest
import com.smartbank.app.data.repository.BudgetRepository
import com.smartbank.app.data.repository.CategoryRepository
import com.smartbank.app.data.repository.TransactionRepository
import com.smartbank.app.domain.BudgetLevel
import com.smartbank.app.domain.BudgetStatus
import com.smartbank.app.domain.FinanceCalculator
import com.smartbank.app.ui.common.BaseViewModel
import com.smartbank.app.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.YearMonth

class BudgetViewModel(private val budgetRepo: BudgetRepository, private val transactionRepo: TransactionRepository, private val categoryRepo: CategoryRepository) : BaseViewModel() {
    private val month = MutableStateFlow(YearMonth.now())
    val selectedMonth: LiveData<YearMonth> = month.asLiveData()
    private val _categories = MutableLiveData<List<Category>>(emptyList())
    val categories: LiveData<List<Category>> = _categories
    val statuses: LiveData<List<BudgetStatus>> = combine(budgetRepo.budgets, transactionRepo.transactions, month) { b, t, m -> FinanceCalculator.budgetStatuses(b, t, m) }.asLiveData()
    val alerts: LiveData<List<BudgetStatus>> = combine(budgetRepo.budgets, transactionRepo.transactions) { b, t -> FinanceCalculator.budgetStatuses(b, t, YearMonth.now()).filter { it.level != BudgetLevel.OK }.sortedByDescending { it.percent } }.asLiveData()
    init { refresh(); loadCategories() }
    fun previousMonth() { month.value = month.value.minusMonths(1) }
    fun nextMonth() { month.value = month.value.plusMonths(1) }
    fun refresh() = launchLoading { budgetRepo.refresh().reportError(); transactionRepo.refresh().reportError() }
    fun loadCategories() { viewModelScope.launch { when (val r = categoryRepo.getAll()) { is Resource.Success -> _categories.value = r.data; is Resource.Error -> showMessage(r.message) } } }
    fun createBudget(category: Category, amount: Double) = launchLoading {
        val monthKey = month.value.toString()
        if (budgetRepo.budgets.first().any { it.categoryId == category.id && it.month == monthKey }) { showMessage("Un budget existe déjà pour « ${category.name} » ce mois-ci."); return@launchLoading }
        when (val r = budgetRepo.create(CreateBudgetRequest(category.id, monthKey, amount))) { is Resource.Success -> showMessage("Budget créé."); is Resource.Error -> showMessage(r.message) }
    }
    fun updateBudget(budget: Budget, amount: Double) = launchLoading {
        when (val r = budgetRepo.update(budget.id, amount)) { is Resource.Success -> showMessage("Budget modifié."); is Resource.Error -> showMessage(r.message) }
    }
    fun deleteBudget(budget: Budget) = launchLoading {
        when (val r = budgetRepo.delete(budget.id)) { is Resource.Success -> showMessage("Budget supprimé."); is Resource.Error -> showMessage(r.message) }
    }
}
