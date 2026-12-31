package com.example.core.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val modelId: String,
    val lastMessagePreview: String = "",
    val messageCount: Int = 0,
    val isPinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "messages",
    foreignKeys = [
        ForeignKey(
            entity = ConversationEntity::class,
            parentColumns = ["id"],
            childColumns = ["conversationId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["conversationId"])],
)
data class MessageEntity(
    @PrimaryKey val id: String,
    val conversationId: String,
    val role: String, // "user", "assistant", "system"
    val content: String,
    val modelId: String,
    val modelLabel: String,
    val isSimulatedPreview: Boolean = true,
    val attachmentUri: String? = null,
    val attachmentLabel: String? = null,
    val status: String = "complete", // "streaming", "complete", "stopped", "error"
    val latencyMs: Long? = null,
    val tokenEstimate: Int = 0,
    val activityLogJson: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)
