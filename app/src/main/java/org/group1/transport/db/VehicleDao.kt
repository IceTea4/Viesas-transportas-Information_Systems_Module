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
interface VehicleDao {

    @Transaction
    suspend fun upsert(data: VehicleEntity): Boolean {
        return update(data) > 0 || insert(data) > 0
    }

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(data: VehicleEntity): Long

    @Update(onConflict = OnConflictStrategy.IGNORE)
    suspend fun update(data: VehicleEntity): Int

    @Delete
    suspend fun delete(data: VehicleEntity)

    @Query("SELECT * FROM vehicles WHERE id = :id")
    fun select(id: Int): Flow<VehicleEntity>

    @Query("SELECT * FROM vehicles WHERE number = :number")
    suspend fun getByNumber(number: String): VehicleEntity?

    @Query("SELECT * FROM vehicles ORDER BY id DESC")
    fun selectAll(): Flow<List<VehicleEntity>>
}
