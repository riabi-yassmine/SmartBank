package com.smartbank.app.ui.transactions

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.viewModels
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.smartbank.app.data.model.BankTransaction
import com.smartbank.app.databinding.FragmentTransactionsBinding
import com.smartbank.app.ui.common.*
import com.smartbank.app.util.Constants
import com.smartbank.app.util.toMoney
import java.time.LocalDate
import java.time.ZoneId

class TransactionsFragment : BaseFragment<FragmentTransactionsBinding>(FragmentTransactionsBinding::inflate) {

    private val viewModel: TransactionViewModel by viewModels { ViewModelFactory(appContainer()) }

    private val typeOptions = listOf("Tous", "Revenu", "Dépense")
    private var categoryOptions = listOf(ALL_CATEGORIES)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val adapter = TransactionAdapter { viewModel.loadDetail(it.id) }
        binding.rvTransactions.adapter = adapter

        setupFilters()
        binding.swipe.setOnRefreshListener { viewModel.refresh() }

        viewModel.transactions.observe(viewLifecycleOwner) {
            adapter.submitList(it)
            binding.tvEmpty.isVisible = it.isEmpty()
            binding.tvCount.text = if (it.size > 1) "${it.size} transactions" else "${it.size} transaction"
        }
        viewModel.categories.observe(viewLifecycleOwner) { names ->
            categoryOptions = listOf(ALL_CATEGORIES) + names
            binding.ddCategory.setAdapter(dropdownAdapter(categoryOptions))
        }
        viewModel.detail.observeEvent(viewLifecycleOwner) { showDetailDialog(it) }
        viewModel.loading.observe(viewLifecycleOwner) { binding.swipe.isRefreshing = it }
        viewModel.message.observeEvent(viewLifecycleOwner) { toast(it) }
    }

    private fun dropdownAdapter(items: List<String>) =
        ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, items)

    private fun setupFilters() {
        binding.etSearch.doAfterTextChanged { viewModel.setQuery(it?.toString().orEmpty()) }

        binding.ddCategory.setAdapter(dropdownAdapter(categoryOptions))
        binding.ddCategory.setText(ALL_CATEGORIES, false)
        binding.ddCategory.setOnItemClickListener { _, _, position, _ ->
            viewModel.setCategory(if (position == 0) null else categoryOptions[position])
        }

        binding.ddType.setAdapter(dropdownAdapter(typeOptions))
        binding.ddType.setText(typeOptions[0], false)
        binding.ddType.setOnItemClickListener { _, _, position, _ ->
            viewModel.setType(
                when (position) {
                    1 -> Constants.TYPE_INCOME
                    2 -> Constants.TYPE_EXPENSE
                    else -> null
                }
            )
        }

        binding.etFrom.setOnClickListener { pickDate(isFrom = true) }
        binding.etTo.setOnClickListener { pickDate(isFrom = false) }
        binding.btnReset.setOnClickListener { resetFilters() }
    }

    /**
     * Calendrier borné : « Du » ne dépasse pas « Au » ni aujourd'hui,
     * « Au » ne peut pas précéder « Du ». Si une borne invalide arrive quand même,
     * la date de fin est ramenée sur la date de début et un message l'explique.
     */
    private fun pickDate(isFrom: Boolean) {
        val f = viewModel.currentFilter
        val today = LocalDate.now()
        val current = (if (isFrom) f.from else f.to)?.let(LocalDate::parse) ?: today
        val dialog = DatePickerDialog(requireContext(), { _, y, m, d ->
            val chosen = LocalDate.of(y, m + 1, d).toString()
            val adjusted = if (isFrom) viewModel.setFrom(chosen) else viewModel.setTo(chosen)
            showDates(
                if (adjusted) "La date de fin ne peut pas précéder la date de début : elle a été ajustée." else null
            )
        }, current.year, current.monthValue - 1, current.dayOfMonth)

        val zone = ZoneId.systemDefault()
        fun millis(date: String) = LocalDate.parse(date).atStartOfDay(zone).toInstant().toEpochMilli()
        val maxFrom = f.to ?: today.toString()
        dialog.datePicker.maxDate = if (isFrom) millis(maxFrom) else millis(today.toString())
        if (!isFrom && f.from != null) dialog.datePicker.minDate = millis(f.from)
        dialog.show()
    }

    private fun showDates(hint: String?) {
        val f = viewModel.currentFilter
        binding.etFrom.setText(f.from?.let(::formatDay) ?: "")
        binding.etTo.setText(f.to?.let(::formatDay) ?: "")
        binding.tvDateHint.text = hint ?: ""
        binding.tvDateHint.isVisible = hint != null
    }

    private fun resetFilters() {
        viewModel.resetFilters()
        binding.ddCategory.setText(ALL_CATEGORIES, false)
        binding.ddType.setText(typeOptions[0], false)
        showDates(null)
    }

    /** Détail d'une transaction (GET /transactions/{id}) + modification de la catégorie (PUT). */
    private fun showDetailDialog(t: BankTransaction) {
        val sign = if (t.type == Constants.TYPE_INCOME) "Revenu" else "Dépense"
        val text = """
            Description : ${t.description ?: "-"}
            Date : ${formatDay(t.date)}
            Type : $sign
            Montant : ${t.amount.toMoney()}
            Catégorie : ${t.category}
        """.trimIndent() + if (t.suspicious) "\n\n⚠ À vérifier : ${t.anomalyReason ?: "transaction inhabituelle"}" else ""

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Détail de la transaction")
            .setMessage(text)
            .setNegativeButton("Fermer", null)
            .show()
    }

    private companion object {
        const val ALL_CATEGORIES = "Toutes"
    }
}
