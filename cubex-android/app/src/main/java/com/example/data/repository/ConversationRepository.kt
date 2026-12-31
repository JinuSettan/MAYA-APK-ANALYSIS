package com.example.data.repository

import com.example.core.database.ChatDao
import com.example.core.database.ConversationEntity
import com.example.core.database.MessageEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class ConversationRepository(private val chatDao: ChatDao) {

    fun observeConversations(): Flow<List<ConversationEntity>> = chatDao.observeConversations()

    fun observeMessages(conversationId: String): Flow<List<MessageEntity>> =
        chatDao.observeMessages(conversationId)

    suspend fun getMessagesOnce(conversationId: String): List<MessageEntity> =
        chatDao.getMessagesOnce(conversationId)

    suspend fun createConversation(
        firstPrompt: String,
        modelId: String,
    ): ConversationEntity {
        val now = System.currentTimeMillis()
        val cleanTitle = firstPrompt
            .trim()
            .replace("\n", " ")
            .take(44)
            .ifBlank { "New CubeX Session" }
        val conversation = ConversationEntity(
            id = UUID.randomUUID().toString(),
            title = cleanTitle,
            modelId = modelId,
            lastMessagePreview = firstPrompt.take(96),
            messageCount = 0,
            createdAt = now,
            updatedAt = now,
        )
        chatDao.upsertConversation(conversation)
        return conversation
    }

    suspend fun insertMessage(message: MessageEntity) {
        chatDao.upsertMessage(message)
        val count = chatDao.getMessagesOnce(message.conversationId).size
        chatDao.updateConversationSummary(
            conversationId = message.conversationId,
            preview = message.content.replace("\n", " ").take(96),
            count = count,
            updatedAt = System.currentTimeMillis(),
        )
    }

    suspend fun updateMessageStream(
        conversationId: String,
        messageId: String,
        content: String,
        status: String,
        tokenEstimate: Int,
        latencyMs: Long?,
        activityLogJson: String,
        persistSummary: Boolean = false,
    ) {
        chatDao.updateMessageStream(
            messageId = messageId,
            content = content,
            status = status,
            tokenEstimate = tokenEstimate,
            latencyMs = latencyMs,
            activityLogJson = activityLogJson,
        )
        if (persistSummary) {
            val count = chatDao.getMessagesOnce(conversationId).size
            chatDao.updateConversationSummary(
                conversationId = conversationId,
                preview = content.replace("\n", " ").take(96),
                count = count,
                updatedAt = System.currentTimeMillis(),
            )
        }
    }

    suspend fun renameConversation(conversationId: String, title: String) {
        chatDao.renameConversation(
            conversationId = conversationId,
            title = title.trim().ifBlank { "CubeX Session" },
            updatedAt = System.currentTimeMillis(),
        )
    }

    suspend fun togglePin(conversationId: String, currentPinned: Boolean) {
        chatDao.setPinned(conversationId, !currentPinned)
    }

    suspend fun deleteConversation(conversationId: String) {
        chatDao.deleteConversation(conversationId)
    }

    suspend fun deleteMessage(messageId: String) {
        chatDao.deleteMessage(messageId)
    }

    suspend fun clearAllConversations() {
        chatDao.deleteAllConversations()
    }
}
