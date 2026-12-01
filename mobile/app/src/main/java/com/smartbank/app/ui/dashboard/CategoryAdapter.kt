package com.smartbank.app.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.smartbank.app.databinding.ItemCategoryBinding
import com.smartbank.app.domain.CategoryTotal
import com.smartbank.app.ui.common.SimpleDiff
import com.smartbank.app.util.toMoney

class CategoryAdapter :
    ListAdapter<CategoryTotal, CategoryAdapter.Holder>(SimpleDiff<CategoryTotal> { a, b -> a.category == b.category }) {

    class Holder(val binding: ItemCategoryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemCategoryBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = getItem(position)
        with(holder.binding) {
            tvName.text = item.category
            tvAmount.text = "${item.total.toMoney()} • ${item.percent} %"
            progress.progress = item.percent
        }
    }
}
