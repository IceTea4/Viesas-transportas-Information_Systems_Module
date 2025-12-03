package org.group1.transport.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.time.LocalTime
import java.util.Date

@Entity(
    tableName = "tickets",
    foreignKeys = [
        ForeignKey(
            entity = TripEntity::class,
            parentColumns = ["id"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = BusStopEntity::class,
            parentColumns = ["id"],
            childColumns = ["busStopId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class TicketEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val activationTime: LocalTime,
    val activationDate: Date,
    val price: Double,
    val expiryDate: Date,
    val status: Status,
    val tripId: Int,
    val busStopId: Int,
    val userId: Int
)
