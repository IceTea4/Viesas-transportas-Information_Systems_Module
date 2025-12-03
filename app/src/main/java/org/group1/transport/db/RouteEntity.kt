package org.group1.transport.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "routes")
data class RouteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val start: String,
    val end: String,
    val totalDuration: Long,
    val totalDistance: Double
)
