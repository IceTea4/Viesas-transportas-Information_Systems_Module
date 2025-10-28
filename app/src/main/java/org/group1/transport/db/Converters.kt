package org.group1.transport.db

import androidx.room.TypeConverter

class Converters {

    @TypeConverter
    fun toItems(raw: String): List<String> = raw.takeIf { raw.isNotEmpty() }
        ?.split(",")
        ?: emptyList()

    @TypeConverter
    fun toString(items: List<String>): String = items.joinToString(",")
}
