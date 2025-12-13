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

data class FastestRouteInfo(
    val vehicle: VehicleEntity,
    val totalTime: Long,
    val totalDistance: Double
)

data class FastestTransferRouteInfo(
    val vehicle1: VehicleEntity,
    val vehicle2: VehicleEntity,
    val transferStop: BusStopEntity,
    val totalTime: Long,
    val totalDistance: Double
)

sealed class RouteSearchResult {
    data class Direct(val info: FastestRouteInfo) : RouteSearchResult()
    data class Transfer(val info: FastestTransferRouteInfo) : RouteSearchResult()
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

            val allRoutes = routeDao.selectAll().first()
            val allVehicles = vehicleDao.selectAll().first()
            val allRouteStops = routeBusStopDao.getAllBusStops().first()
            val allBusStopsMap = busStopDao.selectAll().first().associateBy { it.id }
            val stopsByRouteId = allRouteStops.groupBy { it.routeId }

            // Stage 1: Find Direct Route
            var minDirectTime = Long.MAX_VALUE
            var bestDirectInfo: FastestRouteInfo? = null

            for (route in allRoutes) {
                val stopsOnRoute = stopsByRouteId[route.id] ?: continue
                val startIndex = stopsOnRoute.indexOfFirst { it.busStopId == startStop.id }
                val endIndex = stopsOnRoute.indexOfFirst { it.busStopId == endStop.id }

                if (startIndex != -1 && endIndex != -1 && startIndex < endIndex) {
                    val segment = stopsOnRoute.subList(startIndex, endIndex)
                    val travelTime = segment.sumOf { it.timeToNext }
                    if (travelTime < minDirectTime) {
                        minDirectTime = travelTime
                        val vehicle = allVehicles.find { it.routeId == route.id }
                        if (vehicle != null) {
                            bestDirectInfo = FastestRouteInfo(
                                vehicle = vehicle,
                                totalTime = travelTime,
                                totalDistance = segment.sumOf { it.distanceToNext }
                            )
                        }
                    }
                }
            }

            if (bestDirectInfo != null) {
                _routeResult.value = RouteSearchResult.Direct(bestDirectInfo)
                return@launch
            }

            // Stage 2: Find One-Transfer Route
            var minTransferTime = Long.MAX_VALUE
            var bestTransferInfo: FastestTransferRouteInfo? = null

            val startRoutesAndIndices = stopsByRouteId.mapNotNull { (routeId, stops) ->
                val index = stops.indexOfFirst { it.busStopId == startStop.id }
                if (index != -1) routeId to index else null
            }.toMap()

            val endRoutesAndIndices = stopsByRouteId.mapNotNull { (routeId, stops) ->
                val index = stops.indexOfFirst { it.busStopId == endStop.id }
                if (index != -1) routeId to index else null
            }.toMap()

            for ((route1Id, startIndex) in startRoutesAndIndices) {
                val stops1 = stopsByRouteId[route1Id]!!
                for (i in (startIndex + 1) until stops1.size) {
                    val transferStopCandidate = allBusStopsMap[stops1[i].busStopId] ?: continue

                    for ((route2Id, endIndex) in endRoutesAndIndices) {
                        if (route1Id == route2Id) continue

                        val stops2 = stopsByRouteId[route2Id]!!
                        val transferIndexOnLeg2 = stops2.indexOfFirst { it.busStopId == transferStopCandidate.id }

                        if (transferIndexOnLeg2 != -1 && transferIndexOnLeg2 < endIndex) {
                            val leg1Segment = stops1.subList(startIndex, i)
                            val leg1Time = leg1Segment.sumOf { it.timeToNext }

                            val leg2Segment = stops2.subList(transferIndexOnLeg2, endIndex)
                            val leg2Time = leg2Segment.sumOf { it.timeToNext }

                            val totalTime = leg1Time + leg2Time

                            if (totalTime < minTransferTime) {
                                minTransferTime = totalTime
                                val vehicle1 = allVehicles.find { it.routeId == route1Id }
                                val vehicle2 = allVehicles.find { it.routeId == route2Id }

                                if (vehicle1 != null && vehicle2 != null) {
                                    bestTransferInfo = FastestTransferRouteInfo(
                                        vehicle1 = vehicle1,
                                        vehicle2 = vehicle2,
                                        transferStop = transferStopCandidate,
                                        totalTime = totalTime,
                                        totalDistance = leg1Segment.sumOf { it.distanceToNext } + leg2Segment.sumOf { it.distanceToNext }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            _routeResult.value = if (bestTransferInfo != null) {
                RouteSearchResult.Transfer(bestTransferInfo)
            } else {
                RouteSearchResult.NotFound
            }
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
