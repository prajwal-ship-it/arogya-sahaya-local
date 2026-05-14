package com.arogyasahaya.local.ui

import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.arogyasahaya.local.R
import com.arogyasahaya.local.util.SessionManager

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        createNotificationChannel()

        val sessionManager = SessionManager(this)
        val role = sessionManager.getUserRole()

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, com.arogyasahaya.local.ui.fragments.DashboardFragment())
                .commit()
        }

        val bottomNav = findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottom_nav)
        
        // Only show Admin tab for Admin role
        bottomNav.menu.findItem(R.id.navigation_admin).isVisible = (role == "admin")

        bottomNav.setOnItemSelectedListener { item ->
                val fragment = when (item.itemId) {
                    R.id.navigation_home -> com.arogyasahaya.local.ui.fragments.DashboardFragment()
                    R.id.navigation_medicines -> com.arogyasahaya.local.ui.fragments.PillReminderFragment()
                    R.id.navigation_vitals -> com.arogyasahaya.local.ui.fragments.VitalLogFragment()
                    R.id.navigation_profile -> com.arogyasahaya.local.ui.fragments.ProfileFragment()
                    R.id.navigation_admin -> com.arogyasahaya.local.ui.fragments.AdminFragment()
                    else -> com.arogyasahaya.local.ui.fragments.DashboardFragment()
                }
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .commit()
                true
            }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Medicine Reminders"
            val descriptionText = "Notifications for medication schedule"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel("medicine_reminders", name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }
}
