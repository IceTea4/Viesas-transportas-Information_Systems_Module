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
interface RouteDao {

    @Transaction
    suspend fun upsert(data: RouteEntity): Boolean {
        return update(data) > 0 || insert(data) > 0
    }

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(data: RouteEntity): Long

    @Update(onConflict = OnConflictStrategy.IGNORE)
    suspend fun update(data: RouteEntity): Int

    @Delete
    suspend fun delete(data: RouteEntity)

    @Query("DELETE FROM routes WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("SELECT * FROM routes WHERE id=:id")
    fun select(id: Int): Flow<RouteEntity>

    @Query("SELECT * FROM routes ORDER BY id ASC")
    fun selectAll(): Flow<List<RouteEntity>>
}
