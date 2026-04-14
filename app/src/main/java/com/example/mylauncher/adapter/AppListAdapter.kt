package com.example.mylauncher.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.greg.databinding.ItemAppNameBinding
import com.example.mylauncher.model.AppInfo

class AppListAdapter(
    private val onAppClick: (AppInfo) -> Unit
) : RecyclerView.Adapter<AppListAdapter.AppNameViewHolder>() {

    private var apps: List<AppInfo> = emptyList()

    fun updateApps(list: List<AppInfo>) {
        apps = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppNameViewHolder {
        val binding = ItemAppNameBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AppNameViewHolder(binding)
    }

    override fun getItemCount(): Int = apps.size

    override fun onBindViewHolder(holder: AppNameViewHolder, position: Int) {
        holder.bind(apps[position])
    }

    inner class AppNameViewHolder(private val binding: ItemAppNameBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(app: AppInfo) {
            binding.appNameText.text = app.name
            binding.root.setOnClickListener { onAppClick(app) }
        }
    }
}
