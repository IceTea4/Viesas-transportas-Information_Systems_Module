package org.group1.transport.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import org.group1.transport.lang.otherwise
import org.group1.transport.lang.then

@Dao
interface BusStopDao {

    @Transaction
    suspend fun upsert(data: BusStopEntity): Int {
        return if (update(data) > 0) data.id else insert(data).toInt()
    }

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun upsertAll(data: List<BusStopCrossRef>)

    @Transaction
    suspend fun upsert(data: BusStopWithNearest): Boolean {
        val id = upsert(data.busStop)
        if (id <= 0) return false
        deleteNearest(id)
        upsertAll(data.nearestStops.flatMap {
            listOf(
                BusStopCrossRef(stopId = id, nearId = it.id),
                BusStopCrossRef(nearId = id, stopId = it.id)
            )
        })
        return true
    }

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(data: BusStopEntity): Long

    @Update(onConflict = OnConflictStrategy.IGNORE)
    suspend fun update(data: BusStopEntity): Int

    @Delete
    suspend fun delete(data: BusStopEntity)

    @Query("DELETE FROM busstop_crossref WHERE stopId=:id OR nearId=:id")
    suspend fun deleteNearest(id: Int)

    @Query("SELECT * FROM busstop WHERE id=:id")
    fun select(id: Int): Flow<BusStopWithNearest>

    @Query("SELECT * FROM busstop WHERE name=:name")
    fun select(name: String): Flow<BusStopEntity>

    @Query("SELECT * FROM busstop ORDER BY name ASC")
    fun selectAll(): Flow<List<BusStopEntity>>

    @Query("""
        SELECT * FROM busstop 
        WHERE id IN (
            SELECT nearId FROM busstop_crossref WHERE stopId = :stopId
        )
    """)
    suspend fun getNearbyStops(stopId: Int): List<BusStopEntity>
}
