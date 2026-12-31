package com.example.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {

    @Query(
        "SELECT * FROM conversations ORDER BY isPinned DESC, updatedAt DESC"
    )
    fun observeConversations(): Flow<List<ConversationEntity>>

    @Query("SELECT * FROM conversations WHERE id = :conversationId LIMIT 1")
    suspend fun getConversation(conversationId: String): ConversationEntity?

    @Query(
        "SELECT * FROM messages WHERE conversationId = :conversationId ORDER BY createdAt ASC"
    )
    fun observeMessages(conversationId: String): Flow<List<MessageEntity>>

    @Query(
        "SELECT * FROM messages WHERE conversationId = :conversationId ORDER BY createdAt ASC"
    )
    suspend fun getMessagesOnce(conversationId: String): List<MessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConversation(conversation: ConversationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMessage(message: MessageEntity)

    @Query("UPDATE messages SET content = :content, status = :status, tokenEstimate = :tokenEstimate, latencyMs = :latencyMs, activityLogJson = :activityLogJson WHERE id = :messageId")
    suspend fun updateMessageStream(
        messageId: String,
        content: String,
        status: String,
        tokenEstimate: Int,
        latencyMs: Long?,
        activityLogJson: String,
    )

    @Query(
        "UPDATE conversations SET title = :title, updatedAt = :updatedAt WHERE id = :conversationId"
    )
    suspend fun renameConversation(conversationId: String, title: String, updatedAt: Long)

    @Query(
        "UPDATE conversations SET isPinned = :isPinned WHERE id = :conversationId"
    )
    suspend fun setPinned(conversationId: String, isPinned: Boolean)

    @Query(
        "UPDATE conversations SET lastMessagePreview = :preview, messageCount = :count, updatedAt = :updatedAt WHERE id = :conversationId"
    )
    suspend fun updateConversationSummary(
        conversationId: String,
        preview: String,
        count: Int,
        updatedAt: Long,
    )

    @Query("DELETE FROM conversations WHERE id = :conversationId")
    suspend fun deleteConversation(conversationId: String)

    @Query("DELETE FROM conversations")
    suspend fun deleteAllConversations()

    @Query("DELETE FROM messages WHERE id = :messageId")
    suspend fun deleteMessage(messageId: String)
}
