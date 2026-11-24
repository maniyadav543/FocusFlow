package com.example.focusflow.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

// Handles scheduled reminders.
class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            // Get reminder details
            val title = inputData.getString("title")
                ?: "FocusFlow Reminder"

            val message = inputData.getString("message")
                ?: "You have a scheduled reminder."

            // Create notification channel
            NotificationHelper.createNotificationChannel(
                applicationContext
            )

            // Show reminder notification
            NotificationHelper.showNotification(
                context = applicationContext,
                notificationId = id.hashCode() and Int.MAX_VALUE,
                title = title,
                message = message
            )

            Result.success()

        } catch (exception: Exception) {
            Result.failure()
        }
    }
}

// Handles focus completion alerts
class FocusSessionWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            // Create notification channel
            NotificationHelper.createNotificationChannel(
                applicationContext
            )

            // Show completion notification
            NotificationHelper.showNotification(
                context = applicationContext,
                notificationId = 1001,
                title = "Focus Session Completed",
                message = "Your study session has finished. Take a short break!"
            )

            Result.success()

        } catch (exception: Exception) {
            Result.failure()
        }
    }
}

// Manages scheduled notifications
object ReminderScheduler {

    // Unique work name
    private const val FOCUS_COMPLETION_WORK =
        "focus_session_completion"

    // Schedules focus completion alert
    fun scheduleFocusCompletion(
        context: Context,
        durationMillis: Long
    ) {
        // Validate session duration
        if (durationMillis <= 0L) {
            cancelFocusCompletion(context)
            return
        }

        // Create work request
        val request =
            OneTimeWorkRequestBuilder<FocusSessionWorker>()
                .setInitialDelay(
                    durationMillis,
                    TimeUnit.MILLISECONDS
                )
                .build()

        // Schedule unique work
        WorkManager.getInstance(context.applicationContext)
            .enqueueUniqueWork(
                FOCUS_COMPLETION_WORK,
                ExistingWorkPolicy.REPLACE,
                request
            )
    }

    // Cancels focus completion alert
    fun cancelFocusCompletion(context: Context) {
        // Cancel scheduled work
        WorkManager.getInstance(context.applicationContext)
            .cancelUniqueWork(FOCUS_COMPLETION_WORK)
    }

    // Schedules a general reminder
    fun scheduleReminder(
        context: Context,
        uniqueName: String,
        title: String,
        message: String,
        delayMillis: Long
    ) {
        // Validate reminder delay
        if (delayMillis <= 0L) {
            cancelReminder(context, uniqueName)
            return
        }

        // Prepare reminder data
        val data = Data.Builder()
            .putString("title", title)
            .putString("message", message)
            .build()

        // Create work request
        val request =
            OneTimeWorkRequestBuilder<ReminderWorker>()
                .setInputData(data)
                .setInitialDelay(
                    delayMillis,
                    TimeUnit.MILLISECONDS
                )
                .build()

        // Schedule unique work
        WorkManager.getInstance(context.applicationContext)
            .enqueueUniqueWork(
                uniqueName,
                ExistingWorkPolicy.REPLACE,
                request
            )
    }


    // Cancels a scheduled reminder
    fun cancelReminder(
        context: Context,
        uniqueName: String
    ) {
        // Cancel scheduled work
        WorkManager.getInstance(context.applicationContext)
            .cancelUniqueWork(uniqueName)
    }
}