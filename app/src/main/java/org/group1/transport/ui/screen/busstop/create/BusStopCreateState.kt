package org.group1.transport.ui.screen.busstop.create

import org.group1.transport.db.BusStopEntity

data class BusStopCreateState(
    val busstop: BusStopEntity,
    val item: String = "",
    val nameError: Boolean = false,
    val itemError: Boolean = false
)
