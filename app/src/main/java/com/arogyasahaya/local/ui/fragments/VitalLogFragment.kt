package com.arogyasahaya.local.ui.fragments

import android.content.Context
import android.graphics.Color
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.arogyasahaya.local.database.AppDatabase
import com.arogyasahaya.local.database.VitalLogEntity
import com.arogyasahaya.local.databinding.FragmentVitalLogBinding
import com.arogyasahaya.local.repository.ProfileRepository
import com.arogyasahaya.local.repository.VitalRepository
import com.arogyasahaya.local.service.GeminiService
import com.arogyasahaya.local.viewmodel.ProfileViewModel
import com.arogyasahaya.local.viewmodel.ProfileViewModelFactory
import com.arogyasahaya.local.viewmodel.VitalViewModel
import com.arogyasahaya.local.viewmodel.VitalViewModelFactory
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class VitalLogFragment : Fragment() {

    private var _binding: FragmentVitalLogBinding? = null
    private val binding get() = _binding!!

    private val viewModel: VitalViewModel by viewModels {
        val db = AppDatabase.getDatabase(requireContext())
        VitalViewModelFactory(VitalRepository(db.vitalDao()))
    }

    private val profileViewModel: ProfileViewModel by viewModels {
        val db = AppDatabase.getDatabase(requireContext())
        ProfileViewModelFactory(ProfileRepository(db.userDao()))
    }

    private val geminiService = GeminiService()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVitalLogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupChart()

        binding.btnLogVitals.setOnClickListener {
            val systolic = binding.etSystolic.text.toString().toIntOrNull()
            val diastolic = binding.etDiastolic.text.toString().toIntOrNull()
            val heartRate = binding.etHeartRate.text.toString().toIntOrNull()

            if (systolic == null || diastolic == null || heartRate == null) {
                Toast.makeText(context, "Please enter valid numbers", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val vitalLog = VitalLogEntity(
                systolic = systolic,
                diastolic = diastolic,
                heartRate = heartRate,
                glucoseLevel = null
            )
            viewModel.insert(vitalLog)
            Toast.makeText(context, "Vitals logged successfully!", Toast.LENGTH_SHORT).show()
            
            binding.etSystolic.text.clear()
            binding.etDiastolic.text.clear()
            binding.etHeartRate.text.clear()

            generateInsight()
        }

        viewModel.allVitalLogs.observe(viewLifecycleOwner) { logs ->
            updateChart(logs)
            if (logs.isNotEmpty() && binding.tvHealthInsight.text.startsWith("Saving")) {
                generateInsight()
            }
        }
    }

    private fun isNetworkAvailable(): Boolean {
        val connectivityManager = requireContext().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val nw = connectivityManager.activeNetwork ?: return false
        val actNw = connectivityManager.getNetworkCapabilities(nw) ?: return false
        return when {
            actNw.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
            actNw.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
            actNw.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
            else -> false
        }
    }

    private fun generateInsight() {
        if (!isNetworkAvailable()) {
            binding.tvHealthInsight.text = "Connect to internet to get AI health insights"
            binding.tvHealthInsight.setTextColor(Color.GRAY)
            binding.pbInsight.visibility = View.GONE
            return
        }

        val profile = profileViewModel.userProfile.value
        val logs = viewModel.allVitalLogs.value ?: emptyList()

        if (profile == null) {
            binding.tvHealthInsight.text = "Complete your profile to get personalized AI insights."
            return
        }

        if (logs.isEmpty()) {
            binding.tvHealthInsight.text = "Log some vitals to see AI insights."
            return
        }

        binding.pbInsight.visibility = View.VISIBLE
        binding.tvHealthInsight.visibility = View.INVISIBLE

        lifecycleScope.launch {
            val last7Logs = logs.take(7)
            val bpReadings = last7Logs.map { it.systolic to it.diastolic }
            
            val insight = geminiService.getHealthInsight(
                age = profile.age,
                conditions = profile.chronicConditions,
                bpReadings = bpReadings
            )

            binding.pbInsight.visibility = View.GONE
            binding.tvHealthInsight.visibility = View.VISIBLE
            binding.tvHealthInsight.text = insight
            binding.tvHealthInsight.setTextColor(Color.BLACK)
        }
    }

    private fun setupChart() {
        binding.vitalChart.apply {
            description.isEnabled = false
            setTouchEnabled(true)
            isDragEnabled = true
            setScaleEnabled(true)
            setPinchZoom(true)
            
            xAxis.position = XAxis.XAxisPosition.BOTTOM
            xAxis.setDrawGridLines(false)
            xAxis.granularity = 1f
            
            axisLeft.axisMinimum = 40f
            axisLeft.axisMaximum = 200f
            axisRight.isEnabled = false
            
            legend.isEnabled = true
            legend.textSize = 12f
        }
    }

    private fun updateChart(logs: List<VitalLogEntity>) {
        if (logs.isEmpty()) return

        // Take last 7 logs and sort chronologically
        val displayLogs = logs.take(7).sortedBy { it.recordedAt }

        val sysEntries = mutableListOf<Entry>()
        val diaEntries = mutableListOf<Entry>()
        val hrEntries = mutableListOf<Entry>()
        val dates = mutableListOf<String>()

        val sdf = SimpleDateFormat("EEE", Locale.getDefault())

        displayLogs.forEachIndexed { index, log ->
            sysEntries.add(Entry(index.toFloat(), log.systolic.toFloat()))
            diaEntries.add(Entry(index.toFloat(), log.diastolic.toFloat()))
            hrEntries.add(Entry(index.toFloat(), log.heartRate.toFloat()))
            dates.add(sdf.format(Date(log.recordedAt)))
        }

        val sysDataSet = LineDataSet(sysEntries, "Systolic").apply {
            color = Color.RED
            setCircleColor(Color.RED)
            lineWidth = 3f
            valueTextSize = 10f
        }

        val diaDataSet = LineDataSet(diaEntries, "Diastolic").apply {
            color = Color.BLUE
            setCircleColor(Color.BLUE)
            lineWidth = 3f
            valueTextSize = 10f
        }

        val hrDataSet = LineDataSet(hrEntries, "Heart Rate").apply {
            color = Color.parseColor("#1B5E20") // Deep Green
            setCircleColor(Color.parseColor("#1B5E20"))
            lineWidth = 3f
            valueTextSize = 10f
        }

        binding.vitalChart.xAxis.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                return if (value.toInt() in dates.indices) dates[value.toInt()] else ""
            }
        }

        binding.vitalChart.data = LineData(sysDataSet, diaDataSet, hrDataSet)
        binding.vitalChart.invalidate()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
