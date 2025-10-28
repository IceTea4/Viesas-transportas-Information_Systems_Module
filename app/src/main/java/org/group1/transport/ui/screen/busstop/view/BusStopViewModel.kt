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
import kotlinx.coroutines.launch
import org.group1.transport.db.BusStopDao
import org.group1.transport.db.BusStopEntity
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class BusStopViewModel(
    val dao: BusStopDao,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val stateFlow = MutableStateFlow(BusStopViewState(newBusStop()))
    val state = stateFlow.asStateFlow()

    private var stateValue: BusStopViewState
        get() = stateFlow.value
        set(value) = stateFlow.update { value }

    init {
        savedStateHandle.getStateFlow("busstopId", null as String?)
            .flatMapLatest { it ->
                it?.let {
                    dao.select(UUID.fromString(it))
                } ?: flowOf(newBusStop())
            }
            .flowOn(Dispatchers.IO)
            .onEach {
                stateValue = stateValue.copy(busstop = it)
            }
            .launchIn(viewModelScope)
    }

    fun include(item: String) {
        val busstop = stateValue.busstop.copy(
            included = stateValue.busstop.included + item
        )

        viewModelScope.launch(Dispatchers.IO) {
            dao.upsert(busstop)
        }

        stateValue = stateValue.copy(busstop = busstop)
    }

    fun exclude(item: String) {
        val busstop = stateValue.busstop.copy(
            excluded = stateValue.busstop.excluded + item
        )

        viewModelScope.launch(Dispatchers.IO) {
            dao.upsert(busstop)
        }

        stateValue = stateValue.copy(busstop = busstop)
    }

    fun reset(item: String) {
        val busstop = stateValue.busstop.copy(
            included = stateValue.busstop.included - item,
            excluded = stateValue.busstop.excluded - item
        )

        viewModelScope.launch(Dispatchers.IO) {
            dao.upsert(busstop)
        }

        stateValue = stateValue.copy(busstop = busstop)
    }

    fun clear() {
        val busstop = stateValue.busstop.copy(
            items = stateValue.busstop.items,
            included = emptyList(),
            excluded = emptyList(),
        )

        viewModelScope.launch(Dispatchers.IO) {
            dao.upsert(busstop)
        }

        stateValue = stateValue.copy(busstop = busstop)
    }
}

private fun newBusStop() = BusStopEntity(
    id = UUID.randomUUID(),
    name = "",
    items = emptyList()
)
