package org.group1.transport.ui.screen.transport

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.group1.transport.db.RouteDao
import org.group1.transport.db.VehicleDao
import org.group1.transport.db.VehicleEntity

class TransportViewModel(
    vehicleDao: VehicleDao,
    routeDao: RouteDao
) : ViewModel() {

    private val _vehiclesWithRoutes = MutableStateFlow<List<VehicleEntity>>(emptyList())
    val vehiclesWithRoutes = _vehiclesWithRoutes.asStateFlow()

    init {
        combine(vehicleDao.selectAll(), routeDao.selectAll()) { vehicles, routes ->
            val routeIds = routes.map { it.id }.toSet()
            vehicles.filter { routeIds.contains(it.routeId) }
        }.onEach {
            _vehiclesWithRoutes.value = it
        }.launchIn(viewModelScope)
    }
}
