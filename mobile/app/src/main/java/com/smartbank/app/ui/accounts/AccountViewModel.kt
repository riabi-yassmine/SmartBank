package com.smartbank.app.ui.accounts

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.smartbank.app.data.model.Account
import com.smartbank.app.data.model.Bank
import com.smartbank.app.data.repository.AccountRepository
import com.smartbank.app.data.repository.TransactionRepository
import com.smartbank.app.ui.common.BaseViewModel
import com.smartbank.app.util.Resource
import kotlinx.coroutines.launch

class AccountViewModel(
    private val accountRepo: AccountRepository,
    private val transactionRepo: TransactionRepository
) : BaseViewModel() {

    val accounts: LiveData<List<Account>> = accountRepo.accounts.asLiveData()

    private val _banks = MutableLiveData<List<Bank>>(emptyList())
    val banks: LiveData<List<Bank>> = _banks

    init {
        refresh()
        loadBanks()
    }

    fun refresh() = launchLoading {
        accountRepo.refresh().reportError()
        transactionRepo.refreshRemote().reportError()
        transactionRepo.refresh().reportError()
    }

    fun loadBanks() {
        viewModelScope.launch {
            when (val result = accountRepo.getBanks()) {
                is Resource.Success -> _banks.value = result.data
                is Resource.Error -> showMessage(result.message)
            }
        }
    }

    fun connect(bankId: Long, username: String, password: String) = launchLoading {
        when (val result = accountRepo.connect(bankId, username, password)) {
            is Resource.Success -> {
                showMessage("Compte connecté avec succès.")
                transactionRepo.refresh().reportError()
            }
            is Resource.Error -> showMessage(result.message)
        }
    }
}
