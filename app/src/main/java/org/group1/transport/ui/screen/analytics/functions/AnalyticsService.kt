package org.group1.transport.ui.screen.analytics.functions

import kotlinx.coroutines.flow.first
import org.group1.transport.db.BusStopDao
import org.group1.transport.db.TicketDao
import java.util.Calendar

class AnalyticsService(private val ticketDao: TicketDao, private val busStopDao: BusStopDao) {

    suspend fun getPeakHours(): List<PeakHoursData> {
        // 1. Get all tickets from the database
        val allTickets = ticketDao.selectAll().first()

        // 2. Filter tickets from the last 30 days
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -30)
        val thirtyDaysAgo = calendar.time

        val recentTickets = allTickets.filter { it.activationDate.after(thirtyDaysAgo) }

        // 3. Cluster tickets into 30-minute intervals and count them
        val intervalCounts = recentTickets.groupBy {
            val ticketTime = it.activationTime
            val hour = ticketTime.hour
            val minute = if (ticketTime.minute < 30) 0 else 30
            val endHour = if (minute == 0) hour else (hour + 1) % 24
            val endMinute = if (minute == 0) 30 else 0
            String.format("%02d:%02d - %02d:%02d", hour, minute, endHour, endMinute)
        }.mapValues { it.value.size }

        // 4. Sort by descending ticket count and take the top 10
        val sortedIntervals = intervalCounts.entries
            .sortedByDescending { it.value }
            .take(10)

        // 5. Map to PeakHoursData
        return sortedIntervals.map {
            PeakHoursData(timeInterval = it.key, tickets = it.value)
        }
    }

    suspend fun getBusStopAnalytics(): List<BusStopAnalyticsData> {
        // 1. Get all recent tickets and all bus stops
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -30)
        val thirtyDaysAgo = calendar.time

        val recentTickets = ticketDao.selectAll().first().filter { it.activationDate.after(thirtyDaysAgo) }
        val allBusStops = busStopDao.selectAll().first()

        // 2. Group tickets by bus stop and count them
        val ticketCounts = recentTickets.groupingBy { it.busStopId }.eachCount()

        // 3. Join ticket counts with bus stop names
        val analyticsData = allBusStops.map {
            BusStopAnalyticsData(
                busStopName = it.name,
                ticketCount = ticketCounts[it.id] ?: 0
            )
        }

        // 4. Sort by descending ticket count
        return analyticsData.sortedByDescending { it.ticketCount }
    }
}
