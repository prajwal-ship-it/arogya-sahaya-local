package com.arogyasahaya.local.ui.fragments

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.arogyasahaya.local.database.MedicineEntity
import com.arogyasahaya.local.databinding.ItemPendingMedicineBinding

class PendingMedicineAdapter(
    private val medicines: List<MedicineEntity>,
    private val onTaken: (MedicineEntity) -> Unit
) : RecyclerView.Adapter<PendingMedicineAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemPendingMedicineBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPendingMedicineBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val medicine = medicines[position]
        holder.binding.tvMedName.text = medicine.name
        holder.binding.tvMedTime.text = medicine.timing
        holder.binding.cbTaken.isChecked = false
        holder.binding.cbTaken.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                onTaken(medicine)
            }
        }
    }

    override fun getItemCount() = medicines.size
}
