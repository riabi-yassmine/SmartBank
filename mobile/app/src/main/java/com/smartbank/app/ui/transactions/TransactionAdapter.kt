package com.smartbank.app.ui.transactions

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.smartbank.app.data.model.BankTransaction
import com.smartbank.app.databinding.ItemTransactionBinding
import com.smartbank.app.ui.common.SimpleDiff
import com.smartbank.app.util.Constants
import com.smartbank.app.util.toMoney

class TransactionAdapter(private val onClick: (BankTransaction) -> Unit) :
    ListAdapter<BankTransaction, TransactionAdapter.Holder>(SimpleDiff<BankTransaction> { a, b -> a.id == b.id }) {

    class Holder(val binding: ItemTransactionBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemTransactionBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val t = getItem(position)
        val isIncome = t.type == Constants.TYPE_INCOME
        with(holder.binding) {
            tvDescription.text = t.description?.takeIf { it.isNotBlank() } ?: t.category
            tvMeta.text = "${t.date} • ${t.category}" + if (t.suspicious) " • ⚠ À vérifier" else ""
            tvAmount.text = (if (isIncome) "+ " else "- ") + t.amount.toMoney()
            tvAmount.setTextColor(if (isIncome) Color.parseColor("#2E7D32") else Color.parseColor("#C62828"))
            root.setOnClickListener { onClick(t) }
        }
    }
}
