package org.group1.transport.ui.screen.analytics.functions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.group1.transport.db.VehicleType

data class VehicleTypeAnalyticsData(val vehicleType: VehicleType, val ticketCount: Int)

class VehicleTypeAnalyticsViewModel(private val analyticsService: AnalyticsService) : ViewModel() {

    private val _vehicleTypeData = MutableStateFlow<List<VehicleTypeAnalyticsData>>(emptyList())
    val vehicleTypeData = _vehicleTypeData.asStateFlow()

    init {
        viewModelScope.launch {
            _vehicleTypeData.value = analyticsService.getVehicleTypePopularity()
        }
    }
}