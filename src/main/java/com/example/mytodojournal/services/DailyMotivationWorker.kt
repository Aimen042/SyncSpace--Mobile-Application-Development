package com.example.mytodojournal.services
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.mytodojournal.DashboardActivity
import com.example.mytodojournal.R
import kotlin.random.Random
class DailyMotivationWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {
    companion object {
        private const val CHANNEL_ID = "daily_motivation_channel"
        private const val NOTIFICATION_ID = 200
        private val MOTIVATIONAL_QUOTES = arrayOf(
            "Today is a new opportunity to accomplish your goals!",
            "Believe in yourself and all that you are!",
            "Small progress is still progress!",
            "You've got this! Start your day strong!",
            "Every accomplishment starts with the decision to try!",
            "Your only limit is you!",
            "Make today amazing!",
            "Success is the sum of small efforts repeated daily!"
        )
    }
    override fun doWork(): Result {
        // Select random motivational quote
        val quote = MOTIVATIONAL_QUOTES[Random.nextInt(MOTIVATIONAL_QUOTES.size)]

        // Show notification
        showMotivationalNotification(quote)

        return Result.success()
    }
    private fun showMotivationalNotification(message: String) {
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE)
                as NotificationManager

        // Create notification channel for Android O and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Daily Motivation",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily motivational quotes"
            }
            notificationManager.createNotificationChannel(channel)
        }
        // Intent to open app
        val intent = Intent(applicationContext, DashboardActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            applicationContext, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        // Build notification
        val builder = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Good Morning! ☀️")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
        notificationManager.notify(NOTIFICATION_ID, builder.build())
    }
}