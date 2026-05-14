package com.arogyasahaya.local.worker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.arogyasahaya.local.database.AdherenceLogEntity
import com.arogyasahaya.local.database.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class ReminderActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val medicineId = intent.getIntExtra("MEDICINE_ID", -1)
        val medicineName = intent.getStringExtra("MEDICINE_NAME") ?: "Medicine"
        val dosage = intent.getStringExtra("DOSAGE") ?: ""

        // Dismiss notification
        NotificationManagerCompat.from(context).cancel(medicineId)

        when (intent.action) {
            "ACTION_TAKEN" -> {
                logAdherence(context, medicineId, medicineName)
            }
            "ACTION_SNOOZE" -> {
                snoozeReminder(context, medicineId, medicineName, dosage)
            }
        }
    }

    private fun logAdherence(context: Context, id: Int, name: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getDatabase(context)
            db.adherenceDao().insertLog(AdherenceLogEntity(medicineId = id, medicineName = name))
        }
    }

    private fun snoozeReminder(context: Context, id: Int, name: String, dosage: String) {
        val data = Data.Builder()
            .putInt("MEDICINE_ID", id)
            .putString("MEDICINE_NAME", name)
            .putString("DOSAGE", dosage)
            .build()

        val snoozeRequest = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(30, TimeUnit.MINUTES)
            .setInputData(data)
            .addTag("REMINDER_$id")
            .build()

        WorkManager.getInstance(context).enqueue(snoozeRequest)
    }
}
