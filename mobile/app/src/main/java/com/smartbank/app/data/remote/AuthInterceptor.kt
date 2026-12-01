package com.smartbank.app.data.remote

import com.smartbank.app.data.local.AppDatabase
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * - Ajoute automatiquement "Authorization: Bearer <token>" à chaque requête.
 * - Si le serveur répond 401 (jeton expiré) : on efface la session ;
 *   MainActivity observe l'utilisateur et renvoie vers l'écran de connexion.
 * (OkHttp tourne déjà sur un thread d'arrière-plan : runBlocking est sans danger ici.)
 */
class AuthInterceptor(private val db: AppDatabase) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val isAuthCall = request.url.encodedPath.contains("/auth/")

        val token = if (isAuthCall) null else runBlocking { db.userDao().getUser()?.token }
        val finalRequest = if (token != null) {
            request.newBuilder().header("Authorization", "Bearer $token").build()
        } else request

        val response = chain.proceed(finalRequest)
        if (response.code == 401 && !isAuthCall) {
            db.clearAllTables()
        }
        return response
    }
}
