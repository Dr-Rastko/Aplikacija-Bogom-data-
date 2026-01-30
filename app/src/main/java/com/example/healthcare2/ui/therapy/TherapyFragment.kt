package com.example.healthcare2.ui.therapy

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.CheckBox
import android.widget.TimePicker
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.healthcare2.HealthcareApp
import com.example.healthcare2.R
import com.example.healthcare2.databinding.DialogAddMedBinding
import com.example.healthcare2.databinding.FragmentTherapyBinding
import com.example.healthcare2.model.Medication
import com.example.healthcare2.ui.MedicationAdapter
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.UUID

class TherapyFragment : Fragment(R.layout.fragment_therapy) {

    private lateinit var binding: FragmentTherapyBinding
    private val adapter = MedicationAdapter { id ->
        deleteMedication(id)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentTherapyBinding.bind(view)

        binding.rvMeds.layoutManager = LinearLayoutManager(context)
        binding.rvMeds.adapter = adapter

        val app = requireActivity().application as HealthcareApp

        lifecycleScope.launch {
            app.database.medicationDao().getAll().collectLatest { meds ->
                adapter.submitList(meds)
            }
        }

        binding.fabAdd.setOnClickListener {
            showAddDialog()
        }
    }

    private fun showAddDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_med, null)
        val binding = DialogAddMedBinding.bind(dialogView)
        
        binding.timePicker.setIs24HourView(true)

        AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setPositiveButton("Dodaj") { _, _ ->
                val name = binding.etMedName.text.toString()
                val dose = binding.etMedDose.text.toString()
                val hour = binding.timePicker.hour
                val minute = binding.timePicker.minute
                val time = String.format("%02d:%02d", hour, minute)
                
                if (name.isBlank()) {
                    Toast.makeText(context, "Unesite naziv leka", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val days = if (binding.cbEveryDay.isChecked) {
                    listOf(0, 1, 2, 3, 4, 5, 6)
                } else {
                    listOf(0, 1, 2, 3, 4, 5, 6) // For now just default to everyday if unchecked or implement day picker later
                }

                val med = Medication(
                    id = UUID.randomUUID().toString(),
                    name = name,
                    dose = dose,
                    time = time,
                    days = days
                )

                lifecycleScope.launch {
                    (requireActivity().application as HealthcareApp).database.medicationDao().insert(med)
                }
            }
            .setNegativeButton("Otkaži", null)
            .show()
    }

    private fun deleteMedication(id: String) {
        AlertDialog.Builder(requireContext())
            .setTitle("Obriši lek?")
            .setMessage("Da li ste sigurni da želite da obrišete ovaj lek?")
            .setPositiveButton("Da") { _, _ ->
                lifecycleScope.launch {
                    (requireActivity().application as HealthcareApp).database.medicationDao().delete(id)
                }
            }
            .setNegativeButton("Ne", null)
            .show()
    }
}
