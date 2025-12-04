package org.group1.transport.ui.screen.analytics.functions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PeakHoursViewModel(private val analyticsService: AnalyticsService) : ViewModel() {

    private val _peakHoursData = MutableStateFlow<List<PeakHoursData>>(emptyList())
    val peakHoursData = _peakHoursData.asStateFlow()

    init {
        viewModelScope.launch {
            _peakHoursData.value = analyticsService.getPeakHours()
        }
    }
}
