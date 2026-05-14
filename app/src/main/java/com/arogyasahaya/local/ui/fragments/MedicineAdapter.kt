package com.arogyasahaya.local.ui.fragments

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.arogyasahaya.local.database.MedicineEntity
import com.arogyasahaya.local.databinding.ItemMedicineBinding
import com.google.android.material.chip.Chip

class MedicineAdapter : ListAdapter<MedicineEntity, MedicineAdapter.MedicineViewHolder>(MedicineDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MedicineViewHolder {
        val binding = ItemMedicineBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MedicineViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MedicineViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class MedicineViewHolder(private val binding: ItemMedicineBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(medicine: MedicineEntity) {
            binding.tvMedicineName.text = medicine.name
            binding.tvDosage.text = medicine.dosage
            
            binding.chipGroupTimings.removeAllViews()
            val timings = medicine.timing.split(",")
            for (timing in timings) {
                if (timing.isNotBlank()) {
                    val chip = Chip(binding.root.context).apply {
                        text = timing
                        isCheckable = false
                    }
                    binding.chipGroupTimings.addView(chip)
                }
            }
        }
    }

    class MedicineDiffCallback : DiffUtil.ItemCallback<MedicineEntity>() {
        override fun areItemsTheSame(oldItem: MedicineEntity, newItem: MedicineEntity): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: MedicineEntity, newItem: MedicineEntity): Boolean = oldItem == newItem
    }
}
