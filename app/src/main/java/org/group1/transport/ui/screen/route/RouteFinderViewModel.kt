package org.group1.transport.ui.screen.route

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.group1.transport.db.*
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
    val totalDistance: Double
)

sealed class RouteSearchResult {
    data class Found(val journey: Journey) : RouteSearchResult()
    data class FoundList(val journeys: List<Journey>) : RouteSearchResult()
    object NotFound : RouteSearchResult()
}

class RouteFinderViewModel(
    private val busStopDao: BusStopDao,
    private val routeDao: RouteDao,
    private val routeBusStopDao: RouteBusStopDao,
    private val vehicleDao: VehicleDao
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

            val alternativeJourneys =
                findJourneysWithDifferentCriteria(startStop, endStop)
                    .filterNot { it == fastestJourney }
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
                        val journey = Journey(listOf(leg), legTime, legDistance)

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
                            val newJourney = Journey(currentJourney.legs + newLeg, newTotalTime, currentJourney.totalDistance + legDistance)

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
        }
    }

    fun clearFastestRouteInfo() {
        _routeResult.value = null
    }

    fun clearAltRouteInfo() {
        _alternativeRoutes.value = null
    }
}
