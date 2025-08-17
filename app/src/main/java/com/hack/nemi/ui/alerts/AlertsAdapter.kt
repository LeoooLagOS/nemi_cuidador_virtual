package com.hack.nemi.ui.alerts

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.hack.nemi.databinding.ItemAlertBinding

class AlertsAdapter(private val items: List<Alert>) : RecyclerView.Adapter<AlertsAdapter.AlertViewHolder>() {

    inner class AlertViewHolder(val binding: ItemAlertBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlertViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemAlertBinding.inflate(inflater, parent, false)
        return AlertViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AlertViewHolder, position: Int) {
        val item = items[position]
        holder.binding.textAlertTime.text = item.timeLabel
        holder.binding.textAlertDescription.text = item.description

        // Secondary (acción sugerida / sugerencia)
        if (!item.secondary.isNullOrBlank()) {
            holder.binding.textAlertSuggestion.visibility = View.VISIBLE
            holder.binding.textAlertSuggestion.text = item.secondary
        } else {
            holder.binding.textAlertSuggestion.visibility = View.GONE
        }

        // Categoría
        if (!item.category.isNullOrBlank()) {
            holder.binding.textAlertCategory.visibility = View.VISIBLE
            holder.binding.textAlertCategory.text = "Categoría: ${item.category}"
        } else {
            holder.binding.textAlertCategory.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int = items.size
}
