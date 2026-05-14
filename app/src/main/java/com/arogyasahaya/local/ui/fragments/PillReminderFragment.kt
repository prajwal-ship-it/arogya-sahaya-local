package com.arogyasahaya.local.ui.fragments

import android.app.TimePickerDialog
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.*
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.arogyasahaya.local.database.AppDatabase
import com.arogyasahaya.local.database.MedicineEntity
import com.arogyasahaya.local.databinding.DialogAddMedicineBinding
import com.arogyasahaya.local.databinding.FragmentPillReminderBinding
import com.arogyasahaya.local.repository.MedicineRepository
import com.arogyasahaya.local.service.GeminiService
import com.arogyasahaya.local.viewmodel.MedicineViewModel
import com.arogyasahaya.local.viewmodel.MedicineViewModelFactory
import com.arogyasahaya.local.worker.ReminderScheduler
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.io.File
import java.util.*

class PillReminderFragment : Fragment() {

    private var _binding: FragmentPillReminderBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MedicineViewModel by viewModels {
        val db = AppDatabase.getDatabase(requireContext())
        MedicineViewModelFactory(MedicineRepository(db.medicineDao()))
    }

    private lateinit var adapter: MedicineAdapter
    private lateinit var scheduler: ReminderScheduler
    private val geminiService = GeminiService()

    private var photoUri: Uri? = null
    private val takePicture = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            photoUri?.let { uri -> processPrescriptionImage(uri) }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentPillReminderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        scheduler = ReminderScheduler(requireContext())
        setupRecyclerView()

        viewModel.allMedicines.observe(viewLifecycleOwner) { medicines ->
            adapter.submitList(medicines)
        }

        binding.fabAddMedicine.setOnClickListener {
            showAddMedicineDialog()
        }

        binding.btnScanPrescription.setOnClickListener {
            startCamera()
        }
    }

    private fun startCamera() {
        val photoFile = File(requireContext().getExternalFilesDir("Pictures"), "prescription_${System.currentTimeMillis()}.jpg")
        photoUri = FileProvider.getUriForFile(requireContext(), "com.arogyasahaya.local.fileprovider", photoFile)
        takePicture.launch(photoUri)
    }

    private fun processPrescriptionImage(uri: Uri) {
        val inputStream = requireContext().contentResolver.openInputStream(uri)
        val bitmap = BitmapFactory.decodeStream(inputStream)
        
        Toast.makeText(context, "Reading prescription with AI...", Toast.LENGTH_LONG).show()

        lifecycleScope.launch {
            val jsonResult = geminiService.readPrescription(bitmap)
            try {
                val array = JSONArray(jsonResult)
                if (array.length() == 0) {
                    Toast.makeText(context, "Could not read prescription clearly. Please add medicines manually.", Toast.LENGTH_LONG).show()
                    return@launch
                }
                
                Toast.makeText(context, "Found ${array.length()} medicines — confirm each", Toast.LENGTH_SHORT).show()
                
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    showAddMedicineDialog(
                        name = obj.optString("name"),
                        dosage = obj.optString("dosage"),
                        timing = obj.optString("timing")
                    )
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Could not read prescription clearly. Please add medicines manually.", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = MedicineAdapter()
        binding.rvMedicines.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMedicines.adapter = adapter

        val swipeHandler = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, t: RecyclerView.ViewHolder): Boolean = false
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val medicine = adapter.currentList[position]
                viewModel.delete(medicine)
                scheduler.cancelReminder(medicine.id)
            }
        }
        ItemTouchHelper(swipeHandler).attachToRecyclerView(binding.rvMedicines)
    }

    private fun showAddMedicineDialog(
        name: String? = null,
        dosage: String? = null,
        timing: String? = null
    ) {
        val dialog = BottomSheetDialog(requireContext())
        val dialogBinding = DialogAddMedicineBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)

        // Pre-fill if scanning
        name?.let { dialogBinding.etMedicineName.setText(it) }
        dosage?.let { dialogBinding.etDosage.setText(it) }
        timing?.let {
            if (it.contains("Morning", ignoreCase = true)) dialogBinding.tbMorning.isChecked = true
            if (it.contains("Afternoon", ignoreCase = true)) dialogBinding.tbAfternoon.isChecked = true
            if (it.contains("Night", ignoreCase = true)) dialogBinding.tbNight.isChecked = true
        }

        // Maps to store selected times for each timing
        val selectedTimes = mutableMapOf<String, Pair<Int, Int>>()

        fun showTimePicker(timingType: String) {
            val c = Calendar.getInstance()
            TimePickerDialog(requireContext(), { _, h, m ->
                selectedTimes[timingType] = Pair(h, m)
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), false).show()
        }

        dialogBinding.tbMorning.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) showTimePicker("Morning")
        }
        dialogBinding.tbAfternoon.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) showTimePicker("Afternoon")
        }
        dialogBinding.tbNight.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) showTimePicker("Night")
        }

        dialogBinding.btnSaveMedicine.setOnClickListener {
            val name = dialogBinding.etMedicineName.text.toString()
            val dosage = dialogBinding.etDosage.text.toString()
            val timingsList = mutableListOf<String>()
            if (dialogBinding.tbMorning.isChecked) timingsList.add("Morning")
            if (dialogBinding.tbAfternoon.isChecked) timingsList.add("Afternoon")
            if (dialogBinding.tbNight.isChecked) timingsList.add("Night")

            if (name.isBlank() || timingsList.isEmpty()) return@setOnClickListener

            val medicine = MedicineEntity(
                name = name,
                dosage = dosage,
                timing = timingsList.joinToString(","),
                reminderEnabled = true
            )
            
            // In a production app, we'd wait for the ID. 
            // For this local app, we can listen for the next emitted list 
            // and find the matching medicine to schedule.
            // Simplified: we'll use a unique tag to identify the new insertion.
            
            viewModel.insert(medicine)
            
            // We observe the list and schedule once the new item appears with an ID
            viewModel.allMedicines.observe(viewLifecycleOwner) { medicines ->
                val savedMed = medicines.find { it.name == name && it.dosage == dosage && it.id != 0 }
                savedMed?.let { med ->
                    timingsList.forEach { type ->
                        selectedTimes[type]?.let { (h, m) ->
                            scheduler.scheduleDailyReminder(med, type, h, m)
                        }
                    }
                }
            }
            
            dialog.dismiss()
        }
        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
