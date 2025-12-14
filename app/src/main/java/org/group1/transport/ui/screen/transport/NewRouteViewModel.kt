package org.group1.transport.ui.screen.transport

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.group1.transport.db.BusStopDao
import org.group1.transport.db.BusStopEntity
import org.group1.transport.db.RouteBusStopDao
import org.group1.transport.db.RouteBusStopEntity
import org.group1.transport.db.RouteDao
import org.group1.transport.db.RouteEntity
import org.group1.transport.db.VehicleDao
import org.group1.transport.db.VehicleEntity
import kotlin.math.*

class NewRouteViewModel(
    private val vehicleDao: VehicleDao,
    private val busStopDao: BusStopDao,
    private val routeDao: RouteDao,
    private val routeBusStopDao: RouteBusStopDao
) : ViewModel() {


    private var saveSuccess = true
    private val _vehicles = MutableStateFlow<List<VehicleEntity>>(emptyList())
    val vehicles = _vehicles.asStateFlow()

    private val _allBusStops = MutableStateFlow<List<BusStopEntity>>(emptyList())
    val allBusStops = _allBusStops.asStateFlow()

    private val _selectedBusStops = MutableStateFlow<List<BusStopEntity>>(emptyList())
    val selectedBusStops = _selectedBusStops.asStateFlow()

    init {
        vehicleDao.selectAll().onEach {
            _vehicles.value = it
        }.launchIn(viewModelScope)

        busStopDao.selectAll().onEach {
            _allBusStops.value = it
        }.launchIn(viewModelScope)
    }

    fun addBusStop(busStop: BusStopEntity) {
        _selectedBusStops.update { currentStops ->
//            if (busStop in currentStops) currentStops else
                currentStops + busStop
        }
    }

    fun onDoneClicked(callback: (Boolean) -> Unit) {
        callback(saveSuccess)
        saveSuccess = true // Reset for next time
    }

    fun removeBusStop(busStop: BusStopEntity) {
        _selectedBusStops.update { currentStops ->
            currentStops - busStop
        }
    }

    fun createRoute(vehicle: VehicleEntity, busStops: List<BusStopEntity>) {
        viewModelScope.launch {
            if (busStops.size < 2) return@launch // Need at least 2 stops for a route

            val start = busStops.first().name
            val end = busStops.last().name
            val (totalDistance, totalDuration) = calculateRouteDetails(busStops)

            val route = RouteEntity(
                start = start,
                end = end,
                totalDistance = totalDistance,
                totalDuration = totalDuration
            )
            val routeId = routeDao.insert(route).toInt()

            vehicleDao.update(vehicle.copy(routeId = routeId))

            var distanceToNext = 0.0
            var timeToNext = 0L

            for ((index, busStop) in busStops.withIndex()) {
                if(index < busStops.size - 1) {
                    val nextStop = busStops[index+1]
                    distanceToNext = calculateDistance(busStop, nextStop)
                    timeToNext = calculateTime(distanceToNext)
                } else {
                    distanceToNext = 0.0
                    timeToNext = 0L
                }

                val routeBusStop = RouteBusStopEntity(
                    routeStopNumber = index + 1,
                    distanceToNext = distanceToNext,
                    timeToNext = timeToNext,
                    routeId = routeId,
                    busStopId = busStop.id
                )
                routeBusStopDao.insert(routeBusStop)
            }
        }
    }

    private fun calculateRouteDetails(busStops: List<BusStopEntity>): Pair<Double, Long> {
        var totalDistance = 0.0
        var totalDuration = 0L
        for (i in 0 until busStops.size - 1) {
            val distance = calculateDistance(busStops[i], busStops[i + 1])
            totalDistance += distance
            totalDuration += calculateTime(distance)
        }
        return Pair(totalDistance, totalDuration)
    }

    private fun calculateDistance(stop1: BusStopEntity, stop2: BusStopEntity): Double {
        val earthRadius = 6371.0

        val lat1 = Math.toRadians(stop1.latitude)
        val lon1 = Math.toRadians(stop1.longitude)
        val lat2 = Math.toRadians(stop2.latitude)
        val lon2 = Math.toRadians(stop2.longitude)

        val dLat = lat2 - lat1
        val dLon = lon2 - lon1

        val a = sin(dLat / 2).pow(2) + cos(lat1) * cos(lat2) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        return earthRadius * c
    }

    private fun calculateTime(distance: Double): Long {
        val speed = 45.0
        val timeInHours = distance / speed
        return (timeInHours * 3600000).toLong()
    }
}
