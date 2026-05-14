package com.arogyasahaya.local.ui.fragments

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.arogyasahaya.local.R
import com.arogyasahaya.local.database.AppDatabase
import com.arogyasahaya.local.database.AdherenceLogEntity
import com.arogyasahaya.local.databinding.FragmentDashboardBinding
import com.arogyasahaya.local.repository.MedicineRepository
import com.arogyasahaya.local.repository.ProfileRepository
import com.arogyasahaya.local.repository.VitalRepository
import com.arogyasahaya.local.viewmodel.*

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val profileViewModel: ProfileViewModel by viewModels {
        val db = AppDatabase.getDatabase(requireContext())
        ProfileViewModelFactory(ProfileRepository(db.userDao()))
    }

    private val medicineViewModel: MedicineViewModel by viewModels {
        val db = AppDatabase.getDatabase(requireContext())
        MedicineViewModelFactory(MedicineRepository(db.medicineDao()))
    }

    private val vitalViewModel: VitalViewModel by viewModels {
        val db = AppDatabase.getDatabase(requireContext())
        VitalViewModelFactory(VitalRepository(db.vitalDao()))
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupGridMenu()
        observeData()
    }

    private fun setupGridMenu() {
        binding.cardMedicines.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, PillReminderFragment())
                .addToBackStack(null)
                .commit()
        }

        binding.cardVitals.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, VitalLogFragment())
                .addToBackStack(null)
                .commit()
        }

        binding.cardASHA.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, AshaConnectFragment())
                .addToBackStack(null)
                .commit()
        }

        binding.cardSOS.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, SosFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    private fun observeData() {
        // Observe Profile
        val sessionManager = com.arogyasahaya.local.util.SessionManager(requireContext())
        sessionManager.getUserEmail()?.let { profileViewModel.loadProfile(it) }

        profileViewModel.userProfile.observe(viewLifecycleOwner) { profile ->
            binding.tvGreeting.text = "Namaste, ${profile?.name ?: sessionManager.getUserName()}!"
        }

        // Observe Medicines
        medicineViewModel.allMedicines.observe(viewLifecycleOwner) { medicines ->
            binding.rvPendingMeds.layoutManager = LinearLayoutManager(requireContext())
            binding.rvPendingMeds.adapter = PendingMedicineAdapter(medicines) { med ->
                // Log as taken
                val db = AppDatabase.getDatabase(requireContext())
                lifecycleScope.launchWhenStarted {
                    db.adherenceDao().insertLog(AdherenceLogEntity(medicineId = med.id, medicineName = med.name))
                    Toast.makeText(context, "${med.name} taken", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // Observe Vitals
        vitalViewModel.allVitalLogs.observe(viewLifecycleOwner) { logs ->
            val latest = logs.firstOrNull()
            if (latest != null) {
                binding.tvLatestBP.text = "BP: ${latest.systolic}/${latest.diastolic} mmHg"
                binding.tvLatestHR.text = "Heart Rate: ${latest.heartRate} bpm"
                
                // Status Indicator
                val color = when {
                    latest.systolic > 140 || latest.diastolic > 90 -> Color.RED
                    latest.systolic > 130 || latest.diastolic > 85 -> Color.parseColor("#FFBF00") // Amber
                    else -> Color.parseColor("#1B5E20") // Green
                }
                binding.vitalIndicator.setBackgroundColor(color)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
