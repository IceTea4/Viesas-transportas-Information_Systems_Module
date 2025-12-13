package org.group1.transport.ui.screen.transport

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.group1.transport.db.BusStopDao
import org.group1.transport.db.RouteBusStopDao

data class RouteStopDetails(
    val routeStopNumber: Int,
    val busStopName: String,
    val distanceToNext: Double,
    val timeToNext: Long
)

class CheckRouteViewModel(
    private val routeBusStopDao: RouteBusStopDao,
    private val busStopDao: BusStopDao
) : ViewModel() {

    private val _routeStopsDetails = MutableStateFlow<List<RouteStopDetails>>(emptyList())
    val routeStopsDetails = _routeStopsDetails.asStateFlow()

    private val _startStop = MutableStateFlow<String?>(null)
    val startStop = _startStop.asStateFlow()

    private val _endStop = MutableStateFlow<String?>(null)
    val endStop = _endStop.asStateFlow()

    private val _totalDistance = MutableStateFlow(0.0)
    val totalDistance = _totalDistance.asStateFlow()

    private val _totalDuration = MutableStateFlow(0L)
    val totalDuration = _totalDuration.asStateFlow()

    fun loadRoute(routeId: Int) {
        val routeBusStopsFlow = routeBusStopDao.getBusStopsForRoute(routeId)
        val allBusStopsFlow = busStopDao.selectAll()

        combine(routeBusStopsFlow, allBusStopsFlow) { routeBusStops, allBusStops ->
            val busStopsMap = allBusStops.associateBy { it.id }
            routeBusStops.map {
                RouteStopDetails(
                    routeStopNumber = it.routeStopNumber,
                    busStopName = busStopsMap[it.busStopId]?.name ?: "Unknown Stop",
                    distanceToNext = it.distanceToNext,
                    timeToNext = it.timeToNext
                )
            }
        }.onEach { detailsList ->
            _routeStopsDetails.value = detailsList
            if (detailsList.isNotEmpty()) {
                _startStop.value = detailsList.first().busStopName
                _endStop.value = detailsList.last().busStopName
                _totalDistance.value = detailsList.sumOf { it.distanceToNext }
                _totalDuration.value = detailsList.sumOf { it.timeToNext }
            } else {
                _startStop.value = null
                _endStop.value = null
                _totalDistance.value = 0.0
                _totalDuration.value = 0L
            }
        }.launchIn(viewModelScope)
    }
}
