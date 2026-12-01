package com.smartbank.app.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.smartbank.app.data.model.User
import com.smartbank.app.data.repository.AuthRepository
import com.smartbank.app.ui.common.BaseViewModel
import com.smartbank.app.util.Validators
import kotlinx.coroutines.launch

class AuthViewModel(private val authRepository: AuthRepository) : BaseViewModel() {

    /** null = pas connecté. MainActivity l'observe pour afficher l'écran adapté. */
    val authenticatedUser: LiveData<User?> = authRepository.currentUser.asLiveData()

    fun login(email: String, password: String) {
        if (!Validators.isEmailValid(email)) return showMessage("Adresse e-mail invalide.")
        if (password.isEmpty()) return showMessage("Saisissez votre mot de passe.")

        launchLoading {
            authRepository.login(email, password).reportError()
        }
    }

    fun register(nom: String, email: String, password: String, confirm: String, cguAccepted: Boolean) {
        if (nom.isBlank()) return showMessage("Le nom est obligatoire.")
        if (!Validators.isEmailValid(email)) return showMessage("Adresse e-mail invalide.")
        if (password.length < 8 || password.none { it.isLetter() } || password.none { it.isDigit() }) return showMessage("Mot de passe : 8 caractères minimum, avec lettres et chiffres.")
        if (password != confirm) return showMessage("Les mots de passe ne correspondent pas.")
        if (!cguAccepted) return showMessage("Vous devez accepter les conditions d'utilisation.")

        launchLoading {
            authRepository.register(nom.trim(), email, password).reportError()
        }
    }

    fun logout() {
        viewModelScope.launch { authRepository.logout() }
    }
}
