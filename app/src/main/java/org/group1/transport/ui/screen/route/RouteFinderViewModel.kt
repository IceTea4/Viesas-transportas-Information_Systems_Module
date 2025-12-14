package org.group1.transport.ui.screen.route

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.group1.transport.db.*
import org.group1.transport.notification.RouteReminderReceiver
import java.time.LocalTime
import java.util.Date
import java.util.PriorityQueue

data class RouteLeg(
    val vehicle: VehicleEntity,
    val startStop: BusStopEntity,
    val endStop: BusStopEntity,
    val travelTime: Long,
    val travelDistance: Double
)

data class Journey(
    val legs: List<RouteLeg>,
    val totalTime: Long,
    val totalDistance: Double,
    val routeId: Int? = null // Store route ID for message linking
)

sealed class RouteSearchResult {
    data class Found(val journey: Journey) : RouteSearchResult()
    data class FoundList(val journeys: List<Journey>) : RouteSearchResult()
    object NotFound : RouteSearchResult()
}

class RouteFinderViewModel(
    private val context: Context,
    private val busStopDao: BusStopDao,
    private val routeDao: RouteDao,
    private val routeBusStopDao: RouteBusStopDao,
    private val vehicleDao: VehicleDao,
    private val userDao: UserDao,
    private val messageDao: MessageDao,
    private val userMessageDao: UserMessageDao
) : ViewModel() {

    private val _busStops = MutableStateFlow<List<BusStopEntity>>(emptyList())
    val busStops = _busStops.asStateFlow()

    private val _routeResult = MutableStateFlow<RouteSearchResult?>(null)
    val routeResult = _routeResult.asStateFlow()

    private val _alternativeRoutes = MutableStateFlow<RouteSearchResult?>(null)
    val alternativeRoutes = _alternativeRoutes.asStateFlow()

    init {
        busStopDao.selectAll().onEach {
            _busStops.value = it
        }.launchIn(viewModelScope)
    }

    fun findAlternativeRoutes(startStop: BusStopEntity, endStop: BusStopEntity) {
        viewModelScope.launch {
            _alternativeRoutes.value = null

            val fastestJourney =
                (routeResult.value as? RouteSearchResult.Found)?.journey

            val fastestRouteId = fastestJourney?.routeId

            val alternativeJourneys =
                findJourneysWithDifferentCriteria(startStop, endStop)
                    .filterNot { journey ->
                        fastestRouteId != null && journey.routeId == fastestRouteId
                    }
                    .sortedBy { it.totalTime }
                    .take(20)

            _alternativeRoutes.value =
                if (alternativeJourneys.isEmpty()) {
                    RouteSearchResult.NotFound
                } else {
                    RouteSearchResult.FoundList(alternativeJourneys)
                }
        }
    }

    private suspend fun findJourneysWithDifferentCriteria(
        startStop: BusStopEntity,
        endStop: BusStopEntity
    ): List<Journey> {
        val allVehicles = vehicleDao.selectAll().first()
        val allRouteStops = routeBusStopDao.getAllBusStops().first()
        val allBusStopsMap = _busStops.value.associateBy { it.id }
        val stopsByRouteId = allRouteStops.groupBy { it.routeId }

        val nearbyStartStops = (findNearbyStops(startStop) + startStop).distinctBy { it.id }
        val nearbyEndStops = (findNearbyStops(endStop) + endStop).distinctBy { it.id }

        val alternativeJourneys = mutableListOf<Journey>()

        // Iterate through all combinations of nearby start and end stops
        for (start in nearbyStartStops) {
            for (end in nearbyEndStops) {
                for ((routeId, stopsOnThisRoute) in stopsByRouteId) {
                    val startIndex = stopsOnThisRoute.indexOfFirst { it.busStopId == start.id }
                    val endIndex = stopsOnThisRoute.indexOfLast { it.busStopId == end.id }

                    if (startIndex != -1 && endIndex != -1 && startIndex < endIndex) {
                        val legSegment = stopsOnThisRoute.subList(startIndex, endIndex + 1)
                        val legTime = legSegment.sumOf { it.timeToNext }
                        val legDistance = legSegment.sumOf { it.distanceToNext }

                        val vehicle = allVehicles.find { it.routeId == routeId } ?: continue
                        val startOfLegEntity = allBusStopsMap[start.id] ?: continue
                        val endOfLegEntity = allBusStopsMap[end.id] ?: continue

                        val leg = RouteLeg(vehicle, startOfLegEntity, endOfLegEntity, legTime, legDistance)
                        val journey = Journey(
                            legs = listOf(leg),
                            totalTime = legTime,
                            totalDistance = legDistance,
                            routeId = routeId
                        )

                        alternativeJourneys.add(journey)
                    }
                }
            }
        }

        return alternativeJourneys
    }

    private suspend fun findNearbyStops(
        stop: BusStopEntity
    ): List<BusStopEntity> {
        return busStopDao.getNearbyStops(stop.id)
    }

    fun findFastestRoute(startStop: BusStopEntity, endStop: BusStopEntity) {
        viewModelScope.launch {
            _routeResult.value = null // Reset

            // 1. Pre-fetch all data
            val allVehicles = vehicleDao.selectAll().first()
            val allRouteStops = routeBusStopDao.getAllBusStops().first()
            val allBusStopsMap = _busStops.value.associateBy { it.id }
            val stopsByRouteId = allRouteStops.groupBy { it.routeId }

            // 2. Initialize Dijkstra's data structures
            val minTime = mutableMapOf<Pair<Int, Int>, Long>().withDefault { Long.MAX_VALUE } // (stopId, numLegs) -> time
            val bestJourneyTo = mutableMapOf<Pair<Int, Int>, Journey>() // (stopId, numLegs) -> Journey
            val pq = PriorityQueue<Triple<Long, Int, Int>>(compareBy { it.first }) // (time, numLegs, stopId)

            // 3. Set starting point
            minTime[startStop.id to 0] = 0L
            bestJourneyTo[startStop.id to 0] = Journey(emptyList(), 0L, 0.0)
            pq.add(Triple(0L, 0, startStop.id))

            // 4. Run Dijkstra's algorithm
            while (pq.isNotEmpty()) {
                val (currentTime, currentLegs, currentStopId) = pq.poll()!!

                if (currentTime > minTime.getValue(currentStopId to currentLegs)) {
                    continue
                }

                if (currentLegs >= 5) {
                    continue // Stop expanding if transfer limit is reached
                }

                val currentJourney = bestJourneyTo.getValue(currentStopId to currentLegs)
                val routesThroughCurrent = stopsByRouteId.filterValues {
                    it.any { rs -> rs.busStopId == currentStopId }
                }

                for ((routeId, stopsOnThisRoute) in routesThroughCurrent) {
                    val startIndexOnRoute = stopsOnThisRoute.indexOfFirst { it.busStopId == currentStopId }

                    for (i in (startIndexOnRoute + 1) until stopsOnThisRoute.size) {
                        val nextStopId = stopsOnThisRoute[i].busStopId
                        val legSegment = stopsOnThisRoute.subList(startIndexOnRoute, i)
                        val legTime = legSegment.sumOf { it.timeToNext }
                        val legDistance = legSegment.sumOf { it.distanceToNext }

                        val newTotalTime = currentTime + legTime
                        val newNumLegs = currentJourney.legs.size + 1

                        if (newTotalTime < minTime.getValue(nextStopId to newNumLegs)) {
                            minTime[nextStopId to newNumLegs] = newTotalTime

                            val vehicle = allVehicles.find { it.routeId == routeId } ?: continue
                            val startOfLegEntity = allBusStopsMap[currentStopId] ?: continue
                            val endOfLegEntity = allBusStopsMap[nextStopId] ?: continue

                            val newLeg = RouteLeg(vehicle, startOfLegEntity, endOfLegEntity, legTime, legDistance)
                            val newJourney = Journey(
                                legs = currentJourney.legs + newLeg,
                                totalTime = newTotalTime,
                                totalDistance = currentJourney.totalDistance + legDistance,
                                routeId = routeId
                            )

                            bestJourneyTo[nextStopId to newNumLegs] = newJourney
                            pq.add(Triple(newTotalTime, newNumLegs, nextStopId))
                        }
                    }
                }
            }

            // 6. Post-process results to find the best journey
            val journeysToEnd = bestJourneyTo.entries
                .filter { it.key.first == endStop.id }
                .map { it.value }

            if (journeysToEnd.isEmpty()) {
                _routeResult.value = RouteSearchResult.NotFound
                return@launch
            }

            val fastestJourneyOverall = journeysToEnd.minByOrNull { it.totalTime }!!
            val fastestTimeThreshold = fastestJourneyOverall.totalTime * 1.1

            val bestJourney = journeysToEnd
                .sortedBy { it.legs.size }
                .firstOrNull { it.totalTime <= fastestTimeThreshold }
                ?: fastestJourneyOverall

            _routeResult.value = RouteSearchResult.Found(bestJourney)

            // Save route reminder message if user is logged in
            saveRouteReminderMessage(bestJourney)
        }
    }

    /**
     * Saves a route reminder message to the database and schedules a notification.
     * Only saves if user is logged in and has notifications enabled.
     */
    private suspend fun saveRouteReminderMessage(journey: Journey) {
        // Get the logged-in user
        val userId = SessionManager.loggedInUserId.first() ?: return // Not logged in, don't save
        val user = userDao.select(userId).first()
        if (!user.notifications) return // User has notifications disabled

        // Build route content description
        val routeContent = buildString {
            append("Route found! ")
            journey.legs.forEachIndexed { index, leg ->
                if (index > 0) append(" → ")
                append("${leg.startStop.name}")
                if (index == journey.legs.lastIndex) {
                    append(" → ${leg.endStop.name}")
                }
            }
            append("\nVehicles: ")
            journey.legs.forEach { leg ->
                append("${leg.vehicle.type} ${leg.vehicle.number}, ")
            }
            append("\nTotal distance: ${String.format("%.2f", journey.totalDistance)} km")
        }

        // Set event time to 1 minute from now
        val eventTime = LocalTime.now()
        val dateUntilEvent = Date(System.currentTimeMillis() + 60_000) // 1 minute from now

        // Create message entity
        val messageEntity = MessageEntity(
            title = "Recent route reminder",
            content = routeContent,
            dateUntilEvent = dateUntilEvent,
            eventTime = eventTime,
            messageType = MessageType.ROUTE_MESSAGE,
            fkTrip = null,
            fkRoute = journey.routeId
        )

        // Insert message and get its ID
        val messageId = messageDao.insert(messageEntity).toInt()

        // Create user message entity
        val userMessageEntity = UserMessageEntity(
            status = "UNREAD",
            priority = false,
            fkUser = userId,
            fkMessage = messageId
        )

        val userMessageId = userMessageDao.insert(userMessageEntity).toInt()

        // Schedule notification for 1 minute from now
        scheduleRouteReminderNotification(
            userMessageId = userMessageId,
            title = "Recent route reminder",
            content = routeContent,
            triggerTimeMillis = dateUntilEvent.time
        )
    }

    /**
     * Schedules a notification to be sent at the specified time.
     * When clicked, it will navigate to the Notifications screen.
     */
    private fun scheduleRouteReminderNotification(
        userMessageId: Int,
        title: String,
        content: String,
        triggerTimeMillis: Long
    ) {
        val intent = Intent(context, RouteReminderReceiver::class.java).apply {
            putExtra("notification_id", userMessageId)
            putExtra("title", title)
            putExtra("content", content)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            userMessageId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        try {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerTimeMillis,
                pendingIntent
            )
        } catch (e: SecurityException) {
            // If exact alarm permission is not granted, use inexact alarm
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                triggerTimeMillis,
                pendingIntent
            )
        }
    }

    fun clearFastestRouteInfo() {
        _routeResult.value = null
    }

    fun clearAltRouteInfo() {
        _alternativeRoutes.value = null
    }
}
