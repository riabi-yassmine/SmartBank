package com.smartbank.app.ui.budgets

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.smartbank.app.databinding.ItemBudgetBinding
import com.smartbank.app.domain.BudgetLevel
import com.smartbank.app.domain.BudgetStatus
import com.smartbank.app.ui.common.SimpleDiff
import com.smartbank.app.util.toMoney

class BudgetAdapter(
    private val onEdit: (BudgetStatus) -> Unit,
    private val onDelete: (BudgetStatus) -> Unit
) : ListAdapter<BudgetStatus, BudgetAdapter.Holder>(SimpleDiff<BudgetStatus> { a, b -> a.budget.id == b.budget.id }) {

    class Holder(val binding: ItemBudgetBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemBudgetBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val s = getItem(position)
        val color = when (s.level) {
            BudgetLevel.OK -> Color.parseColor("#2E7D32")
            BudgetLevel.WARNING -> Color.parseColor("#EF6C00")
            BudgetLevel.EXCEEDED -> Color.parseColor("#C62828")
        }
        with(holder.binding) {
            tvCategory.text = s.budget.category
            tvAmounts.text = "${s.spent.toMoney()} / ${s.budget.amount.toMoney()}"
            progress.progress = s.percent.coerceAtMost(100)
            progress.progressTintList = android.content.res.ColorStateList.valueOf(color)
            tvStatus.text = if (s.remaining >= 0) "${s.percent} % • Reste ${s.remaining.toMoney()}"
            else "${s.percent} % • Dépassé de ${(-s.remaining).toMoney()}"
            tvStatus.setTextColor(color)
            btnEdit.setOnClickListener { onEdit(s) }
            btnDelete.setOnClickListener { onDelete(s) }
        }
    }
}
