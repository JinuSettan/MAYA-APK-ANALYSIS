package com.example.core.inference

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow

class LocalGgufEngineAdapter : InferenceEngine {
    override val engineType: AiEngineType = AiEngineType.LOCAL_GGUF
    private val _status = MutableStateFlow(ConnectionStatus.INTEGRATION_PLACEHOLDER)
    override val status: StateFlow<ConnectionStatus> = _status.asStateFlow()

    override suspend fun loadModel(spec: AiModelSpec): Result<Unit> {
        return Result.failure(
            IllegalStateException("GGUF weights are not bundled. Bind LocalGgufRuntimeBridge to load ${spec.name}."),
        )
    }

    override fun streamCompletion(request: InferenceRequest): Flow<InferenceChunk> = flow {
        emit(
            InferenceChunk.Unavailable(
                modelName = request.model.name,
                reason = "Local GGUF runtime weights are not attached in this build.",
                interfaceContract = "LocalGgufRuntimeBridge",
            ),
        )
    }

    override suspend fun unload() {
        _status.value = ConnectionStatus.INTEGRATION_PLACEHOLDER
    }
}

class FangEngineAdapter : InferenceEngine {
    override val engineType: AiEngineType = AiEngineType.FANG_ENGINE
    private val _status = MutableStateFlow(ConnectionStatus.COMING_SOON)
    override val status: StateFlow<ConnectionStatus> = _status.asStateFlow()

    override suspend fun loadModel(spec: AiModelSpec): Result<Unit> {
        return Result.failure(
            IllegalStateException("FANG Engine native SDK is not linked in this build."),
        )
    }

    override fun streamCompletion(request: InferenceRequest): Flow<InferenceChunk> = flow {
        emit(
            InferenceChunk.Unavailable(
                modelName = request.model.name,
                reason = "FANG Engine runtime module is reserved for a future SDK release.",
                interfaceContract = "FangEngineBridge",
            ),
        )
    }

    override suspend fun unload() {
        _status.value = ConnectionStatus.COMING_SOON
    }
}

class ExternalProviderEngineAdapter : InferenceEngine {
    override val engineType: AiEngineType = AiEngineType.EXTERNAL_API
    private val _status = MutableStateFlow(ConnectionStatus.NOT_CONNECTED)
    override val status: StateFlow<ConnectionStatus> = _status.asStateFlow()

    override suspend fun loadModel(spec: AiModelSpec): Result<Unit> {
        return Result.failure(
            IllegalStateException("No external endpoint or secure credential provider is configured."),
        )
    }

    override fun streamCompletion(request: InferenceRequest): Flow<InferenceChunk> = flow {
        emit(
            InferenceChunk.Unavailable(
                modelName = request.model.name,
                reason = "External AI Provider is not connected. Add a secure credential source and endpoint adapter.",
                interfaceContract = "ExternalProviderClient",
            ),
        )
    }

    override suspend fun unload() {
        _status.value = ConnectionStatus.NOT_CONNECTED
    }
}

class InferenceEngineRouter(
    private val gguf: InferenceEngine = LocalGgufEngineAdapter(),
    private val fang: InferenceEngine = FangEngineAdapter(),
    private val external: InferenceEngine = ExternalProviderEngineAdapter(),
) {
    fun engineFor(type: AiEngineType): InferenceEngine = when (type) {
        AiEngineType.LOCAL_GGUF -> gguf
        AiEngineType.FANG_ENGINE -> fang
        AiEngineType.EXTERNAL_API -> external
    }
}
