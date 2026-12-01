package com.smartbank.app.data.repository

import com.smartbank.app.data.local.AppDatabase
import com.smartbank.app.data.local.UserDao
import com.smartbank.app.data.model.User
import com.smartbank.app.data.remote.ApiService
import com.smartbank.app.data.remote.dto.*
import com.smartbank.app.util.Constants
import com.smartbank.app.util.Resource
import com.smartbank.app.util.safeApiCall
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class AuthRepository(private val api: ApiService, private val userDao: UserDao, private val db: AppDatabase) {
    val currentUser: Flow<User?> = userDao.observeUser()
    suspend fun login(email: String, password: String): Resource<User> = when (val r = safeApiCall { api.login(LoginRequest(email, password)) }) {
        is Resource.Success -> saveSession(r.data)
        is Resource.Error -> r
    }
    suspend fun register(name: String, email: String, password: String): Resource<User> = when (val r = safeApiCall { api.register(RegisterRequest(name, email, password, true)) }) {
        is Resource.Success -> Resource.Error("Compte créé. Connectez-vous avec votre adresse e-mail et votre mot de passe.")
        is Resource.Error -> r
    }
    suspend fun logout() { withContext(Dispatchers.IO) { db.clearAllTables() } }
    private suspend fun saveSession(auth: AuthResponse): Resource<User> {
        if (auth.user.role != Constants.ROLE_USER) return Resource.Error("L'espace administrateur est disponible uniquement sur le Web.")
        val user = User(auth.user.id, auth.user.name, auth.user.email, auth.user.role, auth.token)
        withContext(Dispatchers.IO) { db.clearAllTables() }
        userDao.insert(user)
        return Resource.Success(user)
    }
}
