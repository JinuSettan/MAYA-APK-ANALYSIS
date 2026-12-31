package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.database.ConversationEntity
import com.example.core.database.CubeXDatabase
import com.example.core.database.MessageEntity
import com.example.core.inference.ActivityLogCodec
import com.example.core.inference.ActivityTimelineEntry
import com.example.core.inference.AiActivityStage
import com.example.core.inference.AiModelSpec
import com.example.core.inference.InferenceChunk
import com.example.core.inference.InferenceEngineRouter
import com.example.core.inference.InferenceMessage
import com.example.core.inference.InferenceRequest
import com.example.core.inference.ModelRegistry
import com.example.core.inference.PreviewStreamSimulator
import com.example.core.preferences.CubeXSettings
import com.example.core.preferences.SettingsDataStore
import com.example.data.repository.ConversationRepository
import com.example.ui.components.CubeLoaderState
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.AppearanceMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class StagedAttachment(
    val uriString: String,
    val label: String,
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class CubeXViewModel(application: Application) : AndroidViewModel(application) {

    private val database = CubeXDatabase.getInstance(application)
    private val repository = ConversationRepository(database.chatDao())
    private val settingsStore = SettingsDataStore(application)
    private val engineRouter = InferenceEngineRouter()
    private val previewSimulator = PreviewStreamSimulator()

    private val _activeConversationId = MutableStateFlow<String?>(null)
    val activeConversationId: StateFlow<String?> = _activeConversationId.asStateFlow()

    private val _composerText = MutableStateFlow("")
    val composerText: StateFlow<String> = _composerText.asStateFlow()

    private val _stagedAttachment = MutableStateFlow<StagedAttachment?>(null)
    val stagedAttachment: StateFlow<StagedAttachment?> = _stagedAttachment.asStateFlow()

    private val _isStreaming = MutableStateFlow(false)
    val isStreaming: StateFlow<Boolean> = _isStreaming.asStateFlow()

    private val _cubeState = MutableStateFlow(CubeLoaderState.IDLE)
    val cubeState: StateFlow<CubeLoaderState> = _cubeState.asStateFlow()

    private val _ephemeralMessages = MutableStateFlow<List<MessageEntity>>(emptyList())

    private val _historySearchQuery = MutableStateFlow("")
    val historySearchQuery: StateFlow<String> = _historySearchQuery.asStateFlow()

    private val _toastEvent = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastEvent: SharedFlow<String> = _toastEvent.asSharedFlow()

    private var activeStreamJob: Job? = null

    val settings: StateFlow<CubeXSettings> = settingsStore.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CubeXSettings(),
    )

    val models: List<AiModelSpec> = ModelRegistry.catalog

    val selectedModel: StateFlow<AiModelSpec> = settings
        .combine(_activeConversationId) { s, _ -> ModelRegistry.findById(s.selectedModelId) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ModelRegistry.catalog.first(),
        )

    val conversations: StateFlow<List<ConversationEntity>> = repository.observeConversations()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val filteredConversations: StateFlow<List<ConversationEntity>> =
        combine(conversations, _historySearchQuery) { list, query ->
            val q = query.trim().lowercase()
            if (q.isEmpty()) list
            else list.filter {
                it.title.lowercase().contains(q) || it.lastMessagePreview.lowercase().contains(q)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val activeMessages: StateFlow<List<MessageEntity>> =
        combine(
            _activeConversationId.flatMapLatest { id ->
                if (id == null) flowOf(emptyList()) else repository.observeMessages(id)
            },
            _ephemeralMessages,
            settings,
        ) { persisted, ephemeral, s ->
            if (s.saveHistoryLocally || _activeConversationId.value != null) {
                if (persisted.isNotEmpty()) persisted else ephemeral
            } else {
                ephemeral
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    fun updateComposerText(text: String) {
        _composerText.value = text
    }

    fun stageAttachment(uriString: String, label: String) {
        _stagedAttachment.value = StagedAttachment(uriString, label)
    }

    fun clearAttachment() {
        _stagedAttachment.value = null
    }

    fun updateHistorySearch(query: String) {
        _historySearchQuery.value = query
    }

    fun startNewChat() {
        stopStreaming()
        _activeConversationId.value = null
        _ephemeralMessages.value = emptyList()
        _stagedAttachment.value = null
        _cubeState.value = CubeLoaderState.IDLE
    }

    fun openConversation(conversationId: String) {
        stopStreaming()
        _ephemeralMessages.value = emptyList()
        _activeConversationId.value = conversationId
        _cubeState.value = CubeLoaderState.IDLE
    }

    fun selectModel(modelId: String) {
        viewModelScope.launch {
            settingsStore.update { it.copy(selectedModelId = modelId) }
            val spec = ModelRegistry.findById(modelId)
            _toastEvent.tryEmit("Selected ${spec.shortName} (${spec.status.badgeLabel})")
        }
    }

    fun sendPrompt(overridePrompt: String? = null) {
        val rawText = (overridePrompt ?: _composerText.value).trim()
        val attachment = _stagedAttachment.value
        if (rawText.isEmpty() && attachment == null) return
        if (_isStreaming.value) return

        val promptText = rawText.ifEmpty { "Inspect attached item: ${attachment?.label}" }
        _composerText.value = ""
        _stagedAttachment.value = null

        val currentSettings = settings.value
        val activeModel = ModelRegistry.findById(currentSettings.selectedModelId)

        activeStreamJob = viewModelScope.launch {
            _isStreaming.value = true
            _cubeState.value = CubeLoaderState.GENERATING

            val shouldPersist = currentSettings.saveHistoryLocally
            val convId = if (shouldPersist) {
                _activeConversationId.value ?: repository.createConversation(
                    firstPrompt = promptText,
                    modelId = activeModel.id,
                ).id.also { _activeConversationId.value = it }
            } else {
                _activeConversationId.value ?: "ephemeral-${UUID.randomUUID()}".also {
                    _activeConversationId.value = it
                }
            }

            val userMessage = MessageEntity(
                id = UUID.randomUUID().toString(),
                conversationId = convId,
                role = "user",
                content = promptText,
                modelId = activeModel.id,
                modelLabel = activeModel.shortName,
                isSimulatedPreview = false,
                attachmentUri = attachment?.uriString,
                attachmentLabel = attachment?.label,
                status = "complete",
                createdAt = System.currentTimeMillis(),
            )

            val assistantMessageId = UUID.randomUUID().toString()
            val generationStart = System.currentTimeMillis()
            val activityLog = mutableListOf(
                ActivityTimelineEntry(
                    stage = AiActivityStage.THINKING,
                    detail = "Loading context for ${activeModel.shortName}",
                    elapsedMs = 0L,
                ),
            )

            val placeholderAssistant = MessageEntity(
                id = assistantMessageId,
                conversationId = convId,
                role = "assistant",
                content = "",
                modelId = activeModel.id,
                modelLabel = activeModel.shortName,
                isSimulatedPreview = currentSettings.previewSimulatorEnabled,
                status = "streaming",
                activityLogJson = ActivityLogCodec.encode(activityLog),
                createdAt = System.currentTimeMillis() + 1L,
            )

            if (shouldPersist) {
                repository.insertMessage(userMessage)
                repository.insertMessage(placeholderAssistant)
            } else {
                _ephemeralMessages.value = _ephemeralMessages.value + userMessage + placeholderAssistant
            }

            val historyMessages = if (shouldPersist) {
                repository.getMessagesOnce(convId)
                    .filter { it.id != assistantMessageId }
                    .map { InferenceMessage(it.role, it.content) }
            } else {
                _ephemeralMessages.value
                    .filter { it.id != assistantMessageId }
                    .map { InferenceMessage(it.role, it.content) }
            }

            val request = InferenceRequest(
                model = activeModel,
                messages = historyMessages,
                systemPrompt = currentSettings.systemPrompt,
                temperature = currentSettings.temperature,
                maxTokens = currentSettings.maxTokens,
                contextWindow = currentSettings.contextWindow,
                attachmentLabel = attachment?.label,
            )

            val chunkFlow = if (currentSettings.previewSimulatorEnabled) {
                previewSimulator.streamPreview(request, speedMultiplier = currentSettings.streamingSpeed)
            } else {
                engineRouter.engineFor(activeModel.engineType).streamCompletion(request)
            }

            val accumulated = StringBuilder()
            var lastDbFlush = 0L
            var writingRecorded = false

            suspend fun persistSnapshot(status: String, tokenEst: Int, latency: Long?, summary: Boolean) {
                val encodedLog = ActivityLogCodec.encode(activityLog)
                if (shouldPersist) {
                    repository.updateMessageStream(
                        conversationId = convId,
                        messageId = assistantMessageId,
                        content = accumulated.toString(),
                        status = status,
                        tokenEstimate = tokenEst,
                        latencyMs = latency,
                        activityLogJson = encodedLog,
                        persistSummary = summary,
                    )
                } else {
                    updateEphemeralMessage(assistantMessageId) {
                        it.copy(
                            content = accumulated.toString(),
                            status = status,
                            tokenEstimate = tokenEst,
                            latencyMs = latency,
                            activityLogJson = encodedLog,
                        )
                    }
                }
            }

            try {
                chunkFlow.collect { chunk ->
                    val elapsed = System.currentTimeMillis() - generationStart
                    when (chunk) {
                        is InferenceChunk.StatusNote -> {
                            activityLog.add(
                                ActivityTimelineEntry(
                                    stage = chunk.stage,
                                    detail = chunk.detail,
                                    elapsedMs = elapsed,
                                ),
                            )
                            persistSnapshot("streaming", 0, null, summary = false)
                        }

                        is InferenceChunk.Searching -> {
                            // Strictly record real search sources emitted by a live backend adapter
                            if (chunk.sources.isNotEmpty()) {
                                activityLog.add(
                                    ActivityTimelineEntry(
                                        stage = AiActivityStage.SEARCHING,
                                        detail = "${chunk.sources.size} source${if (chunk.sources.size == 1) "" else "s"} accessed",
                                        sources = chunk.sources,
                                        elapsedMs = elapsed,
                                    ),
                                )
                                persistSnapshot("streaming", 0, null, summary = false)
                            }
                        }

                        is InferenceChunk.Token -> {
                            _cubeState.value = CubeLoaderState.GENERATING
                            if (!writingRecorded) {
                                writingRecorded = true
                                activityLog.add(
                                    ActivityTimelineEntry(
                                        stage = AiActivityStage.WRITING,
                                        detail = if (currentSettings.previewSimulatorEnabled) {
                                            "Streaming preview response"
                                        } else {
                                            "Streaming live tokens"
                                        },
                                        elapsedMs = elapsed,
                                    ),
                                )
                            }
                            accumulated.append(chunk.delta)
                            val now = System.currentTimeMillis()
                            if (shouldPersist) {
                                if (now - lastDbFlush >= 65L) {
                                    lastDbFlush = now
                                    persistSnapshot("streaming", chunk.estimatedTokens, null, summary = false)
                                }
                            } else {
                                persistSnapshot("streaming", chunk.estimatedTokens, null, summary = false)
                            }
                        }

                        is InferenceChunk.Completed -> {
                            activityLog.add(
                                ActivityTimelineEntry(
                                    stage = AiActivityStage.COMPLETED,
                                    detail = "${chunk.totalTokens} tokens",
                                    elapsedMs = elapsed,
                                ),
                            )
                            persistSnapshot("complete", chunk.totalTokens, chunk.latencyMs, summary = true)
                            _cubeState.value = CubeLoaderState.COMPLETED
                        }

                        is InferenceChunk.Unavailable -> {
                            val notice = "**${chunk.modelName}** is not connected.\n\n" +
                                "${chunk.reason}\n\n" +
                                "Implement `${chunk.interfaceContract}` or enable **Preview Stream** in Model Manager to preview streaming UI animations."
                            accumulated.clear()
                            accumulated.append(notice)
                            activityLog.add(
                                ActivityTimelineEntry(
                                    stage = AiActivityStage.ERROR,
                                    detail = "Engine disconnected",
                                    elapsedMs = elapsed,
                                ),
                            )
                            persistSnapshot("error", 0, 0L, summary = true)
                            _cubeState.value = CubeLoaderState.ERROR
                        }
                    }
                }
            } catch (e: CancellationException) {
                activityLog.add(
                    ActivityTimelineEntry(
                        stage = AiActivityStage.ERROR,
                        detail = "Cancelled",
                        elapsedMs = System.currentTimeMillis() - generationStart,
                    ),
                )
                runCatching { persistSnapshot("stopped", 0, null, summary = true) }
                _cubeState.value = CubeLoaderState.ERROR
                throw e
            } catch (e: Exception) {
                activityLog.add(
                    ActivityTimelineEntry(
                        stage = AiActivityStage.ERROR,
                        detail = e.message ?: "Generation failed",
                        elapsedMs = System.currentTimeMillis() - generationStart,
                    ),
                )
                runCatching { persistSnapshot("error", 0, null, summary = true) }
                _cubeState.value = CubeLoaderState.ERROR
            } finally {
                _isStreaming.value = false
                if (_cubeState.value == CubeLoaderState.GENERATING) {
                    _cubeState.value = CubeLoaderState.IDLE
                }
            }
        }
    }

    fun stopStreaming() {
        val wasStreaming = _isStreaming.value
        activeStreamJob?.cancel()
        activeStreamJob = null
        if (wasStreaming) {
            _isStreaming.value = false
            _cubeState.value = CubeLoaderState.ERROR
        }
    }

    fun regenerateLastResponse(message: MessageEntity) {
        if (_isStreaming.value) return
        val messages = activeMessages.value
        val index = messages.indexOfFirst { it.id == message.id }
        if (index <= 0) return
        val previousUser = messages.subList(0, index).lastOrNull { it.role == "user" } ?: return
        sendPrompt(previousUser.content)
    }

    fun renameConversation(id: String, newTitle: String) {
        viewModelScope.launch {
            repository.renameConversation(id, newTitle)
            _toastEvent.tryEmit("Conversation renamed")
        }
    }

    fun togglePin(conversation: ConversationEntity) {
        viewModelScope.launch {
            repository.togglePin(conversation.id, conversation.isPinned)
        }
    }

    fun deleteConversation(id: String) {
        viewModelScope.launch {
            repository.deleteConversation(id)
            if (_activeConversationId.value == id) {
                startNewChat()
            }
            _toastEvent.tryEmit("Conversation deleted")
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearAllConversations()
            startNewChat()
            _toastEvent.tryEmit("All local conversations cleared")
        }
    }

    fun notifyMessage(text: String) {
        _toastEvent.tryEmit(text)
    }

    // Settings mutations
    fun updateSettings(transform: (CubeXSettings) -> CubeXSettings) {
        viewModelScope.launch { settingsStore.update(transform) }
    }

    fun setAppearanceMode(mode: AppearanceMode) {
        updateSettings { it.copy(appearanceMode = mode) }
    }

    fun setAccentPreset(accent: AccentPreset) {
        updateSettings { it.copy(accentPreset = accent) }
    }

    fun resetSettingsDefaults() {
        viewModelScope.launch {
            settingsStore.resetDefaults()
            _toastEvent.tryEmit("Defaults restored")
        }
    }

    private fun updateEphemeralMessage(id: String, transform: (MessageEntity) -> MessageEntity) {
        _ephemeralMessages.value = _ephemeralMessages.value.map {
            if (it.id == id) transform(it) else it
        }
    }
}
