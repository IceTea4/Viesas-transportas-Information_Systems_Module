package org.group1.transport.db

import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.Database

@Database(
    version = 1,
    entities = [
        BusStopEntity::class
    ],
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase: RoomDatabase() {
    abstract fun busstops(): BusStopDao
}
