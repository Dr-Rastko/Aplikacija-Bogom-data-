package com.example.healthcare2.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.healthcare2.databinding.ItemMedicationBinding
import com.example.healthcare2.model.Medication

class MedicationAdapter(
    private val onDelete: ((String) -> Unit)? = null
) : ListAdapter<Medication, MedicationAdapter.MedicationViewHolder>(MedicationDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MedicationViewHolder {
        val binding = ItemMedicationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MedicationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MedicationViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class MedicationViewHolder(private val binding: ItemMedicationBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(med: Medication) {
            binding.tvMedName.text = med.name
            binding.tvMedDose.text = med.dose
            binding.tvMedTime.text = med.time
            
            binding.root.setOnLongClickListener {
                onDelete?.invoke(med.id)
                true
            }
        }
    }

    class MedicationDiffCallback : DiffUtil.ItemCallback<Medication>() {
        override fun areItemsTheSame(oldItem: Medication, newItem: Medication): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Medication, newItem: Medication): Boolean = oldItem == newItem
    }
}
