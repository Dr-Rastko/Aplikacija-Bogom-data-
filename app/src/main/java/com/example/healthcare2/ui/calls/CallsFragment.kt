package com.example.healthcare2.ui.calls

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.healthcare2.HealthcareApp
import com.example.healthcare2.R
import com.example.healthcare2.databinding.FragmentCallsBinding
import com.example.healthcare2.model.Contact
import com.example.healthcare2.ui.ContactAdapter
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.UUID

class CallsFragment : Fragment(R.layout.fragment_calls) {

    private lateinit var binding: FragmentCallsBinding
    private val adapter = ContactAdapter(
        onClick = { contact -> callContact(contact.phone) },
        onDelete = { id -> deleteContact(id) }
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentCallsBinding.bind(view)

        binding.rvContacts.layoutManager = LinearLayoutManager(context)
        binding.rvContacts.adapter = adapter

        val app = requireActivity().application as HealthcareApp

        lifecycleScope.launch {
            app.database.contactDao().getAll().collectLatest { contacts ->
                if (contacts.isEmpty()) {
                    // Seed default contact if empty
                    val defaultContact = Contact(
                        id = UUID.randomUUID().toString(),
                        name = "Hitna Pomoć",
                        phone = "194",
                        relation = "Hitna služba",
                        isEmergency = true
                    )
                    app.database.contactDao().insert(defaultContact)
                }
                adapter.submitList(contacts)
            }
        }

        binding.fabAdd.setOnClickListener {
            showAddDialog()
        }
    }

    private fun callContact(phone: String) {
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:$phone")
        }
        startActivity(intent)
    }

    private fun showAddDialog() {
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 40, 50, 10)
        }

        val etName = EditText(context).apply { hint = "Ime" }
        val etPhone = EditText(context).apply { hint = "Broj telefona" }
        val etRelation = EditText(context).apply { hint = "Odnos (npr. Sin, Ćerka)" }

        layout.addView(etName)
        layout.addView(etPhone)
        layout.addView(etRelation)

        AlertDialog.Builder(requireContext())
            .setTitle("Dodaj Kontakt")
            .setView(layout)
            .setPositiveButton("Dodaj") { _, _ ->
                val name = etName.text.toString()
                val phone = etPhone.text.toString()
                val relation = etRelation.text.toString()

                if (name.isBlank() || phone.isBlank()) {
                    Toast.makeText(context, "Ime i broj su obavezni", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val contact = Contact(
                    id = UUID.randomUUID().toString(),
                    name = name,
                    phone = phone,
                    relation = relation,
                    isEmergency = false
                )

                lifecycleScope.launch {
                    (requireActivity().application as HealthcareApp).database.contactDao().insert(contact)
                }
            }
            .setNegativeButton("Otkaži", null)
            .show()
    }

    private fun deleteContact(id: String) {
        AlertDialog.Builder(requireContext())
            .setTitle("Obriši kontakt?")
            .setPositiveButton("Da") { _, _ ->
                lifecycleScope.launch {
                    (requireActivity().application as HealthcareApp).database.contactDao().delete(id)
                }
            }
            .setNegativeButton("Ne", null)
            .show()
    }
}
