package org.group1.transport.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import org.group1.transport.db.AppDatabase
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class BootReceiver : BroadcastReceiver(), KoinComponent {

    private val database: AppDatabase by inject()

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            // Restart the notification scheduler after boot
            val scheduler = TripNotificationScheduler(
                context = context,
                tripDao = database.trips(),
                userDao = database.users(),
                messageDao = database.messages(),
                userMessageDao = database.userMessages()
            )
            scheduler.schedulePeriodicCheck()
        }
    }
}

