package org.group1.transport.ui.screen.busstops

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.group1.transport.db.BusStopDao
import org.group1.transport.db.BusStopEntity
import org.group1.transport.db.Role
import org.group1.transport.db.SessionManager
import org.group1.transport.db.UserDao

class BusStopsModel(
    val dao: BusStopDao,
    private val userDao: UserDao
) : ViewModel() {

    private val stateFlow = MutableStateFlow(BusStopsState())
    val state = stateFlow.asStateFlow()

    private fun setMessage(msg: String?) {
        stateValue = stateValue.copy(message = msg)
    }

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

        viewModelScope.launch {
            SessionManager.loggedInUserId.collect { id ->
                if (id == null){
                    stateValue = stateValue.copy(
                        isAdmin = false
                    )
                } else {
                    val me = userDao.select(id).first()
                    stateValue = stateValue.copy(
                        isAdmin = (me.role == Role.ADMINISTRATOR)
                    )
                }
            }
        }
    }

    fun dismissMessage() = setMessage(null)

    fun deleteBusStop(busstop: BusStopEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            if (!state.value.isAdmin) {
                setMessage("You do not have permission.")
                return@launch
            }
            dao.delete(busstop)
        }
    }

    fun setFilter(text: String) {
        stateValue = stateValue.copy(
            filter = text,
        )
    }

    fun useBusStop(busstop: BusStopEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.update(busstop)
        }
    }
}
