package com.example.core.inference

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Explicitly labeled streaming-style preview simulator for UI/UX demonstrations.
 * Used only when Preview Stream mode is active so CubeX never pretends an unavailable
 * local or external model is actually connected.
 */
class PreviewStreamSimulator {

    fun streamPreview(
        request: InferenceRequest,
        speedMultiplier: Float = 1.0f,
    ): Flow<InferenceChunk> = flow {
        val startedAt = System.currentTimeMillis()
        emit(
            InferenceChunk.StatusNote(
                stage = AiActivityStage.PREPARING,
                detail = "Formatting preview stream for ${request.model.shortName}",
            ),
        )
        delay(240L)
        val lastUserPrompt = request.messages.lastOrNull { it.role == "user" }?.content.orEmpty()
        val response = buildContextualPreview(lastUserPrompt, request.model, request.attachmentLabel)
        val tokens = tokenize(response)
        val baseDelayMs = (24L / speedMultiplier.coerceIn(0.4f, 2.5f)).toLong().coerceAtLeast(8L)

        var emitted = 0
        for (chunk in tokens) {
            emit(InferenceChunk.Token(delta = chunk, estimatedTokens = ++emitted))
            val pause = when {
                chunk.contains("\n") -> baseDelayMs * 2
                chunk.endsWith(".") || chunk.endsWith(":") -> (baseDelayMs * 1.6f).toLong()
                else -> baseDelayMs
            }
            delay(pause)
        }

        emit(
            InferenceChunk.Completed(
                totalTokens = emitted,
                latencyMs = System.currentTimeMillis() - startedAt,
                isSimulatedPreview = true,
            ),
        )
    }

    private fun tokenize(text: String): List<String> {
        val parts = mutableListOf<String>()
        val buffer = StringBuilder()
        text.forEach { ch ->
            buffer.append(ch)
            if (ch == ' ' || ch == '\n') {
                parts.add(buffer.toString())
                buffer.clear()
            }
        }
        if (buffer.isNotEmpty()) parts.add(buffer.toString())
        return parts
    }

    private fun buildContextualPreview(
        prompt: String,
        model: AiModelSpec,
        attachmentLabel: String?,
    ): String {
        val normalized = prompt.lowercase()
        val attachmentNote = attachmentLabel?.let {
            "\n\nAttachment staged: `$it` (preview metadata only — multimodal inference is not yet bound)."
        }.orEmpty()

        val body = when {
            normalized.contains("architecture") || normalized.contains("gguf") || normalized.contains("fang") -> {
                """
                CubeX AI separates the Liquid Glass UI layer from inference through clean Kotlin interfaces:

                • **${model.runtimeInterfaceName}** — target contract for **${model.name}** (${model.status.badgeLabel}).
                • **InferenceEngineRouter** — dispatches prompts to local GGUF, FANG Engine, or external SSE adapters.
                • **Room + DataStore** — stores conversation history and appearance settings locally on-device.

                No hardcoded keys or fake backend connections are active in this preview.
                """.trimIndent()
            }

            normalized.contains("cube") || normalized.contains("rubik") || normalized.contains("animation") -> {
                """
                The central **CubeLoader** is a native Jetpack Compose 6-colour 3D Rubik's Cube tuned for Samsung Galaxy A36 efficiency:

                • Red, Orange, Yellow, Green, Blue, and White aligned square tiles with glass specular depth.
                • Remains **completely still** in `IDLE`, `COMPLETED`, and `ERROR` states (zero idle CPU/GPU loop).
                • Rotates smoothly with a subtle glow halo **only** while `GENERATING` a response.
                • Pre-allocated drawing buffers eliminate garbage-collection spikes during streaming.
                """.trimIndent()
            }

            normalized.contains("plan") || normalized.contains("design") || normalized.contains("ui") -> {
                """
                CubeX AI — **2026 Edition** visual system highlights:

                1. **Obsidian Void** deep-black canvas calibrated for OLED contrast.
                2. **Liquid Glass** translucent slabs with specular top-edge rims and subtle electric-blue blooms.
                3. **Adaptive layout** supporting compact phones and wide screens with smooth Navigation Rail transitions.

                You can customize glass brilliance, accent hue, and cube speed anytime inside **Appearance**.
                """.trimIndent()
            }

            normalized.contains("hello") || normalized.contains("hi") || normalized.contains("hey") -> {
                """
                Welcome to **CubeX AI** by CubeX Labs Inc.

                Right now you are viewing a **simulated preview stream** for **${model.shortName}**. Local weights and external provider keys are intentionally not connected yet, so you can explore the interface, chat history, model architecture, and Liquid Glass customization safely.
                """.trimIndent()
            }

            else -> {
                """
                Received your prompt for **${model.shortName}**:
                > "${prompt.take(96).ifBlank { "Untitled prompt" }}"

                This response is generated by the **Preview Stream Simulator** while **${model.name}** remains in **${model.status.badgeLabel}** state. Connect `${model.runtimeInterfaceName}` in the inference layer to swap in real streaming tokens without changing a single line of UI.
                """.trimIndent()
            }
        }
        return "$body$attachmentNote"
    }
}
