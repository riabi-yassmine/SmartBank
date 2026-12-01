package com.smartbank.app.util

import kotlinx.coroutines.CancellationException
import org.json.JSONObject
import retrofit2.Response
import java.io.IOException

/**
 * Enveloppe TOUS les appels Retrofit (critère II.5 : gestion des erreurs) :
 *  - try/catch  -> erreurs réseau (serveur éteint, pas d'internet, timeout)
 *  - isSuccessful -> erreurs HTTP 4xx / 5xx
 */
suspend fun <T> safeApiCall(call: suspend () -> Response<T>): Resource<T> {
    return try {
        val response = call()
        val body = response.body()
        when {
            !response.isSuccessful -> Resource.Error(httpErrorMessage(response))
            body == null -> Resource.Error("Réponse vide du serveur.")
            else -> Resource.Success(body)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        Resource.Error("Erreur réseau : vérifiez votre connexion et que le serveur est démarré.")
    } catch (e: Exception) {
        Resource.Error("Erreur inattendue : ${e.localizedMessage}")
    }
}

private fun <T> httpErrorMessage(response: Response<T>): String {
    // Si le backend renvoie {"message": "..."} on l'affiche tel quel
    val serverMessage = try {
        response.errorBody()?.string()?.let { JSONObject(it).optString("message") }
    } catch (e: Exception) {
        null
    }
    if (!serverMessage.isNullOrBlank()) return serverMessage

    return when (response.code()) {
        400 -> "Données invalides."
        401 -> "Identifiants invalides ou session expirée."
        403 -> "Accès refusé (compte désactivé ?)."
        404 -> "Ressource introuvable."
        409 -> "Cette donnée existe déjà."
        in 500..599 -> "Le serveur est indisponible, réessayez plus tard."
        else -> "Erreur HTTP ${response.code()}."
    }
}
