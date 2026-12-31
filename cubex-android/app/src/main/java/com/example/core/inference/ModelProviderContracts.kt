package com.example.core.inference

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

enum class AiEngineType(val displayName: String) {
    LOCAL_GGUF("Local GGUF Runtime"),
    FANG_ENGINE("FANG Engine"),
    EXTERNAL_API("External Provider API"),
}

enum class ConnectionStatus(val badgeLabel: String) {
    NOT_CONNECTED("Not Connected"),
    INTEGRATION_PLACEHOLDER("Placeholder"),
    COMING_SOON("Roadmap"),
    CONNECTED("Connected"),
}

data class AiModelSpec(
    val id: String,
    val name: String,
    val shortName: String,
    val provider: String,
    val engineType: AiEngineType,
    val status: ConnectionStatus,
    val parameterCount: String,
    val quantization: String,
    val contextWindow: Int,
    val estimatedMemoryMb: Int,
    val summary: String,
    val runtimeInterfaceName: String,
    val integrationNotes: String,
    val capabilities: List<String>,
    val requiresApiKey: Boolean = false,
)

data class InferenceMessage(
    val role: String,
    val content: String,
)

data class InferenceRequest(
    val model: AiModelSpec,
    val messages: List<InferenceMessage>,
    val systemPrompt: String,
    val temperature: Float = 0.7f,
    val maxTokens: Int = 1024,
    val contextWindow: Int = 4096,
    val attachmentLabel: String? = null,
)

sealed interface InferenceChunk {
    data class StatusNote(val stage: AiActivityStage, val detail: String? = null) : InferenceChunk
    data class Searching(val sources: List<SearchSource>) : InferenceChunk
    data class Token(val delta: String, val estimatedTokens: Int) : InferenceChunk
    data class Completed(
        val totalTokens: Int,
        val latencyMs: Long,
        val isSimulatedPreview: Boolean,
    ) : InferenceChunk
    data class Unavailable(
        val modelName: String,
        val reason: String,
        val interfaceContract: String,
    ) : InferenceChunk
}

/**
 * Core inference boundary separating Jetpack Compose UI from model execution engines.
 * Implement this interface for llama.cpp/GGUF, FANG Engine, or external streaming APIs.
 */
interface InferenceEngine {
    val engineType: AiEngineType
    val status: StateFlow<ConnectionStatus>

    suspend fun loadModel(spec: AiModelSpec): Result<Unit>
    fun streamCompletion(request: InferenceRequest): Flow<InferenceChunk>
    suspend fun unload()
}

/**
 * Clean contract for future native JNI / llama.cpp GGUF inference binding.
 */
interface LocalGgufRuntimeBridge {
    suspend fun probeHardwareAcceleration(): List<String>
    suspend fun verifyModelFile(path: String): Boolean
    suspend fun loadGgufWeights(path: String, contextSize: Int, threads: Int): Result<Unit>
    fun streamTokens(prompt: String, temperature: Float, maxTokens: Int): Flow<String>
    suspend fun release()
}

/**
 * Clean contract for CubeX Labs FANG Engine execution runtime.
 */
interface FangEngineBridge {
    suspend fun initializeRuntime(targetTier: String): Result<Unit>
    fun executeStream(payloadJson: String): Flow<String>
    suspend fun shutdown()
}

/**
 * Clean contract for future user-supplied external API providers.
 * Keys must never be hardcoded in source; inject securely via runtime configuration or Secrets.
 */
interface ExternalProviderClient {
    val providerId: String
    val endpointConfigured: Boolean
    fun streamChatCompletion(request: InferenceRequest): Flow<InferenceChunk>
}

object ModelRegistry {
    val catalog: List<AiModelSpec> = listOf(
        AiModelSpec(
            id = "cubex-nano-0.5b-gguf",
            name = "CubeX Nano 1.0 — 0.5B GGUF",
            shortName = "CubeX Nano 0.5B",
            provider = "CubeX Labs Inc.",
            engineType = AiEngineType.LOCAL_GGUF,
            status = ConnectionStatus.INTEGRATION_PLACEHOLDER,
            parameterCount = "0.5B",
            quantization = "Q4_K_M GGUF",
            contextWindow = 4096,
            estimatedMemoryMb = 420,
            summary = "Ultra-compact on-device foundation model interface designed for private, offline mobile reasoning via llama.cpp / JNI.",
            runtimeInterfaceName = "LocalGgufRuntimeBridge",
            integrationNotes = "Weights are not bundled in this build. Attach a quantized .gguf binary and implement LocalGgufRuntimeBridge to activate live on-device inference.",
            capabilities = listOf("On-Device Interface", "Streaming Contract", "Low RAM Target"),
        ),
        AiModelSpec(
            id = "fang-engine-core",
            name = "FANG Engine",
            shortName = "FANG Engine",
            provider = "CubeX Labs Inc.",
            engineType = AiEngineType.FANG_ENGINE,
            status = ConnectionStatus.COMING_SOON,
            parameterCount = "Modular",
            quantization = "Hybrid FP16 / INT4",
            contextWindow = 16384,
            estimatedMemoryMb = 1280,
            summary = "Next-generation high-throughput execution engine slot engineered for speculative decoding and adaptive NPU routing.",
            runtimeInterfaceName = "FangEngineBridge",
            integrationNotes = "FANG Engine SDK is not linked in this workspace. Implement FangEngineBridge once the native runtime artifact is available.",
            capabilities = listOf("NPU Dispatch Slot", "Speculative Decode", "Structured Streams"),
        ),
        AiModelSpec(
            id = "external-ai-providers",
            name = "External AI Providers",
            shortName = "External API",
            provider = "BYO Endpoint / OpenAI-Compatible",
            engineType = AiEngineType.EXTERNAL_API,
            status = ConnectionStatus.NOT_CONNECTED,
            parameterCount = "Cloud",
            quantization = "Remote API",
            contextWindow = 128000,
            estimatedMemoryMb = 0,
            summary = "Provider-agnostic streaming REST/SSE adapter slot for connecting your own OpenAI-compatible, Anthropic, or self-hosted endpoints.",
            runtimeInterfaceName = "ExternalProviderClient",
            integrationNotes = "Zero API keys are hardcoded or bundled. Configure an endpoint and secure runtime credential provider before enabling live calls.",
            capabilities = listOf("SSE Streaming Slot", "BYO Endpoint", "Zero Hardcoded Keys"),
            requiresApiKey = true,
        ),
    )

    fun findById(id: String): AiModelSpec {
        return catalog.firstOrNull { it.id == id } ?: catalog.first()
    }
}
