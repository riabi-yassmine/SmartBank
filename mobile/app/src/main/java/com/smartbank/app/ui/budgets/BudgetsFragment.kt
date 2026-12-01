package com.smartbank.app.ui.budgets

import android.content.DialogInterface
import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.smartbank.app.data.model.Budget
import com.smartbank.app.data.model.Category
import com.smartbank.app.databinding.DialogBudgetBinding
import com.smartbank.app.databinding.FragmentBudgetsBinding
import com.smartbank.app.ui.common.*
import com.smartbank.app.util.Validators
import com.smartbank.app.util.toLabel

class BudgetsFragment : BaseFragment<FragmentBudgetsBinding>(FragmentBudgetsBinding::inflate) {
    private val viewModel: BudgetViewModel by viewModels { ViewModelFactory(appContainer()) }
    private var categories: List<Category> = emptyList()
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val adapter = BudgetAdapter(onEdit = { showBudgetDialog(it.budget) }, onDelete = { confirmDelete(it.budget) })
        binding.rvBudgets.adapter = adapter
        binding.monthNav.btnPrev.setOnClickListener { viewModel.previousMonth() }
        binding.monthNav.btnNext.setOnClickListener { viewModel.nextMonth() }
        binding.btnAddBudget.setOnClickListener { if (categories.isEmpty()) { toast("Chargement des catégories…"); viewModel.loadCategories() } else showBudgetDialog(null) }
        binding.swipe.setOnRefreshListener { viewModel.refresh() }
        viewModel.categories.observe(viewLifecycleOwner) { categories = it }
        viewModel.selectedMonth.observe(viewLifecycleOwner) { binding.monthNav.tvMonth.text = it.toLabel() }
        viewModel.statuses.observe(viewLifecycleOwner) { adapter.submitList(it); binding.tvEmpty.isVisible = it.isEmpty() }
        viewModel.loading.observe(viewLifecycleOwner) { binding.swipe.isRefreshing = it }
        viewModel.message.observeEvent(viewLifecycleOwner) { toast(it) }
    }
    private fun showBudgetDialog(existing: Budget?) {
        if (categories.isEmpty()) { toast("Aucune catégorie disponible depuis le serveur."); return }
        val b = DialogBudgetBinding.inflate(layoutInflater)
        b.spCategory.adapter = spinnerAdapter(requireContext(), categories.map { it.name })
        if (existing != null) { b.spCategory.setSelection(categories.indexOfFirst { it.id == existing.categoryId }.coerceAtLeast(0)); b.spCategory.isEnabled = false; b.etAmount.setText(existing.amount.toString()) }
        val dialog = MaterialAlertDialogBuilder(requireContext()).setTitle(if (existing == null) "Nouveau budget mensuel" else "Modifier le budget").setView(b.root).setNegativeButton("Annuler", null).setPositiveButton("Enregistrer", null).create()
        dialog.setOnShowListener { dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
            val amount = Validators.parseAmount(b.etAmount.text.toString())
            if (amount == null) { b.etAmount.error = "Montant invalide (> 0)"; return@setOnClickListener }
            if (existing == null) viewModel.createBudget(categories[b.spCategory.selectedItemPosition], amount) else viewModel.updateBudget(existing, amount)
            dialog.dismiss()
        } }
        dialog.show()
    }
    private fun confirmDelete(budget: Budget) { MaterialAlertDialogBuilder(requireContext()).setTitle("Supprimer le budget « ${budget.category} » ?").setNegativeButton("Annuler", null).setPositiveButton("Supprimer") { _, _ -> viewModel.deleteBudget(budget) }.show() }
}
