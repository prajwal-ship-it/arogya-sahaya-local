package com.arogyasahaya.local.worker

import android.content.Context
import androidx.work.*
import com.arogyasahaya.local.database.MedicineEntity
import java.util.*
import java.util.concurrent.TimeUnit

class ReminderScheduler(private val context: Context) {
    private val workManager = WorkManager.getInstance(context)

    fun scheduleDailyReminder(medicine: MedicineEntity, timingType: String, hour: Int, minute: Int) {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            if (before(Calendar.getInstance())) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val delay = calendar.timeInMillis - System.currentTimeMillis()

        val data = Data.Builder()
            .putInt("MEDICINE_ID", medicine.id)
            .putString("MEDICINE_NAME", medicine.name)
            .putString("DOSAGE", medicine.dosage)
            .putString("TIMING_TYPE", timingType)
            .build()

        val reminderRequest = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .addTag("REMINDER_${medicine.id}")
            .build()

        workManager.enqueueUniquePeriodicWork(
            "MEDICINE_REMINDER_${medicine.id}_$timingType",
            ExistingPeriodicWorkPolicy.UPDATE,
            reminderRequest
        )
    }

    fun cancelReminder(medicineId: Int) {
        workManager.cancelUniqueWork("MEDICINE_REMINDER_$medicineId")
        workManager.cancelAllWorkByTag("REMINDER_$medicineId")
    }
}
