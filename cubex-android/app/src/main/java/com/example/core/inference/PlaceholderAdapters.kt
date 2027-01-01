package com.example.core.inference

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import java.io.File

class LocalGgufEngineAdapter(
    private val modelPath: () -> String?,
) : InferenceEngine {
    override val engineType: AiEngineType = AiEngineType.LOCAL_GGUF
    private val _status = MutableStateFlow(ConnectionStatus.NOT_CONNECTED)
    override val status: StateFlow<ConnectionStatus> = _status.asStateFlow()

    override suspend fun loadModel(spec: AiModelSpec): Result<Unit> = runCatching {
        val path = modelPath() ?: error("Install CubeX Nano before starting a chat.")
        val file = File(path)
        require(file.exists() && file.length() > 400L * 1024L * 1024L) {
            "CubeX Nano GGUF file is missing or incomplete. Install it again."
        }
        val result = withContext(Dispatchers.IO) {
            NativeLlamaRuntime.nativeLoadModel(path, 2048, 4)
        }
        check(result == "OK") { result }
        _status.value = ConnectionStatus.CONNECTED
    }.onFailure {
        _status.value = ConnectionStatus.NOT_CONNECTED
    }

    override fun streamCompletion(request: InferenceRequest): Flow<InferenceChunk> = flow {
        if (_status.value != ConnectionStatus.CONNECTED) {
            val loaded = loadModel(request.model)
            if (loaded.isFailure) {
                emit(InferenceChunk.Unavailable(
                    modelName = request.model.name,
                    reason = loaded.exceptionOrNull()?.message ?: "CubeX Nano could not be loaded.",
                    interfaceContract = "NativeLlamaRuntime",
                ))
                return@flow
            }
        }
        emit(InferenceChunk.StatusNote(AiActivityStage.PREPARING, "Preparing CubeX Nano chat context"))
        val prompt = buildString {
            append("<|im_start|>system\n")
            append(request.systemPrompt)
            append("\nYou are CubeX AI. Answer the latest user message directly.\n<|im_end|>\n")
            request.messages.takeLast(12).forEach { message ->
                val role = if (message.role == "assistant") "assistant" else "user"
                append("<|im_start|>").append(role).append('\n')
                append(message.content)
                append("\n<|im_end|>\n")
            }
            append("<|im_start|>assistant\n")
        }
        val started = System.currentTimeMillis()
        val generated = withContext(Dispatchers.IO) {
            NativeLlamaRuntime.nativeGenerate(prompt, request.temperature, request.maxTokens.coerceIn(16, 512))
        }
        if (generated.startsWith("ERROR:")) {
            emit(InferenceChunk.Unavailable(
                modelName = request.model.name,
                reason = generated.removePrefix("ERROR:").trim(),
                interfaceContract = "NativeLlamaRuntime",
            ))
            return@flow
        }
        var emitted = 0
        generated.chunked(24).forEach { piece ->
            emitted++
            emit(InferenceChunk.Token(piece, emitted))
        }
        emit(InferenceChunk.Completed(
            totalTokens = emitted,
            latencyMs = System.currentTimeMillis() - started,
            isSimulatedPreview = false,
        ))
    }

    override suspend fun unload() {
        withContext(Dispatchers.IO) { runCatching { NativeLlamaRuntime.nativeRelease() } }
        _status.value = ConnectionStatus.NOT_CONNECTED
    }
}

class FangEngineAdapter : InferenceEngine {
    override val engineType: AiEngineType = AiEngineType.FANG_ENGINE
    private val _status = MutableStateFlow(ConnectionStatus.COMING_SOON)
    override val status: StateFlow<ConnectionStatus> = _status.asStateFlow()

    override suspend fun loadModel(spec: AiModelSpec): Result<Unit> =
        Result.failure(IllegalStateException("FANG Engine native SDK is not linked in this build."))

    override fun streamCompletion(request: InferenceRequest): Flow<InferenceChunk> = flow {
        emit(InferenceChunk.Unavailable(
            modelName = request.model.name,
            reason = "FANG Engine runtime module is reserved for a future SDK release.",
            interfaceContract = "FangEngineBridge",
        ))
    }

    override suspend fun unload() { _status.value = ConnectionStatus.COMING_SOON }
}

class ExternalProviderEngineAdapter : InferenceEngine {
    override val engineType: AiEngineType = AiEngineType.EXTERNAL_API
    private val _status = MutableStateFlow(ConnectionStatus.NOT_CONNECTED)
    override val status: StateFlow<ConnectionStatus> = _status.asStateFlow()

    override suspend fun loadModel(spec: AiModelSpec): Result<Unit> =
        Result.failure(IllegalStateException("No external endpoint or secure credential provider is configured."))

    override fun streamCompletion(request: InferenceRequest): Flow<InferenceChunk> = flow {
        emit(InferenceChunk.Unavailable(
            modelName = request.model.name,
            reason = "External AI Provider is not connected. Add a secure credential source and endpoint adapter.",
            interfaceContract = "ExternalProviderClient",
        ))
    }

    override suspend fun unload() { _status.value = ConnectionStatus.NOT_CONNECTED }
}

class InferenceEngineRouter(
    private val gguf: InferenceEngine,
    private val fang: InferenceEngine = FangEngineAdapter(),
    private val external: InferenceEngine = ExternalProviderEngineAdapter(),
) {
    fun engineFor(type: AiEngineType): InferenceEngine = when (type) {
        AiEngineType.LOCAL_GGUF -> gguf
        AiEngineType.FANG_ENGINE -> fang
        AiEngineType.EXTERNAL_API -> external
    }
}
