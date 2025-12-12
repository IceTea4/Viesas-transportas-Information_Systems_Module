package org.group1.transport.db

import androidx.room.Embedded
import androidx.room.Relation

data class BusStopWithNearest(
    @Embedded var busStop: BusStopEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = androidx.room.Junction(
            value = BusStopCrossRef::class,
            parentColumn = "stopId",
            entityColumn = "nearId"
        )
    )
    val nearestStops: List<BusStopEntity>
)
