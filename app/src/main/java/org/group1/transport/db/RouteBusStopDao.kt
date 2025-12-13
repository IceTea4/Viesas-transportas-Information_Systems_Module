package org.group1.transport.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RouteBusStopDao {

    // Insert a single RouteBusStopEntity
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(routeBusStop: RouteBusStopEntity): Long

    // Insert multiple RouteBusStopEntities
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(routeBusStops: List<RouteBusStopEntity>): List<Long>

    // Update a RouteBusStopEntity
    @Update
    suspend fun update(routeBusStop: RouteBusStopEntity)

    // Delete a RouteBusStopEntity
    @Delete
    suspend fun delete(routeBusStop: RouteBusStopEntity)

    // Get a RouteBusStop by its ID
    @Query("SELECT * FROM routebusstop WHERE id = :id")
    suspend fun getById(id: Int): RouteBusStopEntity?

    // Get all RouteBusStops
    @Query("SELECT * FROM routebusstop")
    suspend fun getAll(): List<RouteBusStopEntity>

    // Get all RouteBusStops for a specific route
    @Query("SELECT * FROM routebusstop WHERE routeId = :routeId ORDER BY routeStopNumber ASC")
    fun getBusStopsForRoute(routeId: Int): Flow<List<RouteBusStopEntity>>
    @Query("SELECT * FROM routebusstop")
    fun getAllBusStops(): Flow<List<RouteBusStopEntity>>

    // Get all RouteBusStops for a specific trip
    @Query("SELECT * FROM routebusstop WHERE busStopId = :busStopId")
    suspend fun getByTripId(busStopId: Int): List<RouteBusStopEntity>

    // Optional: Delete all RouteBusStops for a specific route
    @Query("DELETE FROM routebusstop WHERE routeId = :routeId")
    suspend fun deleteByRouteId(routeId: Int)
}
