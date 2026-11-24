package com.example.focusflow.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.focusflow.R

object NotificationHelper {

    // Channel identifier
    const val CHANNEL_ID = "focusflow_notifications"

    // Creates notification channel
    fun createNotificationChannel(context: Context) {

        // Check Android version
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                CHANNEL_ID,
                "FocusFlow Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {

                // Channel description
                description =
                    "Focus session and assignment reminders"

                // Enable vibration
                enableVibration(true)

                // Vibration pattern
                vibrationPattern = longArrayOf(
                    0,
                    500,
                    250,
                    500
                )
            }

            // Get notification manager
            val manager = context.getSystemService(
                NotificationManager::class.java
            )

            // Register channel
            manager.createNotificationChannel(channel)
        }
    }

    // Displays notification safely
    fun showNotification(
        context: Context,
        notificationId: Int,
        title: String,
        message: String
    ) {

        // Check notification permission
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        // Ensure channel exists
        createNotificationChannel(context)

        // Build notification
        val notification = NotificationCompat.Builder(
            context,
            CHANNEL_ID
        )
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(message)
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setVibrate(
                longArrayOf(
                    0,
                    500,
                    250,
                    500
                )
            )
            .build()

        // Display notification
        NotificationManagerCompat.from(context).notify(
            notificationId,
            notification
        )
    }
}