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
import org.group1.transport.lang.then
import java.util.UUID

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

    fun save() {
        viewModelScope.launch {
            if (!validateName()) {
                return@launch
            }

            stateValue = stateValue.copy(
                busstop = stateValue.busstop.trim()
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

    suspend fun validateName(): Boolean {
        val newname = stateValue.busstop.name.trim().lowercase()

        if (newname.isBlank()) {
            stateValue = stateValue.copy(
                busstop = stateValue.busstop.copy(name = ""),
                nameError = true
            )
            return false
        }

        val busStops = withContext(Dispatchers.IO) {
            dao.selectAll().first()
        }

        val isDuplicate = busStops.any { it.name.trim().lowercase() == newname }

        if (isDuplicate) {
            stateValue = stateValue.copy(nameError = true)
            return false
        }

        return true
    }

    fun setName(value: String) {
        stateValue = stateValue.copy(
            busstop = stateValue.busstop.copy(name = value),
            nameError = false
        )
    }

    fun setItem(value: String) {
        stateValue = stateValue.copy(
            item = value,
            itemError = false
        )
    }

    fun validateItem(): Boolean {
        return (stateValue.item.trim().lowercase() in stateValue.busstop.items.map { it.lowercase() }).then {
            stateValue = stateValue.copy(
                itemError = true
            )
        }.not()
    }

    fun addItem(): Boolean {
        if (stateValue.item.isBlank()) {
            stateValue = stateValue.copy(
                item = "",
                itemError = false
            )
            return true
        }

        if (!validateItem()) {
            return false
        }

        val item = stateValue.item.trim()

        stateValue = stateValue.copy(
            busstop = stateValue.busstop.copy(
                items = listOf(item) + stateValue.busstop.items,
            ),
            item = "",
            itemError = false
        )

        BusStopCreateAction.EditItem.send()

        return false
    }

    fun deleteItem(item: String) {
        stateValue = stateValue.copy(
            busstop = stateValue.busstop.copy(
                items = stateValue.busstop.items - item,
                excluded = stateValue.busstop.excluded - item
            )
        )
    }

    fun editItem(item: String) {
        if (stateValue.item.isNotBlank()) {
            return
        }

        deleteItem(item)

        stateValue = stateValue.copy(
            item = item,
            itemError = false
        )

        BusStopCreateAction.EditItem.send()
    }

    private fun BusStopCreateAction.send() {
        viewModelScope.launch {
            actionsFlow.emit(this@send)
        }
    }
}

private fun BusStopEntity.trim() = copy(
    name = name.trim(),
)

private fun newBusStop() = BusStopEntity(
    id = UUID.randomUUID(),
    name = "",
    items = emptyList()
)
