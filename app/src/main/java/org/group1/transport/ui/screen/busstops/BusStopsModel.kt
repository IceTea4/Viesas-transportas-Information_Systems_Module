package org.group1.transport.ui.screen.busstops

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.group1.transport.db.BusStopDao
import org.group1.transport.db.BusStopEntity

class BusStopsModel(
    val dao: BusStopDao
) : ViewModel() {

    private val stateFlow = MutableStateFlow(BusStopsState())
    val state = stateFlow.asStateFlow()

    private var stateValue: BusStopsState
        get() = stateFlow.value
        set(value) = stateFlow.update { value }

    init {
        dao.selectAll()
            .flowOn(Dispatchers.IO)
            .onEach { busstops ->
                stateValue = stateValue.copy(
                    busstops = busstops
                )
            }
            .launchIn(viewModelScope)
    }

    fun setFilter(text: String) {
        stateValue = stateValue.copy(
            filter = text,
        )
    }

    fun deleteBusStop(busstop: BusStopEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.delete(busstop)
        }
    }

    fun useBusStop(busstop: BusStopEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.update(busstop)
        }
    }
}
