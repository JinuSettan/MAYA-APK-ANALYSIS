package com.example.core.inference

/**
 * Minimal JNI handshake for the bundled llama.cpp native library.
 *
 * This confirms the native library is packaged and callable. It does not yet load
 * GGUF weights or generate tokens; those are implemented in the next integration step.
 */
object NativeLlamaRuntime {
    init {
        System.loadLibrary("cubex_llama_jni")
    }

    external fun nativeRuntimeInfo(): String

    fun isAvailable(): Boolean = runCatching {
        nativeRuntimeInfo().isNotBlank()
    }.getOrDefault(false)
}
