package org.group1.transport.ui.screen.busstop.create

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.group1.transport.db.BusStopDao
import org.group1.transport.db.BusStopEntity
import org.group1.transport.db.BusStopWithNearest

@OptIn(ExperimentalCoroutinesApi::class)
class BusStopCreateModel(
    val dao: BusStopDao,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val actionsFlow = MutableSharedFlow<BusStopCreateAction>(
        extraBufferCapacity = 2,
        onBufferOverflow = BufferOverflow.DROP_OLDEST)
    private val stateFlow = MutableStateFlow(BusStopCreateState(newBusStop()))
    val actions = actionsFlow.asSharedFlow()
    val state = stateFlow.asStateFlow()

    private var stateValue: BusStopCreateState
        get() = stateFlow.value
        set(value) = stateFlow.update { value }

    init {
        savedStateHandle.getStateFlow("busstopId", -1)
            .flatMapLatest { busStopId ->
                if (busStopId != -1) {
                    dao.select(busStopId)
                } else {
                    flowOf(newBusStop())
                }
            }
            .flowOn(Dispatchers.IO)
            .onEach {
                stateValue = stateValue.copy(busstopWithNearest = it)
            }
            .launchIn(viewModelScope)

        dao.selectAll()
            .flowOn(Dispatchers.IO)
            .onEach {
                stateValue = stateValue.copy(allStops = it)
            }
            .launchIn(viewModelScope)
    }

    fun save() {
        viewModelScope.launch {
            if (!validate()) {
                return@launch
            }

            stateValue = stateValue.copy(
                busstopWithNearest =
                    stateValue.busstopWithNearest.copy(busStop = stateValue.busstop.trim())
            )

            viewModelScope.launch(Dispatchers.IO) {
                if (dao.upsert(stateValue.busstop)) {
                    BusStopCreateAction.Back.send()
                } else {
                    stateValue = stateValue.copy(
                        nameError = true
                    )
                }
            }
        }
    }

    private suspend fun validate(): Boolean {
        val name = stateValue.busstop.name.trim()
        val address = stateValue.busstop.address.trim()
        val latitude = stateValue.busstop.latitude
        val longitude = stateValue.busstop.longitude

        if (name.isBlank()) {
            stateValue = stateValue.copy(nameError = true)
            return false
        }
        if (address.isBlank()) {
            stateValue = stateValue.copy(addressError = true)
            return false
        }
        if (latitude == 0.0) {
            stateValue = stateValue.copy(latitudeError = true)
            return false
        }
        if (longitude == 0.0) {
            stateValue = stateValue.copy(longitudeError = true)
            return false
        }

        val existingByName = withContext(Dispatchers.IO) {
            dao.select(name).firstOrNull()
        }

        if (existingByName != null) {
            stateValue = stateValue.copy(nameError = true)
            return false
        }

        return true
    }

    fun setName(value: String) {
        stateValue = stateValue.copy(
            busstopWithNearest =
                stateValue.busstopWithNearest.copy(busStop = stateValue.busstop.copy(name = value)),
            nameError = false
        )
    }

    fun setAddress(value: String) {
        stateValue = stateValue.copy(
            busstopWithNearest =
                stateValue.busstopWithNearest.copy(busStop = stateValue.busstop.copy(address = value)),
            addressError = false
        )
    }

    fun setLatitude(value: String) {
        val latitude = value.toDoubleOrNull() ?: 0.0
        stateValue = stateValue.copy(
            busstopWithNearest =
                stateValue.busstopWithNearest.copy(busStop = stateValue.busstop.copy(latitude = latitude)),
            latitudeError = false,
        )
    }

    fun setLongitude(value: String) {
        val longitude = value.toDoubleOrNull() ?: 0.0
        stateValue = stateValue.copy(
            busstopWithNearest =
                stateValue.busstopWithNearest.copy(busStop = stateValue.busstop.copy(longitude = longitude)),
            longitudeError = false,
        )
    }

    fun toggleNearest(busstop: BusStopEntity) {
        val current = stateValue.nearestStops.toMutableList()
        if (current.any { it.id == busstop.id }) {
            current.removeAll { it.id == busstop.id }
        } else {
            current.add(busstop)
        }
        stateValue = stateValue.copy(
            busstopWithNearest =
                stateValue.busstopWithNearest.copy(nearestStops = current)
        )
    }

    private fun BusStopCreateAction.send() {
        viewModelScope.launch {
            actionsFlow.emit(this@send)
        }
    }
}

private fun BusStopEntity.trim() = copy(
    name = name.trim(),
    address = address.trim()
)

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
