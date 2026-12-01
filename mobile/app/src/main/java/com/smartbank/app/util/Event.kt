package com.smartbank.app.util

/** Message à afficher une seule fois (Toast...), même après une rotation d'écran. */
class Event<out T>(private val content: T) {
    private var handled = false

    fun getContentIfNotHandled(): T? =
        if (handled) null else { handled = true; content }
}
