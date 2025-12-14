package org.group1.transport.ui.screen.transport

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.group1.transport.db.BusStopDao
import org.group1.transport.db.BusStopEntity
import org.group1.transport.db.RouteBusStopDao
import org.group1.transport.db.RouteBusStopEntity
import org.group1.transport.db.RouteDao

data class EditRouteStopDetails(
    val routeBusStop: RouteBusStopEntity,
    val busStopName: String
)

class EditRouteViewModel(
    private val routeBusStopDao: RouteBusStopDao,
    private val busStopDao: BusStopDao,
    private val routeDao: RouteDao
) : ViewModel() {

    private val _routeStopsDetails = MutableStateFlow<List<EditRouteStopDetails>>(emptyList())
    val routeStopsDetails = _routeStopsDetails.asStateFlow()

    private val _allBusStops = MutableStateFlow<List<BusStopEntity>>(emptyList())
    val allBusStops = _allBusStops.asStateFlow()

    private var saveSuccess = true

    fun loadRoute(routeId: Int) {
        val routeBusStopsFlow = routeBusStopDao.getBusStopsForRoute(routeId)
        val allBusStopsFlow = busStopDao.selectAll()

        combine(routeBusStopsFlow, allBusStopsFlow) { routeBusStops, allBusStops ->
            val busStopsMap = allBusStops.associateBy { it.id }
            routeBusStops.map {
                EditRouteStopDetails(
                    routeBusStop = it,
                    busStopName = busStopsMap[it.busStopId]?.name ?: "Unknown Stop"
                )
            }
        }.onEach {
            _routeStopsDetails.value = it
        }.launchIn(viewModelScope)

        busStopDao.selectAll().onEach {
            _allBusStops.value = it
        }.launchIn(viewModelScope)
    }

    fun addBusStop(routeId: Int, busStop: BusStopEntity) {
        viewModelScope.launch {
            try {
                val currentStops = _routeStopsDetails.value
                val allStopsMap = _allBusStops.value.associateBy { it.id }

                if (currentStops.isNotEmpty()) {
                    val lastRouteStop = currentStops.last().routeBusStop
                    allStopsMap[lastRouteStop.busStopId]?.let { lastBusStop ->
                        val updatedLastRouteStop = lastRouteStop.copy(
                            distanceToNext = calculateDistance(lastBusStop, busStop),
                            timeToNext = calculateTime(lastBusStop, busStop)
                        )
                        routeBusStopDao.update(updatedLastRouteStop)
                    }
                }

                val newRouteBusStop = RouteBusStopEntity(
                    routeId = routeId,
                    busStopId = busStop.id,
                    routeStopNumber = currentStops.size + 1,
                    distanceToNext = 0.0,
                    timeToNext = 0L
                )
                routeBusStopDao.insert(newRouteBusStop)
            } catch (e: Exception) {
                saveSuccess = false
            }
        }
    }

    fun removeBusStop(routeBusStop: RouteBusStopEntity) {
        viewModelScope.launch {
            try {
                routeBusStopDao.delete(routeBusStop)
            } catch (e: Exception) {
                saveSuccess = false
            }
        }
    }

    fun deleteRoute(routeId: Int, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                routeDao.deleteById(routeId)
                onResult(true)
            } catch (e: Exception) {
                onResult(false)
            }
        }
    }

    fun onDoneClicked(callback: (Boolean) -> Unit) {
        callback(saveSuccess)
        saveSuccess = true // Reset for next time
    }

    private fun calculateDistance(stop1: BusStopEntity, stop2: BusStopEntity): Double {
        return (1..5).random().toDouble()
    }

    private fun calculateTime(stop1: BusStopEntity, stop2: BusStopEntity): Long {
        return (180000..600000).random().toLong()
    }
}