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
interface UserMessageDao {

    @Transaction
    suspend fun upsert(data: UserMessageEntity): Boolean {
        return update(data) > 0 || insert(data) > 0
    }

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(data: UserMessageEntity): Long

    @Update(onConflict = OnConflictStrategy.IGNORE)
    suspend fun update(data: UserMessageEntity): Int

    @Delete
    suspend fun delete(data: UserMessageEntity)

    @Query("SELECT * FROM user_messages WHERE id_user_message = :id")
    fun select(id: Int): Flow<UserMessageEntity>

    @Query("SELECT * FROM user_messages ORDER BY id_user_message ASC")
    fun selectAll(): Flow<List<UserMessageEntity>>

    @Query("SELECT * FROM user_messages WHERE fk_user = :userId ORDER BY id_user_message ASC")
    fun selectByUser(userId: Int): Flow<List<UserMessageEntity>>

    @Query("SELECT * FROM user_messages WHERE fk_message = :messageId ORDER BY id_user_message ASC")
    fun selectByMessage(messageId: Int): Flow<List<UserMessageEntity>>

    @Query("SELECT * FROM user_messages WHERE priority = 1 ORDER BY id_user_message ASC")
    fun selectPriority(): Flow<List<UserMessageEntity>>

    @Query("SELECT * FROM user_messages WHERE status = :status ORDER BY id_user_message ASC")
    fun selectByStatus(status: String): Flow<List<UserMessageEntity>>
}
