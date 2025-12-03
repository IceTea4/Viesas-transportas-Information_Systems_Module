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
interface UserDao {

    @Transaction
    suspend fun upsert(data: UserEntity): Boolean {
        return update(data) > 0 || insert(data) > 0
    }

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(data: UserEntity): Long

    @Update(onConflict = OnConflictStrategy.IGNORE)
    suspend fun update(data: UserEntity): Int

    @Delete
    suspend fun delete(data: UserEntity)

    @Query("SELECT * FROM users WHERE id = :id")
    fun select(id: Int): Flow<UserEntity>

    @Query("SELECT * FROM users ORDER BY name ASC")
    fun selectAll(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE username = :username")
    fun findByUsername(username: String): Flow<UserEntity?>
}
