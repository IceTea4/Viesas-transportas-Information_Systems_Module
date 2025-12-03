package org.group1.transport.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val surname: String,
    val email: String,
    val password: String,
    val username: String,
    val city: String,
    val address: String,
    val notifications: Boolean,
    val isBlocked: Boolean,
    val role: Role
)
