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
interface TripDao {

    @Transaction
    suspend fun upsert(data: TripEntity): Boolean {
        return update(data) > 0 || insert(data) > 0
    }

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(data: TripEntity): Long

    @Update(onConflict = OnConflictStrategy.IGNORE)
    suspend fun update(data: TripEntity): Int

    @Delete
    suspend fun delete(data: TripEntity)

    @Query("SELECT * FROM trips WHERE id = :id")
    fun select(id: Int): Flow<TripEntity>

    @Query("SELECT * FROM trips ORDER BY creationDate DESC")
    fun selectAll(): Flow<List<TripEntity>>

    @Query("SELECT * FROM trips WHERE userId = :userId ORDER BY creationDate DESC")
    fun getTripsForUser(userId: Int): Flow<List<TripEntity>>
}
