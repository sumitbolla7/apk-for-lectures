package com.paramediplus.app.workers

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.*
import androidx.work.ListenableWorker.Result
import com.paramediplus.app.R
import java.util.concurrent.TimeUnit

class SubscriptionExpiryWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val expiryDate = inputData.getLong("expiry_date", 0L)
        if (expiryDate == 0L) return Result.failure()

        val now = System.currentTimeMillis()
        val diffDays = (expiryDate - now) / (1000 * 60 * 60 * 24)

        if (diffDays in 0..7) {
            sendNotification(
                "Subscription Expiring",
                if (diffDays <= 1) "Your subscription expires tomorrow! Renew now." 
                else "Your subscription expires in $diffDays days."
            )
        }

        return Result.success()
    }

    private fun sendNotification(title: String, body: String) {
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "subscription_alerts"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Subscription Alerts", NotificationManager.IMPORTANCE_DEFAULT)
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(1001, notification)
    }

    companion object {
        fun schedule(context: Context, expiryDate: Long) {
            val workManager = WorkManager.getInstance(context)
            
            val data = workDataOf("expiry_date" to expiryDate)
            
            // Schedule 7 days before
            val delay7 = (expiryDate - System.currentTimeMillis() - TimeUnit.DAYS.toMillis(7)).coerceAtLeast(0)
            val work7 = OneTimeWorkRequestBuilder<SubscriptionExpiryWorker>()
                .setInitialDelay(delay7, TimeUnit.MILLISECONDS)
                .setInputData(data)
                .build()

            // Schedule 1 day before
            val delay1 = (expiryDate - System.currentTimeMillis() - TimeUnit.DAYS.toMillis(1)).coerceAtLeast(0)
            val work1 = OneTimeWorkRequestBuilder<SubscriptionExpiryWorker>()
                .setInitialDelay(delay1, TimeUnit.MILLISECONDS)
                .setInputData(data)
                .build()

            workManager.enqueue(work7)
            workManager.enqueue(work1)
        }
    }
}
