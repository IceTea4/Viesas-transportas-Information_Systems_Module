package org.group1.transport.ui.screen.busstop.view

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import org.group1.transport.db.BusStopDao
import org.group1.transport.db.BusStopEntity
import org.group1.transport.db.BusStopWithNearest

@OptIn(ExperimentalCoroutinesApi::class)
class BusStopViewModel(
    val dao: BusStopDao,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val stateFlow = MutableStateFlow(BusStopViewState(newBusStop().busStop))
    val state = stateFlow.asStateFlow()

    private var stateValue: BusStopViewState
        get() = stateFlow.value
        set(value) = stateFlow.update { value }

    init {
        savedStateHandle.getStateFlow("busstopId", null as String?)
            .flatMapLatest { busStopIdString ->
                busStopIdString?.toIntOrNull()?.let {
                    dao.select(it)
                } ?: flowOf(newBusStop())
            }
            .flowOn(Dispatchers.IO)
            .onEach {
                stateValue = stateValue.copy(busstop = it.busStop)
            }
            .launchIn(viewModelScope)
    }
}

private fun newBusStop() = BusStopWithNearest(
    busStop = BusStopEntity(
        id = 0,
        name = "",
        address = "",
        latitude = 0.0,
        longitude = 0.0
    ),
    nearestStops = emptyList()
)
