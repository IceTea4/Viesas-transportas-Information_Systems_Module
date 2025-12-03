package org.group1.transport.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BusStopDao {

    @Transaction
    suspend fun upsert(data: BusStopEntity): Boolean {
        return update(data) > 0 || insert(data) > 0
    }

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(data: BusStopEntity): Long

    @Update(onConflict = OnConflictStrategy.IGNORE)
    suspend fun update(data: BusStopEntity): Int

    @Delete
    suspend fun delete(data: BusStopEntity)

    @Query("SELECT * FROM busstop WHERE id=:id")
    fun select(id: Int): Flow<BusStopEntity>

    @Query("SELECT * FROM busstop ORDER BY name ASC")
    fun selectAll(): Flow<List<BusStopEntity>>
}
