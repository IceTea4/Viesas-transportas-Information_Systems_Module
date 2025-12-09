package org.group1.transport.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "user_messages",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["fk_user"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MessageEntity::class,
            parentColumns = ["id_message"],
            childColumns = ["fk_message"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class UserMessageEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_user_message")
    val id: Int = 0,

    @ColumnInfo(name = "status")
    val status: String,

    @ColumnInfo(name = "priority")
    val priority: Boolean,

    @ColumnInfo(name = "fk_user", index = true)
    val fkUser: Int,

    @ColumnInfo(name = "fk_message", index = true)
    val fkMessage: Int
)

