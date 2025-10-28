package org.group1.transport.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "busstop",
    indices = [Index(value = ["name"], unique = true)]
)
data class BusStopEntity(
    @PrimaryKey
    val id: UUID,
    val name: String,
    val items: List<String>,
    val included: List<String> = emptyList(),
    val excluded: List<String> = emptyList(),
    val clicks: Int = 0
)
