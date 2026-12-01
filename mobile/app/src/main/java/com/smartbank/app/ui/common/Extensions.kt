package com.smartbank.app.ui.common

import android.content.Context
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import androidx.recyclerview.widget.DiffUtil
import com.smartbank.app.SmartBankApp
import com.smartbank.app.di.AppContainer
import com.smartbank.app.util.Event

fun Fragment.appContainer(): AppContainer =
    (requireActivity().application as SmartBankApp).container

fun Fragment.toast(text: String) =
    Toast.makeText(requireContext(), text, Toast.LENGTH_LONG).show()

/** Observe un message "une seule fois". */
fun <T> LiveData<Event<T>>.observeEvent(owner: LifecycleOwner, onEvent: (T) -> Unit) {
    observe(owner) { it.getContentIfNotHandled()?.let(onEvent) }
}

fun spinnerAdapter(context: Context, items: List<String>) =
    ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, items)

fun Spinner.onItemSelected(action: (Int) -> Unit) {
    onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) =
            action(position)

        override fun onNothingSelected(parent: AdapterView<*>?) {}
    }
}

/** DiffUtil minimal : même id = même élément ; le contenu est comparé avec equals() (data class). */
class SimpleDiff<T : Any>(private val sameId: (T, T) -> Boolean) : DiffUtil.ItemCallback<T>() {
    override fun areItemsTheSame(oldItem: T, newItem: T) = sameId(oldItem, newItem)
    override fun areContentsTheSame(oldItem: T, newItem: T) = oldItem == newItem
}
