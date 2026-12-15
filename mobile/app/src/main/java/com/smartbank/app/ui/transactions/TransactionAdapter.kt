package com.smartbank.app.ui.transactions

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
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
            tvIcon.text = t.category.take(1).uppercase()
            tvMeta.text = "${formatDay(t.date)} • ${t.category}"
            // US26 : alerte IA présentée comme « à vérifier », jamais comme une fraude
            tvReview.isVisible = t.suspicious
            tvAmount.text = (if (isIncome) "+ " else "- ") + t.amount.toMoney()
            tvAmount.setTextColor(if (isIncome) Color.parseColor("#16A34A") else Color.parseColor("#E5484D"))
            root.setOnClickListener { onClick(t) }
        }
    }
}

/** AAAA-MM-JJ → JJ/MM/AAAA, comme sur le Web. */
fun formatDay(date: String): String {
    val d = date.take(10).split("-")
    return if (d.size == 3) "${d[2]}/${d[1]}/${d[0]}" else date
}
