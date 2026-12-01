package com.smartbank.app.ui.alerts

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import com.smartbank.app.databinding.FragmentAlertsBinding
import com.smartbank.app.domain.BudgetLevel
import com.smartbank.app.ui.budgets.BudgetViewModel
import com.smartbank.app.ui.common.*
import com.smartbank.app.util.toMoney
import java.time.LocalDate

class AlertsFragment : BaseFragment<FragmentAlertsBinding>(FragmentAlertsBinding::inflate) {

    private val budgetViewModel: BudgetViewModel by viewModels {
        ViewModelFactory(appContainer())
    }

    private val adapter = RowAdapter()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvBudgetAlerts.adapter = adapter

        binding.swipe.setOnRefreshListener {
            budgetViewModel.refresh()
        }

        budgetViewModel.alerts.observe(viewLifecycleOwner) { alerts ->
            val today = LocalDate.now().toString()

            val rows = alerts.map {
                val label = if (it.level == BudgetLevel.EXCEEDED) {
                    "Budget dépassé"
                } else {
                    "Budget bientôt atteint"
                }

                RowItem(
                    id = it.budget.id.toString(),
                    title = "${it.budget.category} : $label",
                    subtitle = "${it.percent}% consommé • $today",
                    trailing = "${it.spent.toMoney()} / ${it.budget.amount.toMoney()}"
                )
            }

            adapter.submitList(rows)
            binding.tvNoBudgetAlerts.isVisible = alerts.isEmpty()
        }

        budgetViewModel.loading.observe(viewLifecycleOwner) {
            binding.swipe.isRefreshing = it
        }

        budgetViewModel.message.observeEvent(viewLifecycleOwner) {
            toast(it)
        }
    }
}
