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
interface MessageDao {

    @Transaction
    suspend fun upsert(data: MessageEntity): Boolean {
        return update(data) > 0 || insert(data) > 0
    }

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(data: MessageEntity): Long

    @Update(onConflict = OnConflictStrategy.IGNORE)
    suspend fun update(data: MessageEntity): Int

    @Delete
    suspend fun delete(data: MessageEntity)

    @Query("SELECT * FROM messages WHERE id_message = :id")
    fun select(id: Int): Flow<MessageEntity>

    @Query("SELECT * FROM messages ORDER BY id_message ASC")
    fun selectAll(): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE message_type = :messageType ORDER BY id_message ASC")
    fun selectByType(messageType: MessageType): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE fk_trip = :tripId ORDER BY id_message ASC")
    fun selectByTrip(tripId: Int): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE fk_route = :routeId ORDER BY id_message ASC")
    fun selectByRoute(routeId: Int): Flow<List<MessageEntity>>
}

