package com.example.healthcare2.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.healthcare2.HealthcareApp
import com.example.healthcare2.R
import com.example.healthcare2.model.UserProfile

class AuthFragment : Fragment(R.layout.fragment_auth) {

    private var selectedImageUri: String? = null

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedImageUri = it.toString()
            view?.findViewById<ImageView>(R.id.profileImage)?.setImageURI(it)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val app = requireActivity().application as HealthcareApp
        // Check if user already exists
        if (app.userPreferences.getUser() != null) {
            findNavController().navigate(R.id.action_authFragment_to_homeFragment)
            return
        }

        view.findViewById<View>(R.id.btnCamera).setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        view.findViewById<View>(R.id.btnStart).setOnClickListener {
            val name = view.findViewById<EditText>(R.id.etName).text.toString()
            if (name.isBlank()) {
                Toast.makeText(context, getString(R.string.alert_enter_name), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val user = UserProfile(
                name = name,
                image = selectedImageUri,
                age = "",
                emergencyPhone = ""
            )
            app.userPreferences.saveUser(user)
            findNavController().navigate(R.id.action_authFragment_to_homeFragment)
        }
    }
}
