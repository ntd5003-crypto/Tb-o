package com.notificationsaver.app

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.notificationsaver.app.databinding.ItemAppGroupBinding

class AppGroupAdapter(
    private val onClick: (String) -> Unit
) : ListAdapter<AppInfo, AppGroupAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAppGroupBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemAppGroupBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: AppInfo) {
            binding.appName.text = item.appName
            binding.packageName.text = item.packageName
            binding.root.setOnClickListener { onClick(item.packageName) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<AppInfo>() {
        override fun areItemsTheSame(old: AppInfo, new: AppInfo) = old.packageName == new.packageName
        override fun areContentsTheSame(old: AppInfo, new: AppInfo) = old == new
    }
}
