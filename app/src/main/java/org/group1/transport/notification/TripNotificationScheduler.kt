package org.group1.transport.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.group1.transport.db.MessageDao
import org.group1.transport.db.MessageEntity
import org.group1.transport.db.MessageType
import org.group1.transport.db.SessionManager
import org.group1.transport.db.TripDao
import org.group1.transport.db.UserDao
import org.group1.transport.db.UserMessageDao
import org.group1.transport.db.UserMessageEntity
import java.time.LocalTime
import java.util.Date

class TripNotificationScheduler(
    private val context: Context,
    private val tripDao: TripDao,
    private val userDao: UserDao,
    private val messageDao: MessageDao,
    private val userMessageDao: UserMessageDao
) {

    companion object {
        const val NOTIFICATION_LEAD_TIME_MINUTES = 1
    }

    /**
     * Checks for upcoming trips and schedules notifications for trips that are 5 minutes away.
     * Only sends notifications if:
     * 1. User is logged in
     * 2. User has notifications enabled in their profile
     */
    fun checkAndScheduleNotifications() {
        CoroutineScope(Dispatchers.IO).launch {
            // TODO: Uncomment after login feature is implemented by teammate
            // val userId = SessionManager.loggedInUserId.first() ?: return@launch
            // // Get the user and check if notifications are enabled
            // val user = userDao.select(userId).first()
            // if (!user.notifications) return@launch
            // // Get all trips for this user
            // val trips = tripDao.getTripsForUser(userId).first()

            // Temporary: Get all trips without login check
            val trips = tripDao.selectAll().first()

            val now = LocalTime.now()
            val fiveMinutesFromNow = now.plusMinutes(NOTIFICATION_LEAD_TIME_MINUTES.toLong())

            for (trip in trips) {
                val departureTime = trip.departureTime

                // Check if departure time is within the next 5 minutes
                if (departureTime.isAfter(now) && 
                    (departureTime.isBefore(fiveMinutesFromNow) || departureTime == fiveMinutesFromNow)) {
                    
                    // TODO: Uncomment after login feature is implemented by teammate
                    // // Create and send notification
                    // sendTripNotification(userId, trip.id, trip.startAddress, trip.endAddress, departureTime)

                    // Temporary: Send notification without user link
                    sendTripNotificationWithoutUser(trip.id, trip.startAddress, trip.endAddress, departureTime)
                }
            }
        }
    }

    // Temporary method without user link - remove after login is implemented
    private suspend fun sendTripNotificationWithoutUser(
        tripId: Int,
        startAddress: String,
        endAddress: String,
        departureTime: LocalTime
    ) {
        val title = "Upcoming Trip in 5 minutes!"
        val content = "Your bus from $startAddress to $endAddress departs at ${departureTime.hour}:${String.format("%02d", departureTime.minute)}"

        // Save the notification to the database
        messageDao.insert(
            MessageEntity(
                title = title,
                content = content,
                dateUntilEvent = Date(),
                eventTime = departureTime,
                messageType = MessageType.OPERATOR_MESSAGE,
                fkTrip = tripId,
                fkRoute = null
            )
        )

        // Send the actual notification
        NotificationHelper.sendTripNotification(
            context = context,
            notificationId = tripId,
            title = title,
            content = content
        )
    }

    private suspend fun sendTripNotification(
        userId: Int,
        tripId: Int,
        startAddress: String,
        endAddress: String,
        departureTime: LocalTime
    ) {
        val title = "Upcoming Trip in 5 minutes!"
        val content = "Your bus from $startAddress to $endAddress departs at ${departureTime.hour}:${String.format("%02d", departureTime.minute)}"

        // Save the notification to the database
        val messageId = messageDao.insert(
            MessageEntity(
                title = title,
                content = content,
                dateUntilEvent = Date(),
                eventTime = departureTime,
                messageType = MessageType.OPERATOR_MESSAGE,
                fkTrip = tripId,
                fkRoute = null
            )
        )

        // Link the message to the user
        userMessageDao.insert(
            UserMessageEntity(
                status = "UNREAD",
                priority = true,
                fkUser = userId,
                fkMessage = messageId.toInt()
            )
        )

        // Send the actual notification
        NotificationHelper.sendTripNotification(
            context = context,
            notificationId = tripId,
            title = title,
            content = content
        )
    }

    /**
     * Schedule periodic checking for upcoming trips.
     * This uses AlarmManager to periodically check for trips.
     */
    fun schedulePeriodicCheck() {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        
        val intent = Intent(context, TripNotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Check every minute for upcoming trips
        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            System.currentTimeMillis(),
            60 * 1000, // Every 1 minute
            pendingIntent
        )
    }

    fun cancelPeriodicCheck() {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        
        val intent = Intent(context, TripNotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)
    }
}

