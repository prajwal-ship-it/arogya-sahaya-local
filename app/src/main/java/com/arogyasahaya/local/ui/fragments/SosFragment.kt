package com.arogyasahaya.local.ui.fragments

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.arogyasahaya.local.R
import com.arogyasahaya.local.database.AppDatabase
import com.arogyasahaya.local.databinding.FragmentSosBinding
import com.arogyasahaya.local.repository.ProfileRepository
import com.arogyasahaya.local.repository.VitalRepository
import com.arogyasahaya.local.viewmodel.ProfileViewModel
import com.arogyasahaya.local.viewmodel.ProfileViewModelFactory
import com.arogyasahaya.local.viewmodel.VitalViewModel
import com.arogyasahaya.local.viewmodel.VitalViewModelFactory

class SosFragment : Fragment() {

    private var _binding: FragmentSosBinding? = null
    private val binding get() = _binding!!

    private val profileViewModel: ProfileViewModel by viewModels {
        val db = AppDatabase.getDatabase(requireContext())
        ProfileViewModelFactory(ProfileRepository(db.userDao()))
    }

    private val vitalViewModel: VitalViewModel by viewModels {
        val db = AppDatabase.getDatabase(requireContext())
        VitalViewModelFactory(VitalRepository(db.vitalDao()))
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sessionManager = com.arogyasahaya.local.util.SessionManager(requireContext())
        sessionManager.getUserEmail()?.let { profileViewModel.loadProfile(it) }

        startPulseAnimation()

        binding.btnSos.setOnClickListener {
            showSosConfirmationDialog()
        }

        binding.btnSendLocation.setOnClickListener {
            val gmmIntentUri = Uri.parse("geo:0,0?q=hospital")
            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
            mapIntent.setPackage("com.google.android.apps.maps")
            startActivity(mapIntent)
        }
    }

    private fun startPulseAnimation() {
        val scaleX = PropertyValuesHolder.ofFloat(View.SCALE_X, 1.0f, 1.4f)
        val scaleY = PropertyValuesHolder.ofFloat(View.SCALE_Y, 1.0f, 1.4f)
        val alpha = PropertyValuesHolder.ofFloat(View.ALPHA, 1.0f, 0.0f)

        ObjectAnimator.ofPropertyValuesHolder(binding.pulseRing, scaleX, scaleY, alpha).apply {
            duration = 1500
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.RESTART
            start()
        }
    }

    private fun showSosConfirmationDialog() {
        val builder = AlertDialog.Builder(requireContext())
        
        // Custom UI for elderly-friendly buttons
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }

        val title = TextView(context).apply {
            text = getString(R.string.call_emergency_confirm)
            textSize = 24f
            gravity = android.view.Gravity.CENTER
            setTextColor(resources.getColor(R.color.black))
        }

        val countdownText = TextView(context).apply {
            text = "Starting in 5s..." // Keeping simple for now or adding more strings if needed
            textSize = 22f
            gravity = android.view.Gravity.CENTER
            setTextColor(resources.getColor(R.color.deep_green))
            setPadding(0, 16, 0, 0)
        }

        val btnYes = Button(context).apply {
            text = getString(R.string.yes_call)
            textSize = 20f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 160 // Approx 64dp
            ).apply { setMargins(0, 48, 0, 24) }
            setBackgroundColor(resources.getColor(R.color.deep_green))
            setTextColor(resources.getColor(R.color.white))
            contentDescription = getString(R.string.yes_call)
        }

        val btnNo = Button(context).apply {
            text = getString(R.string.cancel)
            textSize = 20f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 160
            )
            setBackgroundColor(resources.getColor(android.R.color.darker_gray))
            setTextColor(resources.getColor(R.color.white))
            contentDescription = getString(R.string.cancel)
        }

        layout.addView(title)
        layout.addView(countdownText)
        layout.addView(btnYes)
        layout.addView(btnNo)

        val dialog = builder.setView(layout).setCancelable(false).create()

        val timer = object : android.os.CountDownTimer(5000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                countdownText.text = "Starting in ${millisUntilFinished / 1000 + 1}s..."
            }

            override fun onFinish() {
                if (dialog.isShowing) {
                    triggerSos()
                    dialog.dismiss()
                }
            }
        }.start()

        btnYes.setOnClickListener {
            timer.cancel()
            triggerSos()
            dialog.dismiss()
        }

        btnNo.setOnClickListener {
            timer.cancel()
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun triggerSos() {
        val profile = profileViewModel.userProfile.value
        val vitals = vitalViewModel.allVitalLogs.value?.firstOrNull()
        
        val contact = profile?.emergencyContact ?: ""
        val name = profile?.name ?: "User"
        val bp = if (vitals != null) "${vitals.systolic}/${vitals.diastolic} mmHg" else "Not logged"

        // 1. Dial Emergency Contact
        if (contact.isNotBlank()) {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$contact"))
            startActivity(intent)
        }

        // 2. WhatsApp Message
        val message = "EMERGENCY! House of $name has an emergency. Latest BP: $bp. Please check immediately."
        val waIntent = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse("https://wa.me/$contact?text=${Uri.encode(message)}")
        }
        try {
            startActivity(waIntent)
        } catch (e: Exception) {
            // Handle scenario where WhatsApp is not installed
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
