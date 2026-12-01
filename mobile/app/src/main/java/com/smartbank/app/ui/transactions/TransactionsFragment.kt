package com.smartbank.app.ui.transactions

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.viewModels
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.smartbank.app.data.model.BankTransaction
import com.smartbank.app.databinding.FragmentTransactionsBinding
import com.smartbank.app.domain.Period
import com.smartbank.app.ui.common.*
import com.smartbank.app.util.Constants
import com.smartbank.app.util.toMoney

class TransactionsFragment : BaseFragment<FragmentTransactionsBinding>(FragmentTransactionsBinding::inflate) {

    private val viewModel: TransactionViewModel by viewModels { ViewModelFactory(appContainer()) }

    // Libellés affichés dans les listes déroulantes (le premier = "pas de filtre")
    private val categoryOptions = listOf("Toutes catégories")
    private val typeOptions = listOf("Tous types", "Revenus", "Dépenses")
    private val periodOptions = listOf("Toute période", "Ce mois", "3 derniers mois")

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val adapter = TransactionAdapter { viewModel.loadDetail(it.id) }
        binding.rvTransactions.adapter = adapter

        setupFilters()
        binding.swipe.setOnRefreshListener { viewModel.refresh() }

        viewModel.transactions.observe(viewLifecycleOwner) {
            adapter.submitList(it)
            binding.tvEmpty.isVisible = it.isEmpty()
        }
        viewModel.detail.observeEvent(viewLifecycleOwner) { showDetailDialog(it) }
        viewModel.loading.observe(viewLifecycleOwner) { binding.swipe.isRefreshing = it }
        viewModel.message.observeEvent(viewLifecycleOwner) { toast(it) }
    }

    private fun setupFilters() {
        binding.spCategory.adapter = spinnerAdapter(requireContext(), categoryOptions)
        binding.spType.adapter = spinnerAdapter(requireContext(), typeOptions)
        binding.spPeriod.adapter = spinnerAdapter(requireContext(), periodOptions)

        binding.etSearch.doAfterTextChanged { viewModel.setQuery(it?.toString().orEmpty()) }
        binding.spCategory.onItemSelected { viewModel.setCategory(if (it == 0) null else categoryOptions[it]) }
        binding.spType.onItemSelected {
            viewModel.setType(
                when (it) {
                    1 -> Constants.TYPE_INCOME
                    2 -> Constants.TYPE_EXPENSE
                    else -> null
                }
            )
        }
        binding.spPeriod.onItemSelected {
            viewModel.setPeriod(
                when (it) {
                    1 -> Period.THIS_MONTH
                    2 -> Period.LAST_3_MONTHS
                    else -> Period.ALL
                }
            )
        }
    }

    /** Détail d'une transaction (GET /transactions/{id}) + modification de la catégorie (PUT). */
    private fun showDetailDialog(t: BankTransaction) {
        val sign = if (t.type == Constants.TYPE_INCOME) "Revenu" else "Dépense"
        val text = """
            Description : ${t.description ?: "-"}
            Date : ${t.date}
            Type : $sign
            Montant : ${t.amount.toMoney()}
            Catégorie : ${t.category}
        """.trimIndent()

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Détail de la transaction")
            .setMessage(text)
            .setNegativeButton("Fermer", null)
            .show()
    }

}
