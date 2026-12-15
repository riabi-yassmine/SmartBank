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
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Alertes budgétaires (US16) + prévisions et alertes IA (US27) + analyse des dépenses (CDC §6). */
class AlertsFragment : BaseFragment<FragmentAlertsBinding>(FragmentAlertsBinding::inflate) {

    private val budgetViewModel: BudgetViewModel by viewModels { ViewModelFactory(appContainer()) }
    private val aiViewModel: AiViewModel by viewModels { ViewModelFactory(appContainer()) }

    private val budgetAdapter = RowAdapter()
    private val forecastAdapter = RowAdapter()
    private val anomalyAdapter = RowAdapter()
    private val insightAdapter = RowAdapter()

    private val monthFormat = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.FRENCH)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvBudgetAlerts.adapter = budgetAdapter
        binding.rvForecast.adapter = forecastAdapter
        binding.rvAnomalies.adapter = anomalyAdapter
        binding.rvInsights.adapter = insightAdapter

        binding.swipe.setOnRefreshListener {
            budgetViewModel.refresh()
            aiViewModel.refresh()
        }

        budgetViewModel.alerts.observe(viewLifecycleOwner) { alerts ->
            val today = LocalDate.now().toString()
            budgetAdapter.submitList(alerts.map {
                val label = if (it.level == BudgetLevel.EXCEEDED) "Budget dépassé" else "Budget bientôt atteint"
                RowItem(
                    id = it.budget.id.toString(),
                    title = "${it.budget.category} : $label",
                    subtitle = "${it.percent}% consommé • $today",
                    trailing = "${it.spent.toMoney()} / ${it.budget.amount.toMoney()}"
                )
            })
            binding.tvNoBudgetAlerts.isVisible = alerts.isEmpty()
        }

        aiViewModel.forecast.observe(viewLifecycleOwner) { f ->
            forecastAdapter.submitList(f?.forecasts?.map {
                RowItem(
                    id = it.month,
                    title = YearMonth.parse(it.month).format(monthFormat).replaceFirstChar { c -> c.uppercase() },
                    subtitle = "Solde prévisionnel",
                    trailing = it.predictedBalance.toMoney()
                )
            } ?: emptyList())
            if (f != null) {
                binding.tvForecastNotice.text = "Estimation indicative — ${f.notice}"
                binding.tvForecastQuality.text = if (f.mae != null && f.rmse != null) {
                    "Solde actuel : ${f.currentBalance.toMoney()} • MAE ${f.mae.toMoney()} • RMSE ${f.rmse.toMoney()}"
                } else {
                    "Solde actuel : ${f.currentBalance.toMoney()} • ${f.evaluationNotice}"
                }
            }
        }
        aiViewModel.forecastError.observe(viewLifecycleOwner) { error ->
            if (error != null) {
                binding.tvForecastNotice.text = error
                binding.tvForecastQuality.text = ""
            }
        }

        aiViewModel.anomalies.observe(viewLifecycleOwner) { report ->
            if (report == null) return@observe
            binding.tvAnomalyNotice.text = report.notice
            anomalyAdapter.submitList(report.transactions.map {
                RowItem(
                    id = it.id.toString(),
                    title = "⚠ À vérifier : ${it.description ?: it.category}",
                    subtitle = "${it.date} • ${it.anomalyReason ?: it.category}",
                    trailing = it.amount.toMoney()
                )
            })
            binding.tvNoAnomalies.isVisible = report.transactions.isEmpty()
            binding.tvAnomalyQuality.text = if (report.precision != null && report.recall != null) {
                String.format(Locale.FRANCE, "Qualité du modèle : précision %.1f %% • rappel %.1f %%",
                    report.precision * 100, report.recall * 100)
            } else ""
        }

        aiViewModel.insights.observe(viewLifecycleOwner) { data ->
            if (data == null) return@observe
            binding.tvInsightsSummary.text = if (data.monthsAnalyzed > 0) {
                buildString {
                    append("Sur ${data.monthsAnalyzed} mois (${data.period}) : ")
                    append("revenus ${data.monthlyIncome.toMoney()} / mois, dépenses ${data.monthlyExpenses.toMoney()} / mois")
                    data.savingsRate?.let { append(String.format(Locale.FRANCE, ", épargne %.1f %%", it)) }
                    append(".")
                }
            } else ""
            insightAdapter.submitList(data.categories.map {
                RowItem(
                    id = it.category,
                    title = it.category,
                    subtitle = String.format(Locale.FRANCE, "%.1f %% des dépenses", it.share) +
                        (it.changePercent?.let { c -> String.format(Locale.FRANCE, " • %+.1f %% le mois dernier", c) } ?: ""),
                    trailing = "${it.monthlyAverage.toMoney()} / mois"
                )
            })
            binding.tvRecommendations.text = data.recommendations.joinToString("\n") { "• $it" }
            binding.tvInsightsNotice.text = data.notice
        }

        budgetViewModel.loading.observe(viewLifecycleOwner) { binding.swipe.isRefreshing = it }
        aiViewModel.loading.observe(viewLifecycleOwner) { binding.swipe.isRefreshing = it }
        budgetViewModel.message.observeEvent(viewLifecycleOwner) { toast(it) }
        aiViewModel.message.observeEvent(viewLifecycleOwner) { toast(it) }
    }
}
