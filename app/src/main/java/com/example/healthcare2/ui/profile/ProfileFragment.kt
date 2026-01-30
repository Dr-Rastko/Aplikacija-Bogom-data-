package com.example.healthcare2.ui.profile

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.healthcare2.HealthcareApp
import com.example.healthcare2.MainActivity
import com.example.healthcare2.R
import com.example.healthcare2.databinding.FragmentProfileBinding

class ProfileFragment : Fragment(R.layout.fragment_profile) {

    private lateinit var binding: FragmentProfileBinding

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentProfileBinding.bind(view)

        val app = requireActivity().application as HealthcareApp
        val user = app.userPreferences.getUser()

        binding.etName.setText(user?.name)
        user?.image?.let {
            try {
                binding.ivProfile.setImageURI(Uri.parse(it))
            } catch (e: Exception) {
                // Ignore
            }
        }

        binding.btnReset.setOnClickListener {
            app.userPreferences.clearUser()
            // Navigate back to Auth.
            // Since Auth is start destination if no user, we can just restart Activity or handy navigate.
            // But we have BottomNav which needs to hide.
            // Navigation Graph handles it if we navigate to Auth.
            // However, resetting might require clearing back stack.
            
            // Simpler: Restart Application Intent
            val intent = Intent(requireContext(), MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            startActivity(intent)
        }
    }
}
