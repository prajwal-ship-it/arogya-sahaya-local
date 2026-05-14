package com.arogyasahaya.local.worker

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.arogyasahaya.local.R

class ReminderWorker(val context: Context, workerParams: WorkerParameters) :
    CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val medicineId = inputData.getInt("MEDICINE_ID", -1)
        val medicineName = inputData.getString("MEDICINE_NAME") ?: "Medicine"
        val dosage = inputData.getString("DOSAGE") ?: ""

        showNotification(medicineId, medicineName, dosage)
        return Result.success()
    }

    private fun showNotification(id: Int, name: String, dosage: String) {
        val channelId = "medicine_reminders"
        
        val takenIntent = Intent(context, ReminderActionReceiver::class.java).apply {
            action = "ACTION_TAKEN"
            putExtra("MEDICINE_ID", id)
            putExtra("MEDICINE_NAME", name)
        }
        val takenPendingIntent = PendingIntent.getBroadcast(
            context, id * 10 + 1, takenIntent, PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(context, ReminderActionReceiver::class.java).apply {
            action = "ACTION_SNOOZE"
            putExtra("MEDICINE_ID", id)
            putExtra("MEDICINE_NAME", name)
            putExtra("DOSAGE", dosage)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context, id * 10 + 2, snoozeIntent, PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_medicine) // Assume this exists
            .setContentTitle("Time for your medicine!")
            .setContentText("$name - $dosage")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .addAction(0, "Taken", takenPendingIntent)
            .addAction(0, "Snooze 30 min", snoozePendingIntent)
            .setAutoCancel(true)
            .build()

        val notificationManager = 
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(id, notification)
    }
}
