package org.group1.transport.db
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity
    ( tableName = "routebusstop",
    foreignKeys = [
        ForeignKey(
            entity = RouteEntity::class,
            parentColumns = ["id"],
            childColumns = ["routeId"],
            onDelete = ForeignKey.CASCADE ),
        ForeignKey(
            entity = BusStopEntity::class,
            parentColumns = ["id"],
            childColumns = ["busStopId"],
            onDelete = ForeignKey.CASCADE )
        ]
    )

data class RouteBusStopEntity (
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val routeStopNumber: Int,
    val distanceToNext: Double,
    val timeToNext: Long,
    val routeId: Int,
    val busStopId: Int
)
