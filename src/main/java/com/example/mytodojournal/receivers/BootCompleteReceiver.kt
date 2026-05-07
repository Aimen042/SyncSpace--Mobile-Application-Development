package com.example.mytodojournal.receivers
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.mytodojournal.services.DailyMotivationWorker
import java.util.concurrent.TimeUnit
class BootCompleteReceiver : BroadcastReceiver() {
    companion object {
        private const val TAG = "BootCompleteReceiver"
    }
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.d(TAG, "Device booted - rescheduling tasks")
            context?.let { scheduleDailyMotivation(it) }
        }
    }
    private fun scheduleDailyMotivation(context: Context) {
        val dailyWorkRequest = PeriodicWorkRequestBuilder<DailyMotivationWorker>(
            24, TimeUnit.HOURS
        ).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "DailyMotivation",
            ExistingPeriodicWorkPolicy.REPLACE,
            dailyWorkRequest
        )
    }
}