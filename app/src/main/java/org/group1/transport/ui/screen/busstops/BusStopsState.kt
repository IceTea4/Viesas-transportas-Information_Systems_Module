package org.group1.transport.ui.screen.busstops

import org.group1.transport.db.BusStopEntity

data class BusStopsState(
    val busstops: List<BusStopEntity> = emptyList(),
    val filter: String = "",
) {
    val filtered: List<BusStopEntity> = busstops.filter {
        it.name.contains(filter, ignoreCase = true)
    }
}
