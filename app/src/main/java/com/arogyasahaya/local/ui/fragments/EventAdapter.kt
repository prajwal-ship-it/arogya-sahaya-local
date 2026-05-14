package com.arogyasahaya.local.ui.fragments

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.arogyasahaya.local.model.HealthEvent
import com.arogyasahaya.local.databinding.ItemEventBinding

class EventAdapter(private val onEventClick: (HealthEvent) -> Unit) : 
    ListAdapter<HealthEvent, EventAdapter.EventViewHolder>(EventDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val binding = ItemEventBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return EventViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class EventViewHolder(private val binding: ItemEventBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(event: HealthEvent) {
            binding.tvEventName.text = event.name
            binding.tvEventDate.text = "${event.date} • ${event.time}"
            binding.tvLocation.text = event.location
            binding.tvCategory.text = event.category
            
            // Category Background
            val color = when {
                event.category.contains("EYE", ignoreCase = true) -> android.graphics.Color.parseColor("#5C6BC0")
                event.category.contains("BP", ignoreCase = true) -> android.graphics.Color.parseColor("#66BB6A")
                event.category.contains("VACCINE", ignoreCase = true) -> android.graphics.Color.parseColor("#42A5F5")
                else -> android.graphics.Color.parseColor("#FFA726")
            }
            binding.tvCategory.background.setTint(color)

            // Highlight logic
            if (event.isHighlighted) {
                binding.eventCard.strokeWidth = 6
                binding.eventCard.strokeColor = color
            } else {
                binding.eventCard.strokeWidth = 0
            }
            
            binding.root.setOnClickListener { onEventClick(event) }
        }
    }

    class EventDiffCallback : DiffUtil.ItemCallback<HealthEvent>() {
        override fun areItemsTheSame(oldItem: HealthEvent, newItem: HealthEvent): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: HealthEvent, newItem: HealthEvent): Boolean = oldItem == newItem
    }
}
