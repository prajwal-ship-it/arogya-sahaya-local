package com.arogyasahaya.local.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.arogyasahaya.local.R
import com.arogyasahaya.local.database.AppDatabase
import com.arogyasahaya.local.databinding.FragmentProfileBinding
import com.arogyasahaya.local.repository.ProfileRepository
import com.arogyasahaya.local.viewmodel.ProfileViewModel
import com.arogyasahaya.local.viewmodel.ProfileViewModelFactory

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by viewModels {
        val db = AppDatabase.getDatabase(requireContext())
        ProfileViewModelFactory(ProfileRepository(db.userDao()))
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Set language button text initially
        val currentLocales = AppCompatDelegate.getApplicationLocales()
        if (currentLocales.toLanguageTags().contains("hi")) {
            binding.btnChangeLanguage.text = getString(R.string.switch_to_english)
        } else {
            binding.btnChangeLanguage.text = getString(R.string.switch_to_hindi)
        }

        binding.btnChangeLanguage.setOnClickListener {
            val appLocales = if (currentLocales.toLanguageTags().contains("hi")) {
                LocaleListCompat.forLanguageTags("en")
            } else {
                LocaleListCompat.forLanguageTags("hi")
            }
            AppCompatDelegate.setApplicationLocales(appLocales)
        }

        val sessionManager = com.arogyasahaya.local.util.SessionManager(requireContext())
        val userEmail = sessionManager.getUserEmail() ?: ""
        viewModel.loadProfile(userEmail)

        binding.btnLogout.setOnClickListener {
            sessionManager.logout()
            startActivity(android.content.Intent(requireContext(), com.arogyasahaya.local.ui.AuthActivity::class.java))
            requireActivity().finish()
        }

        viewModel.userProfile.observe(viewLifecycleOwner) { profile ->
            profile?.let {
                binding.etName.setText(it.name)
                binding.etAge.setText(it.age.toString())
                binding.etConditions.setText(it.chronicConditions)
                binding.etEmergencyContact.setText(it.emergencyContact)
            }
        }

        binding.btnSave.setOnClickListener {
            val name = binding.etName.text.toString()
            val ageStr = binding.etAge.text.toString()
            val age = ageStr.toIntOrNull() ?: 0
            val conditions = binding.etConditions.text.toString()
            val contact = binding.etEmergencyContact.text.toString()

            if (name.isBlank() || contact.isBlank()) {
                Toast.makeText(context, getString(R.string.fill_required), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val currentProfile = viewModel.userProfile.value
            val updatedProfile = com.arogyasahaya.local.database.UserProfileEntity(
                id = currentProfile?.id ?: 0,
                name = name,
                email = userEmail,
                passwordHash = currentProfile?.passwordHash ?: "",
                role = currentProfile?.role ?: "user",
                age = age,
                chronicConditions = conditions,
                emergencyContact = contact
            )
            viewModel.saveProfile(updatedProfile)
            Toast.makeText(context, getString(R.string.profile_saved), Toast.LENGTH_LONG).show()

            // Simple navigation to Dashboard
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, DashboardFragment())
                .commit()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
