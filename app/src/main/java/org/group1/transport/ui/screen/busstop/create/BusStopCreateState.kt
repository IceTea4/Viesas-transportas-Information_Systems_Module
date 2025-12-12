package org.group1.transport.ui.screen.busstop.create

import org.group1.transport.db.BusStopEntity
import org.group1.transport.db.BusStopWithNearest

data class BusStopCreateState(
    val busstopWithNearest: BusStopWithNearest,
    val allStops: List<BusStopEntity> = emptyList(),
    val item: String = "",
    val nameError: Boolean = false,
    val addressError: Boolean = false,
    val latitudeError: Boolean = false,
    val longitudeError: Boolean = false
) {
    val busstop: BusStopEntity
        get() = busstopWithNearest.busStop
    val nearestStops: List<BusStopEntity>
        get() = busstopWithNearest.nearestStops
}
