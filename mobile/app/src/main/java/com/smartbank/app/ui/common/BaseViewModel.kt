package com.smartbank.app.ui.common

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartbank.app.util.Event
import com.smartbank.app.util.Resource
import kotlinx.coroutines.launch

/** Ce que tous les ViewModels ont en commun : état "chargement" + messages pour l'utilisateur. */
abstract class BaseViewModel : ViewModel() {

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _message = MutableLiveData<Event<String>>()
    val message: LiveData<Event<String>> = _message

    protected fun showMessage(text: String) {
        _message.value = Event(text)
    }

    /** Lance une coroutine dans viewModelScope en affichant le chargement. */
    protected fun launchLoading(block: suspend () -> Unit) {
        viewModelScope.launch {
            _loading.value = true
            try {
                block()
            } finally {
                _loading.value = false
            }
        }
    }

    /** Si le résultat est une erreur, on prévient l'utilisateur. */
    protected fun Resource<*>.reportError() {
        if (this is Resource.Error) showMessage(this.message)
    }
}
