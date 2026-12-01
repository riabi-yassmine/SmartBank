package com.smartbank.app.ui.dashboard

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import com.smartbank.app.databinding.FragmentDashboardBinding
import com.smartbank.app.ui.common.BaseFragment
import com.smartbank.app.ui.common.ViewModelFactory
import com.smartbank.app.ui.common.appContainer
import com.smartbank.app.ui.common.observeEvent
import com.smartbank.app.ui.common.toast
import com.smartbank.app.util.toLabel
import com.smartbank.app.util.toMoney

class DashboardFragment : BaseFragment<FragmentDashboardBinding>(FragmentDashboardBinding::inflate) {

    private val viewModel: DashboardViewModel by viewModels { ViewModelFactory(appContainer()) }
    private val categoryAdapter = CategoryAdapter()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.rvCategories.adapter = categoryAdapter

        binding.monthNav.btnPrev.setOnClickListener { viewModel.previousMonth() }
        binding.monthNav.btnNext.setOnClickListener { viewModel.nextMonth() }
        binding.swipe.setOnRefreshListener { viewModel.refresh() }

        viewModel.selectedMonth.observe(viewLifecycleOwner) { binding.monthNav.tvMonth.text = it.toLabel() }

        viewModel.state.observe(viewLifecycleOwner) { state ->
            binding.tvTotalBalance.text = state.totalBalance.toMoney()
            binding.tvIncome.text = state.summary.income.toMoney()
            binding.tvExpense.text = state.summary.expense.toMoney()
            binding.tvNet.text = "Solde du mois : ${state.summary.net.toMoney()}"
            categoryAdapter.submitList(state.categories)
            binding.tvNoData.isVisible = state.categories.isEmpty()
        }

        viewModel.loading.observe(viewLifecycleOwner) { binding.swipe.isRefreshing = it }
        viewModel.message.observeEvent(viewLifecycleOwner) { toast(it) }
    }
}
