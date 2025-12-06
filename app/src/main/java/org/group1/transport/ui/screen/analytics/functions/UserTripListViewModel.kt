package org.group1.transport.ui.screen.analytics.functions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.group1.transport.db.SessionManager
import org.group1.transport.db.TripEntity
import java.text.SimpleDateFormat
import java.util.Locale

class UserTripListViewModel(private val analyticsService: AnalyticsService) : ViewModel() {

    private val _trips = MutableStateFlow<List<TripEntity>>(emptyList())
    private val _isUserLoggedIn = MutableStateFlow(false)
    val isUserLoggedIn = _isUserLoggedIn.asStateFlow()

    private val _startDateFilter = MutableStateFlow("")
    val startDateFilter = _startDateFilter.asStateFlow()

    private val _endDateFilter = MutableStateFlow("")
    val endDateFilter = _endDateFilter.asStateFlow()

    val filteredTrips = _trips.combine(_startDateFilter) { trips, startDate ->
        filterTrips(trips, startDate, _endDateFilter.value)
    }.combine(_endDateFilter) { trips, endDate ->
        filterTrips(trips, _startDateFilter.value, endDate)
    }

    init {
        viewModelScope.launch {
            val userId = SessionManager.loggedInUserId.first()
            _isUserLoggedIn.value = userId != null

            if (userId != null) {
                _trips.value = analyticsService.getUserTrips(userId)
            }
        }
    }

    fun onStartDateChanged(date: String) {
        _startDateFilter.value = date
    }

    fun onEndDateChanged(date: String) {
        _endDateFilter.value = date
    }

    private fun filterTrips(trips: List<TripEntity>, startDateStr: String, endDateStr: String): List<TripEntity> {
        val sdf = SimpleDateFormat("yyyy.MM.dd", Locale.getDefault())
        val startDate = try { sdf.parse(startDateStr) } catch (e: Exception) { null }
        val endDate = try { sdf.parse(endDateStr) } catch (e: Exception) { null }

        return trips.filter { trip ->
            val tripDate = trip.creationDate
            val afterStart = startDate == null || tripDate.after(startDate) || tripDate == startDate
            val beforeEnd = endDate == null || tripDate.before(endDate) || tripDate == endDate
            afterStart && beforeEnd
        }
    }
}
