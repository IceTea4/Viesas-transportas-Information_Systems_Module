package org.group1.transport.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.time.LocalTime
import java.util.Date

@Entity(
    tableName = "trips",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class TripEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val startAddress: String,
    val endAddress: String,
    val creationDate: Date,
    val departureTime: LocalTime,
    val arrivalTime: LocalTime,
    val duration: Int,
    val distance: Double,
    val transferCount: Int,
    val userId: Int
)
