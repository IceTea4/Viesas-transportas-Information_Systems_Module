package org.group1.transport.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * BroadcastReceiver that handles route reminder notifications.
 * Triggered by AlarmManager when it's time to show a route reminder.
 */
class RouteReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val notificationId = intent.getIntExtra("notification_id", 0)
        val title = intent.getStringExtra("title") ?: "Route Reminder"
        val content = intent.getStringExtra("content") ?: "Check your recent route search"

        // Create notification channel if not already created
        NotificationHelper.createNotificationChannel(context)

        // Send the notification
        NotificationHelper.sendTripNotification(
            context = context,
            notificationId = notificationId,
            title = title,
            content = content
        )
    }
}

