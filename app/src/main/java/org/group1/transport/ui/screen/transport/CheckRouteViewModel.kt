package org.group1.transport.ui.screen.transport

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.group1.transport.db.RouteBusStopDao
import org.group1.transport.db.RouteBusStopEntity

class CheckRouteViewModel(
    private val routeBusStopDao: RouteBusStopDao
) : ViewModel() {

    private val _routeBusStops = MutableStateFlow<List<RouteBusStopEntity>>(emptyList())
    val routeBusStops = _routeBusStops.asStateFlow()

    fun loadRoute(routeId: Int) {
        routeBusStopDao.getBusStopsForRoute(routeId).onEach {
            _routeBusStops.value = it
        }.launchIn(viewModelScope)
    }
}
