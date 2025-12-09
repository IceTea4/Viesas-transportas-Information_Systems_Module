package org.group1.transport.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.time.LocalTime
import java.util.Date

@Entity(
    tableName = "messages",
    foreignKeys = [
        ForeignKey(
            entity = TripEntity::class,
            parentColumns = ["id"],
            childColumns = ["fk_trip"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = RouteEntity::class,
            parentColumns = ["id"],
            childColumns = ["fk_route"],
            onDelete = ForeignKey.SET_NULL
        )
    ]
)
data class MessageEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_message")
    val id: Int = 0,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "content")
    val content: String,

    @ColumnInfo(name = "date_until_event")
    val dateUntilEvent: Date? = null,

    @ColumnInfo(name = "event_time")
    val eventTime: LocalTime? = null,

    @ColumnInfo(name = "message_type")
    val messageType: MessageType,

    @ColumnInfo(name = "fk_trip", index = true)
    val fkTrip: Int? = null,

    @ColumnInfo(name = "fk_route", index = true)
    val fkRoute: Int? = null
)

