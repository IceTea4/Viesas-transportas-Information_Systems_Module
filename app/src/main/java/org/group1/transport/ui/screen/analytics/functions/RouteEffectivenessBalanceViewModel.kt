package org.group1.transport.ui.screen.analytics.functions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Date

data class RouteEffectivenessData(
    val routeName: String,
    val balanceIndicator: Double,
    val isOverloaded: Boolean,
    val ticketCount: Int,
    val totalCapacity: Int
)

class RouteEffectivenessBalanceViewModel(private val analyticsService: AnalyticsService) : ViewModel() {

    private val _uiState = MutableStateFlow(RouteEffectivenessState())
    val uiState = _uiState.asStateFlow()

    fun onStartDateSelected(date: Date) {
        _uiState.value = _uiState.value.copy(startDate = date)
    }

    fun onEndDateSelected(date: Date) {
        _uiState.value = _uiState.value.copy(endDate = date)
    }

    fun calculateEffectiveness() {
        val startDate = _uiState.value.startDate
        val endDate = _uiState.value.endDate

        if (startDate != null && endDate != null) {
            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(isLoading = true, hasCalculated = true)
                val result = analyticsService.calculateRouteEffectiveness(startDate, endDate)
                _uiState.value = _uiState.value.copy(isLoading = false, results = result)
            }
        }
    }
}

data class RouteEffectivenessState(
    val startDate: Date? = null,
    val endDate: Date? = null,
    val results: List<RouteEffectivenessData> = emptyList(),
    val isLoading: Boolean = false,
    val hasCalculated: Boolean = false // To distinguish between initial empty state and an empty result
)
