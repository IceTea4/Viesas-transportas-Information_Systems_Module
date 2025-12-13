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

    init {
        busStopDao.selectAll().onEach {
            _busStops.value = it
        }.launchIn(viewModelScope)
    }

    fun findFastestRoute(startStop: BusStopEntity, endStop: BusStopEntity) {
        viewModelScope.launch {
            _routeResult.value = null // Reset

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

    fun clearFastestRouteInfo() {
        _routeResult.value = null
    }
}