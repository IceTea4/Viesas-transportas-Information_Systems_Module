package org.group1.transport.ui.screen.analytics.functions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BusStopAnalyticsData(val busStopName: String, val ticketCount: Int)

class BusStopAnalyticsViewModel(private val analyticsService: AnalyticsService) : ViewModel() {

    private val _busStopData = MutableStateFlow<List<BusStopAnalyticsData>>(emptyList())
    val busStopData = _busStopData.asStateFlow()

    init {
        viewModelScope.launch {
            _busStopData.value = analyticsService.getBusStopAnalytics()
        }
    }
}
