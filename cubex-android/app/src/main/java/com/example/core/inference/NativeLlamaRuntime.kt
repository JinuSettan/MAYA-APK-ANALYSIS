package com.example.core.inference

/**
 * JNI facade for the bundled llama.cpp b4510 runtime.
 * The GGUF weights remain in app-private storage and are never bundled in the APK.
 */
object NativeLlamaRuntime {
    init {
        System.loadLibrary("cubex_llama_jni")
    }

    external fun nativeRuntimeInfo(): String
    external fun nativeLoadModel(path: String, contextSize: Int, threads: Int): String
    external fun nativeGenerate(prompt: String, temperature: Float, maxTokens: Int): String
    external fun nativeRelease()

    fun isAvailable(): Boolean = runCatching {
        nativeRuntimeInfo().isNotBlank()
    }.getOrDefault(false)
}
