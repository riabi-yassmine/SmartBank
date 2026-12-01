package com.smartbank.app.util

/** Résultat d'un appel réseau : soit des données, soit un message d'erreur lisible. */
sealed class Resource<out T> {
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(val message: String) : Resource<Nothing>()
}
