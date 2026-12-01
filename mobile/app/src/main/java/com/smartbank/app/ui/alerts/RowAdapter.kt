package com.smartbank.app.ui.alerts

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.smartbank.app.databinding.ItemRowBinding
import com.smartbank.app.ui.common.SimpleDiff

/** Une ligne générique (titre / sous-titre / valeur) réutilisée pour alertes, prévisions et anomalies. */
data class RowItem(val id: String, val title: String, val subtitle: String, val trailing: String)

class RowAdapter : ListAdapter<RowItem, RowAdapter.Holder>(SimpleDiff<RowItem> { a, b -> a.id == b.id }) {

    class Holder(val binding: ItemRowBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemRowBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = getItem(position)
        with(holder.binding) {
            tvTitle.text = item.title
            tvSubtitle.text = item.subtitle
            tvTrailing.text = item.trailing
        }
    }
}
