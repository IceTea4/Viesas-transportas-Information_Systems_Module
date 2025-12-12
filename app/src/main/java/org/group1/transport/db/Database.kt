package org.group1.transport.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    version = 11, // Incremented the version number
    entities = [
        BusStopEntity::class,
        RouteEntity::class,
        UserEntity::class,
        TripEntity::class,
        TicketEntity::class,
        VehicleEntity::class,
        MessageEntity::class,
        UserMessageEntity::class,
        BusStopCrossRef::class,
        RouteBusStopEntity::class
    ],
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase: RoomDatabase() {
    abstract fun busstops(): BusStopDao
    abstract fun routes(): RouteDao
    abstract fun users(): UserDao
    abstract fun trips(): TripDao
    abstract fun tickets(): TicketDao
    abstract fun vehicles(): VehicleDao
    abstract fun messages(): MessageDao
    abstract fun userMessages(): UserMessageDao
    abstract fun routebusstops(): RouteBusStopDao
}
