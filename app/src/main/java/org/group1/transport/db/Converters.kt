package org.group1.transport.db

import androidx.room.TypeConverter
import java.time.LocalTime
import java.util.Date

class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }

    @TypeConverter
    fun fromNanos(value: Long?): LocalTime? {
        return value?.let { LocalTime.ofNanoOfDay(it) }
    }

    @TypeConverter
    fun timeToNanos(time: LocalTime?): Long? {
        return time?.toNanoOfDay()
    }

    @TypeConverter
    fun fromMessageType(value: MessageType?): String? {
        return value?.name
    }

    @TypeConverter
    fun toMessageType(value: String?): MessageType? {
        return value?.let { MessageType.valueOf(it) }
    }
}
