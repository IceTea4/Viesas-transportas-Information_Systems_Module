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

class EditRouteViewModel(
    private val routeBusStopDao: RouteBusStopDao,
    private val busStopDao: BusStopDao
) : ViewModel() {
    private val _routeBusStops = MutableStateFlow<List<RouteBusStopEntity>>(emptyList())
    val routeBusStops = _routeBusStops.asStateFlow()
    private val _allBusStops = MutableStateFlow<List<BusStopEntity>>(emptyList())
    val allBusStops = _allBusStops.asStateFlow()
    fun loadRoute(routeId: Int) {
        routeBusStopDao.getBusStopsForRoute(routeId).onEach {
            _routeBusStops.value = it
        }.launchIn(viewModelScope)
        busStopDao.selectAll().onEach {
            _allBusStops.value = it
        }.launchIn(viewModelScope)
    }
    fun addBusStop(routeId: Int, busStop: BusStopEntity) {
        viewModelScope.launch {
            val maxStopNumber = _routeBusStops.value.maxOfOrNull { it.routeStopNumber } ?: 0
            val newRouteBusStop = RouteBusStopEntity(
                routeId = routeId,
                busStopId = busStop.id,
                routeStopNumber = maxStopNumber + 1,
                distanceToNext = 0.0, // Placeholder
                timeToNext = 0 // Placeholder
            )
            routeBusStopDao.insert(newRouteBusStop)
        }
    }
    fun removeBusStop(routeBusStop: RouteBusStopEntity) {
        viewModelScope.launch {
            routeBusStopDao.delete(routeBusStop)
        }
    }
}