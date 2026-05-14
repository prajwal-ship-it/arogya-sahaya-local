package com.arogyasahaya.local.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.arogyasahaya.local.database.AppDatabase
import com.arogyasahaya.local.database.HealthEventEntity
import com.arogyasahaya.local.databinding.FragmentAdminBinding
import kotlinx.coroutines.launch

class AdminFragment : Fragment() {

    private var _binding: FragmentAdminBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val db = AppDatabase.getDatabase(requireContext())
        val userDao = db.userDao()
        val eventDao = db.eventDao()

        // 1. Check number of users
        lifecycleScope.launch {
            val count = userDao.getUserCount()
            binding.tvUserCount.text = count.toString()
        }

        // 2. Add an event
        binding.btnAddEventAdmin.setOnClickListener {
            val name = binding.etAdminEventName.text.toString()
            val date = binding.etAdminEventDate.text.toString()

            if (name.isNotBlank() && date.isNotBlank()) {
                lifecycleScope.launch {
                    eventDao.insertEvent(
                        HealthEventEntity(
                            name = name,
                            date = date,
                            time = "10:00 AM",
                            location = "General Hospital",
                            category = "ADMIN",
                            description = "Added by admin",
                            lat = null,
                            lng = null
                        )
                    )
                    Toast.makeText(context, "Event added successfully!", Toast.LENGTH_SHORT).show()
                    binding.etAdminEventName.text.clear()
                    binding.etAdminEventDate.text.clear()
                }
            } else {
                Toast.makeText(context, "Please fill name and date", Toast.LENGTH_SHORT).show()
            }
        }

        // 3. Make an announcement
        binding.btnPostAnnouncement.setOnClickListener {
            val announcement = binding.etAnnouncement.text.toString()
            if (announcement.isNotBlank()) {
                // In a real app, this would go to a database table.
                // For now, we simulate it with a Toast and clearing the field.
                Toast.makeText(context, "Announcement Posted: $announcement", Toast.LENGTH_LONG).show()
                binding.etAnnouncement.text.clear()
            } else {
                Toast.makeText(context, "Please type something", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
