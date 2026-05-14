package com.arogyasahaya.local.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.arogyasahaya.local.R
import com.arogyasahaya.local.databinding.FragmentAshaConnectBinding
import com.arogyasahaya.local.viewmodel.AshaViewModel
import com.arogyasahaya.local.viewmodel.AshaViewModelFactory
import com.arogyasahaya.local.repository.EventRepository
import com.arogyasahaya.local.database.AppDatabase
import java.util.*

class AshaConnectFragment : Fragment() {

    private var _binding: FragmentAshaConnectBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AshaViewModel by viewModels {
        val db = AppDatabase.getDatabase(requireContext())
        AshaViewModelFactory(EventRepository(db.eventDao()))
    }
    private lateinit var adapter: EventAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAshaConnectBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupCalendar()

        binding.fabAddEvent.setOnClickListener {
            showAddEventDialog()
        }

        viewModel.events.observe(viewLifecycleOwner) { events ->
            adapter.submitList(events)
            
            // Scroll to highlighted item if exists
            val highlightIndex = events.indexOfFirst { it.isHighlighted }
            if (highlightIndex != -1) {
                binding.rvEvents.smoothScrollToPosition(highlightIndex)
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = EventAdapter { event ->
            showEventDetails(event)
        }
        binding.rvEvents.layoutManager = LinearLayoutManager(requireContext())
        binding.rvEvents.adapter = adapter
    }

    private fun showEventDetails(event: com.arogyasahaya.local.model.HealthEvent) {
        val bottomSheetDialog = com.google.android.material.bottomsheet.BottomSheetDialog(requireContext())
        val view = layoutInflater.inflate(R.layout.bottom_sheet_event_details, null)
        
        val tvCategory = view.findViewById<android.widget.TextView>(R.id.tvDetailCategory)
        val tvTitle = view.findViewById<android.widget.TextView>(R.id.tvDetailTitle)
        val tvDateTime = view.findViewById<android.widget.TextView>(R.id.tvDetailDateTime)
        val tvLocation = view.findViewById<android.widget.TextView>(R.id.tvDetailLocation)
        val tvDescription = view.findViewById<android.widget.TextView>(R.id.tvDetailDescription)
        val btnDirections = view.findViewById<android.widget.Button>(R.id.btnGetDirections)

        tvCategory.text = event.category
        tvTitle.text = event.name
        tvDateTime.text = "${event.date} • ${event.time}"
        tvLocation.text = event.location
        tvDescription.text = event.description

        // Category color
        val color = when {
            event.category.contains("EYE", ignoreCase = true) -> android.graphics.Color.parseColor("#5C6BC0")
            event.category.contains("BP", ignoreCase = true) -> android.graphics.Color.parseColor("#66BB6A")
            event.category.contains("VACCINE", ignoreCase = true) -> android.graphics.Color.parseColor("#42A5F5")
            else -> android.graphics.Color.parseColor("#FFA726")
        }
        tvCategory.background.setTint(color)

        btnDirections.setOnClickListener {
            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW)
            val uri = if (event.lat != null && event.lng != null) {
                "geo:${event.lat},${event.lng}?q=${event.lat},${event.lng}(${event.name})"
            } else {
                "geo:0,0?q=${event.location}"
            }
            intent.data = android.net.Uri.parse(uri)
            startActivity(intent)
        }

        bottomSheetDialog.setContentView(view)
        bottomSheetDialog.show()
    }

    private fun showAddEventDialog() {
        val dialog = com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext()).create()
        val view = layoutInflater.inflate(R.layout.dialog_add_event, null)
        
        val etName = view.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etEventName)
        val etCategory = view.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etCategory)
        val etDate = view.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etDate)
        val etTime = view.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etTime)
        val etLocation = view.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etLocation)
        val etLat = view.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etLat)
        val etLng = view.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etLng)
        val etDescription = view.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etDescription)
        val btnPick = view.findViewById<android.widget.Button>(R.id.btnPickLocation)
        val btnSave = view.findViewById<android.widget.Button>(R.id.btnSaveEvent)

        btnPick.setOnClickListener {
            // Simulate location picking
            etLat.setText("19.0760")
            etLng.setText("72.8777")
            Toast.makeText(context, "Location picked from map!", Toast.LENGTH_SHORT).show()
        }

        btnSave.setOnClickListener {
            val name = etName.text.toString()
            val category = etCategory.text.toString()
            val date = etDate.text.toString()
            val time = etTime.text.toString()
            val location = etLocation.text.toString()
            val lat = etLat.text.toString().toDoubleOrNull()
            val lng = etLng.text.toString().toDoubleOrNull()
            val description = etDescription.text.toString()

            if (name.isNotEmpty() && date.isNotEmpty()) {
                val newEvent = com.arogyasahaya.local.model.HealthEvent(
                    id = (System.currentTimeMillis() % Int.MAX_VALUE).toInt(),
                    name = name,
                    date = date,
                    time = time,
                    location = location,
                    category = category.ifEmpty { "GENERAL" },
                    description = description,
                    lat = lat,
                    lng = lng
                )
                viewModel.addEvent(newEvent)
                dialog.dismiss()
                Toast.makeText(context, "Event Saved Correctly!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Please enter name and date", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.setView(view)
        dialog.show()
    }

    private fun setupCalendar() {
        binding.calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            // Format to match "yyyy-MM-dd"
            val dateString = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)
            viewModel.highlightEventForDate(dateString)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
