package org.group1.transport.ui.screen.analytics.functions

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import org.group1.transport.db.*
import java.util.Calendar
import java.util.Date

class AnalyticsService(
    private val ticketDao: TicketDao,
    private val busStopDao: BusStopDao,
    private val tripDao: TripDao,
    private val vehicleDao: VehicleDao,
    private val routeDao: RouteDao
) {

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

    suspend fun getUserTrips(userId: Int): List<TripEntity> {
        // 1. Get all tickets for the specified user from the database.
        val userTickets = ticketDao.getTicketsForUser(userId).first()

        // 2. If the user has no tickets, return an empty list immediately.
        if (userTickets.isEmpty()) {
            return emptyList()
        }

        // 3. Get the unique trip IDs from the tickets to avoid fetching duplicate trips.
        val tripIds = userTickets.map { it.tripId }.distinct()

        // 4. Fetch the corresponding trip details for each unique trip ID.
        val trips = mutableListOf<TripEntity>()
        for (tripId in tripIds) {
            tripDao.select(tripId).firstOrNull()?.let { trips.add(it) }
        }

        // 5. Return the trips, sorted by the most recent creation date.
        return trips.sortedByDescending { it.creationDate }
    }

    suspend fun getVehicleTypePopularity(): List<VehicleTypeAnalyticsData> {
        // 1. Get all tickets from the last 30 days
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -30)
        val thirtyDaysAgo = calendar.time
        val recentTickets = ticketDao.selectAll().first().filter { it.activationDate.after(thirtyDaysAgo) }

        // 2. Get all vehicles and create a lookup map from tripId to VehicleType
        val tripIdToVehicleType = vehicleDao.selectAll().first().associate { it.tripId to it.type }

        // 3. Initialize counts for all vehicle types to ensure all are present in the result
        val ticketCounts = VehicleType.entries.associateWith { 0 }.toMutableMap()

        // 4. Count tickets for each vehicle type
        for (ticket in recentTickets) {
            val vehicleType = tripIdToVehicleType[ticket.tripId]
            if (vehicleType != null) {
                ticketCounts[vehicleType] = ticketCounts.getValue(vehicleType) + 1
            }
        }

        // 5. Map to data class and sort
        return ticketCounts.map {
            VehicleTypeAnalyticsData(vehicleType = it.key, ticketCount = it.value)
        }.sortedByDescending { it.ticketCount }
    }
    
    suspend fun calculateRouteEffectiveness(startDate: Date, endDate: Date): List<RouteEffectivenessData> {
        // 1. Get all necessary data from the database
        val allTrips = tripDao.selectAll().first()
        val allVehicles = vehicleDao.selectAll().first()
        val allTickets = ticketDao.selectAll().first()
        val allRoutes = routeDao.selectAll().first()

        // Create a lookup map for vehicles by tripId
        val vehicleMap = allVehicles.associateBy { it.tripId }

        // 2. Filter trips and tickets by the selected date range
        val filteredTrips = allTrips.filter { it.creationDate in startDate..endDate }
        val filteredTickets = allTickets.filter { it.activationDate in startDate..endDate }

        // 3. De-duplicate trips and calculate total capacity per route
        val uniqueTrips = filteredTrips.distinctBy { Triple(vehicleMap[it.id]?.routeId, it.creationDate, it.departureTime) }
        val capacityPerRoute = allRoutes.associate { route ->
            route.id to uniqueTrips
                .mapNotNull { vehicleMap[it.id] }
                .filter { it.routeId == route.id }
                .sumOf { it.seats + it.standingSpots }
        }.toMutableMap()

        // 4. Count activated tickets per route
        val ticketsPerRoute = allRoutes.associate { route ->
            route.id to filteredTickets.count { ticket ->
                val routeIdForTicket = vehicleMap[ticket.tripId]?.routeId
                routeIdForTicket == route.id
            }
        }.toMutableMap()

        // 5. Calculate effectiveness and create final data structure
        return allRoutes.map {
            val totalCapacity = capacityPerRoute.getOrDefault(it.id, 0)
            val ticketCount = ticketsPerRoute.getOrDefault(it.id, 0)
            val balance = if (totalCapacity > 0) (ticketCount.toDouble() / totalCapacity) * 100 else 0.0

            RouteEffectivenessData(
                routeName = it.start + " - " + it.end,
                balanceIndicator = balance,
                isOverloaded = balance > 90.0,
                ticketCount = ticketCount,
                totalCapacity = totalCapacity
            )
        }.sortedByDescending { it.balanceIndicator }
    }
}
