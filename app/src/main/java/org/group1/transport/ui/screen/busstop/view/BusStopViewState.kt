package org.group1.transport.ui.screen.busstop.view

import org.group1.transport.db.BusStopWithNearest

data class BusStopViewState(
    val busStopWithNearest: BusStopWithNearest,
) {
    val nearestStops
        get() = busStopWithNearest.nearestStops
    val busstop
        get() = busStopWithNearest.busStop
}
