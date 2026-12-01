package com.smartbank.app.ui.accounts

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.core.view.isVisible
import com.smartbank.app.data.model.Account
import com.smartbank.app.databinding.ItemAccountBinding
import com.smartbank.app.ui.common.SimpleDiff
import com.smartbank.app.util.toMoney

class AccountAdapter : ListAdapter<Account, AccountAdapter.Holder>(SimpleDiff<Account> { a, b -> a.id == b.id }) {
    class Holder(val binding: ItemAccountBinding) : RecyclerView.ViewHolder(binding.root)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(ItemAccountBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    override fun onBindViewHolder(holder: Holder, position: Int) { val a = getItem(position); with(holder.binding) { tvName.text = a.displayName; tvBank.text = "${a.bankName} • ${a.accountNumber ?: "—"}"; tvBalance.text = a.balance.toMoney(); btnRename.isVisible = false; btnDelete.isVisible = false } }
}
