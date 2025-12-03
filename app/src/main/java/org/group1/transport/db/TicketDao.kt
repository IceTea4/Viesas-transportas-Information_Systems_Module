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
interface TicketDao {

    @Transaction
    suspend fun upsert(data: TicketEntity): Boolean {
        return update(data) > 0 || insert(data) > 0
    }

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(data: TicketEntity): Long

    @Update(onConflict = OnConflictStrategy.IGNORE)
    suspend fun update(data: TicketEntity): Int

    @Delete
    suspend fun delete(data: TicketEntity)

    @Query("SELECT * FROM tickets WHERE id = :id")
    fun select(id: Int): Flow<TicketEntity>

    @Query("SELECT * FROM tickets ORDER BY activationDate DESC")
    fun selectAll(): Flow<List<TicketEntity>>

    @Query("SELECT * FROM tickets WHERE userId = :userId ORDER BY activationDate DESC")
    fun getTicketsForUser(userId: Int): Flow<List<TicketEntity>>
}
