package org.group1.transport.db;

import androidx.room.Entity;
import androidx.room.ForeignKey;

@Entity(
        tableName = "busstop_crossref",
        primaryKeys = ["stopId", "nearId"],
        foreignKeys = [
                ForeignKey(
                        entity = BusStopEntity::class,
                        parentColumns = ["id"],
                        childColumns = ["nearId"],
                        onDelete = ForeignKey.CASCADE
                ),
                ForeignKey(
                        entity = BusStopEntity::class,
                        parentColumns = ["id"],
                        childColumns = ["nearId"],
                        onDelete = ForeignKey.CASCADE
                )
        ]
)
data class BusStopCrossRef(
        val stopId: Int,
        val nearId: Int
)
