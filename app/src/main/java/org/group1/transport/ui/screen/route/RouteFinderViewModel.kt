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
    object NotFound : RouteSearchResult()
}

data class FastestTwoTransferRouteInfo(
    val vehicle1: VehicleEntity,
    val vehicle2: VehicleEntity,
    val vehicle3: VehicleEntity,
    val transferStop1: BusStopEntity,
    val transferStop2: BusStopEntity,
    val totalTime: Long,
    val totalDistance: Double
)

sealed class RouteOption {
    data class Direct(val info: FastestRouteInfo) : RouteOption()
    data class Transfer1(val info: FastestTransferRouteInfo) : RouteOption()
    data class Transfer2(val info: FastestTwoTransferRouteInfo) : RouteOption()
}

class RouteFinderViewModel(
    private val busStopDao: BusStopDao,
    private val routeDao: RouteDao,
    private val routeBusStopDao: RouteBusStopDao,
    private val vehicleDao: VehicleDao
) : ViewModel() {

    private val _alternativeRoutes = MutableStateFlow<List<RouteOption>>(emptyList())
    val alternativeRoutes = _alternativeRoutes.asStateFlow()

    private val _busStops = MutableStateFlow<List<BusStopEntity>>(emptyList())
    val busStops = _busStops.asStateFlow()

    private val _routeResult = MutableStateFlow<RouteSearchResult?>(null)
    val routeResult = _routeResult.asStateFlow()

    init {
        busStopDao.selectAll().onEach {
            _busStops.value = it
        }.launchIn(viewModelScope)
    }

    fun findFastestRoute(startStop: BusStopEntity, endStop: BusStopEntity) {
        viewModelScope.launch {
            _routeResult.value = null // Reset
            _alternativeRoutes.value = emptyList()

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

    fun findAlternativeRoutes(startStop: BusStopEntity, endStop: BusStopEntity) {
        viewModelScope.launch {
            _routeResult.value = null // Reset
            _alternativeRoutes.value = emptyList()

            val startNearest = busStopDao.select(startStop.id).first().nearestStops
            val endNearest = busStopDao.select(endStop.id).first().nearestStops

            val startCandidates = (listOf(startStop) + startNearest).distinctBy { it.id }
            val endCandidates = (listOf(endStop) + endNearest).distinctBy { it.id }


            val allRoutes = routeDao.selectAll().first()
            val allVehicles = vehicleDao.selectAll().first()
            val allRouteStops = routeBusStopDao.getAllBusStops().first()
            val allBusStopsMap = busStopDao.selectAll().first().associateBy { it.id }
            val stopsByRouteId = allRouteStops
                .groupBy { it.routeId }

            fun vehicleForRoute(routeId: Int) = allVehicles.firstOrNull { it.routeId == routeId }

            val results = mutableListOf<RouteOption>()

            fun bestDirect(a: BusStopEntity, b: BusStopEntity): RouteOption.Direct? {
                var minTime = Long.MAX_VALUE
                var best: FastestRouteInfo? = null

                for (route in allRoutes) {
                    val stopsOnRoute = stopsByRouteId[route.id] ?: continue
                    val startIndex = stopsOnRoute.indexOfFirst { it.busStopId == a.id }
                    val endIndex = stopsOnRoute.indexOfFirst { it.busStopId == b.id }

                    if (startIndex != -1 && endIndex != -1 && startIndex < endIndex) {
                        val segment = stopsOnRoute.subList(startIndex, endIndex)
                        val time = segment.sumOf { it.timeToNext }
                        if (time < minTime) {
                            val v = vehicleForRoute(route.id) ?: continue
                            minTime = time
                            best = FastestRouteInfo(
                                vehicle = v,
                                totalTime = time,
                                totalDistance = segment.sumOf { it.distanceToNext }
                            )
                        }
                    }
                }
                return best?.let { RouteOption.Direct(it) }
            }

            fun bestOneTransfer(a: BusStopEntity, b: BusStopEntity): RouteOption.Transfer1? {
                var minTime = Long.MAX_VALUE
                var best: FastestTransferRouteInfo? = null

                val startRoutesAndIndices = stopsByRouteId.mapNotNull { (routeId, stops) ->
                    val idx = stops.indexOfFirst { it.busStopId == a.id }
                    if (idx != -1) routeId to idx else null
                }.toMap()

                val endRoutesAndIndices = stopsByRouteId.mapNotNull { (routeId, stops) ->
                    val idx = stops.indexOfFirst { it.busStopId == b.id }
                    if (idx != -1) routeId to idx else null
                }.toMap()

                for ((route1Id, startIndex) in startRoutesAndIndices) {
                    val stops1 = stopsByRouteId[route1Id] ?: continue

                    for (i in (startIndex + 1) until stops1.size) {
                        val transferStop = allBusStopsMap[stops1[i].busStopId] ?: continue

                        for ((route2Id, endIndex) in endRoutesAndIndices) {
                            if (route1Id == route2Id) continue

                            val stops2 = stopsByRouteId[route2Id] ?: continue
                            val transferIndexOnLeg2 = stops2.indexOfFirst { it.busStopId == transferStop.id }
                            if (transferIndexOnLeg2 == -1 || transferIndexOnLeg2 >= endIndex) continue

                            val leg1 = stops1.subList(startIndex, i)
                            val leg2 = stops2.subList(transferIndexOnLeg2, endIndex)

                            val totalTime = leg1.sumOf { it.timeToNext } + leg2.sumOf { it.timeToNext }
                            if (totalTime < minTime) {
                                val v1 = vehicleForRoute(route1Id) ?: continue
                                val v2 = vehicleForRoute(route2Id) ?: continue
                                minTime = totalTime
                                best = FastestTransferRouteInfo(
                                    vehicle1 = v1,
                                    vehicle2 = v2,
                                    transferStop = transferStop,
                                    totalTime = totalTime,
                                    totalDistance = leg1.sumOf { it.distanceToNext } + leg2.sumOf { it.distanceToNext }
                                )
                            }
                        }
                    }
                }

                return best?.let { RouteOption.Transfer1(it) }
            }

            fun bestTwoTransfers(a: BusStopEntity, b: BusStopEntity): RouteOption.Transfer2? {
                var minTime = Long.MAX_VALUE
                var best: FastestTwoTransferRouteInfo? = null

                // Route1 contains start, route3 contains end.
                val startRoutes = stopsByRouteId.mapNotNull { (routeId, stops) ->
                    val idx = stops.indexOfFirst { it.busStopId == a.id }
                    if (idx != -1) routeId to idx else null
                }.toMap()

                val endRoutes = stopsByRouteId.mapNotNull { (routeId, stops) ->
                    val idx = stops.indexOfFirst { it.busStopId == b.id }
                    if (idx != -1) routeId to idx else null
                }.toMap()

                for ((route1Id, startIdx) in startRoutes) {
                    val stops1 = stopsByRouteId[route1Id] ?: continue

                    // pick transferStop1 on route1 after start
                    for (i in (startIdx + 1) until stops1.size) {
                        val transfer1 = allBusStopsMap[stops1[i].busStopId] ?: continue

                        // route2 must contain transfer1
                        for ((route2Id, stops2) in stopsByRouteId) {
                            if (route2Id == route1Id) continue
                            val t1on2 = stops2.indexOfFirst { it.busStopId == transfer1.id }
                            if (t1on2 == -1) continue

                            // pick transferStop2 on route2 after transfer1
                            for (j in (t1on2 + 1) until stops2.size) {
                                val transfer2 = allBusStopsMap[stops2[j].busStopId] ?: continue

                                // route3 must contain transfer2 and then end
                                for ((route3Id, endIdx) in endRoutes) {
                                    if (route3Id == route1Id || route3Id == route2Id) continue
                                    val stops3 = stopsByRouteId[route3Id] ?: continue

                                    val t2on3 = stops3.indexOfFirst { it.busStopId == transfer2.id }
                                    if (t2on3 == -1 || t2on3 >= endIdx) continue

                                    val leg1 = stops1.subList(startIdx, i)
                                    val leg2 = stops2.subList(t1on2, j)
                                    val leg3 = stops3.subList(t2on3, endIdx)

                                    val totalTime =
                                        leg1.sumOf { it.timeToNext } +
                                                leg2.sumOf { it.timeToNext } +
                                                leg3.sumOf { it.timeToNext }

                                    if (totalTime < minTime) {
                                        val v1 = vehicleForRoute(route1Id) ?: continue
                                        val v2 = vehicleForRoute(route2Id) ?: continue
                                        val v3 = vehicleForRoute(route3Id) ?: continue

                                        minTime = totalTime
                                        best = FastestTwoTransferRouteInfo(
                                            vehicle1 = v1,
                                            vehicle2 = v2,
                                            vehicle3 = v3,
                                            transferStop1 = transfer1,
                                            transferStop2 = transfer2,
                                            totalTime = totalTime,
                                            totalDistance =
                                            leg1.sumOf { it.distanceToNext } +
                                                    leg2.sumOf { it.distanceToNext } +
                                                    leg3.sumOf { it.distanceToNext }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                return best?.let { RouteOption.Transfer2(it) }
            }

            for (a in startCandidates) {
                for (b in endCandidates) {
                    if (a.id == b.id) continue
                    bestDirect(a, b)?.let(results::add)
                    bestOneTransfer(a, b)?.let(results::add)
                    bestTwoTransfers(a, b)?.let(results::add)
                }
            }

            val uniqueSorted = results
                .distinctBy { opt ->
                    when (opt) {
                        is RouteOption.Direct -> "D:${opt.info.vehicle.id}:${opt.info.totalTime}:${opt.info.totalDistance}"
                        is RouteOption.Transfer1 -> "T1:${opt.info.vehicle1.id}:${opt.info.vehicle2.id}:${opt.info.transferStop.id}:${opt.info.totalTime}"
                        is RouteOption.Transfer2 -> "T2:${opt.info.vehicle1.id}:${opt.info.vehicle2.id}:${opt.info.vehicle3.id}:${opt.info.transferStop1.id}:${opt.info.transferStop2.id}:${opt.info.totalTime}"
                    }
                }
                .sortedBy {
                    when (it) {
                        is RouteOption.Direct -> it.info.totalTime
                        is RouteOption.Transfer1 -> it.info.totalTime
                        is RouteOption.Transfer2 -> it.info.totalTime
                    }
                }

            _alternativeRoutes.value = uniqueSorted
        }
    }

    fun clearFastestRouteInfo() {
        _routeResult.value = null
    }

    fun clearAlternativeRoutes() {
        _alternativeRoutes.value = emptyList()
    }
}
