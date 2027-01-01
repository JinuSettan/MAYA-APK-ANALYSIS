#include <jni.h>
#include <string>
#include <vector>
#include <mutex>
#include <algorithm>
#include "llama.h"

namespace {
std::mutex g_mutex;
llama_model * g_model = nullptr;
llama_context * g_ctx = nullptr;
const llama_vocab * g_vocab = nullptr;
bool g_backend_ready = false;

void release_locked() {
    if (g_ctx) { llama_free(g_ctx); g_ctx = nullptr; }
    if (g_model) { llama_model_free(g_model); g_model = nullptr; }
    g_vocab = nullptr;
}
std::string from_jstring(JNIEnv * env, jstring value) {
    if (!value) return {};
    const char * chars = env->GetStringUTFChars(value, nullptr);
    if (!chars) return {};
    std::string result(chars);
    env->ReleaseStringUTFChars(value, chars);
    return result;
}
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_example_core_inference_NativeLlamaRuntime_nativeRuntimeInfo(JNIEnv * env, jobject) {
    const char * info = llama_print_system_info();
    return env->NewStringUTF(info ? info : "llama.cpp native runtime loaded");
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_example_core_inference_NativeLlamaRuntime_nativeLoadModel(
        JNIEnv * env, jobject, jstring pathValue, jint contextSize, jint threads) {
    std::lock_guard<std::mutex> lock(g_mutex);
    const std::string path = from_jstring(env, pathValue);
    if (path.empty()) return env->NewStringUTF("Model path is empty");
    release_locked();
    if (!g_backend_ready) {
        llama_backend_init();
        g_backend_ready = true;
    }

    llama_model_params model_params = llama_model_default_params();
    model_params.n_gpu_layers = 0;
    model_params.use_mmap = true;
    g_model = llama_model_load_from_file(path.c_str(), model_params);
    if (!g_model) return env->NewStringUTF("llama.cpp could not load this GGUF file");

    llama_context_params context_params = llama_context_default_params();
    context_params.n_ctx = static_cast<uint32_t>(std::max(512, static_cast<int>(contextSize)));
    context_params.n_batch = 2048;
    context_params.n_ubatch = 512;
    context_params.n_threads = std::max(2, static_cast<int>(threads));
    context_params.n_threads_batch = std::max(2, static_cast<int>(threads));
    g_ctx = llama_init_from_model(g_model, context_params);
    if (!g_ctx) {
        release_locked();
        return env->NewStringUTF("Unable to create llama.cpp context");
    }
    g_vocab = llama_model_get_vocab(g_model);
    return env->NewStringUTF("OK");
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_example_core_inference_NativeLlamaRuntime_nativeGenerate(
        JNIEnv * env, jobject, jstring promptValue, jfloat temperature, jint maxTokens) {
    std::lock_guard<std::mutex> lock(g_mutex);
    if (!g_model || !g_ctx || !g_vocab) return env->NewStringUTF("ERROR: CubeX Nano is not loaded");
    const std::string prompt = from_jstring(env, promptValue);
    if (prompt.empty()) return env->NewStringUTF("");

    int32_t needed = llama_tokenize(g_vocab, prompt.c_str(),
            static_cast<int32_t>(prompt.size()), nullptr, 0, true, true);
    if (needed >= 0) return env->NewStringUTF("ERROR: prompt tokenization failed");
    std::vector<llama_token> tokens(static_cast<size_t>(-needed));
    const int32_t token_count = llama_tokenize(g_vocab, prompt.c_str(),
            static_cast<int32_t>(prompt.size()), tokens.data(),
            static_cast<int32_t>(tokens.size()), true, true);
    if (token_count <= 0) return env->NewStringUTF("ERROR: no prompt tokens");
    tokens.resize(static_cast<size_t>(token_count));

    if (static_cast<uint32_t>(token_count + maxTokens) > llama_n_ctx(g_ctx)) {
        return env->NewStringUTF("ERROR: chat history is too long; start a new chat or reduce context");
    }

    llama_batch batch = llama_batch_get_one(tokens.data(), token_count);
    if (llama_decode(g_ctx, batch) != 0) return env->NewStringUTF("ERROR: prompt evaluation failed");

    llama_sampler * sampler = llama_sampler_chain_init(llama_sampler_chain_default_params());
    llama_sampler_chain_add(sampler, llama_sampler_init_top_k(40));
    llama_sampler_chain_add(sampler, llama_sampler_init_top_p(0.90f, 1));
    llama_sampler_chain_add(sampler, llama_sampler_init_temp(std::max(0.05f, temperature)));
    llama_sampler_chain_add(sampler, llama_sampler_init_dist(LLAMA_DEFAULT_SEED));

    std::string output;
    const int limit = std::max(1, std::min(static_cast<int>(maxTokens), 1024));
    for (int i = 0; i < limit; ++i) {
        const llama_token token = llama_sampler_sample(sampler, g_ctx, -1);
        if (llama_vocab_is_eog(g_vocab, token)) break;
        llama_sampler_accept(sampler, token);

        char piece[256];
        int32_t piece_size = llama_token_to_piece(g_vocab, token, piece, sizeof(piece), 0, true);
        if (piece_size < 0) {
            std::vector<char> large(static_cast<size_t>(-piece_size) + 1);
            piece_size = llama_token_to_piece(g_vocab, token, large.data(),
                    static_cast<int32_t>(large.size()), 0, true);
            if (piece_size > 0) output.append(large.data(), static_cast<size_t>(piece_size));
        } else if (piece_size > 0) {
            output.append(piece, static_cast<size_t>(piece_size));
        }

        if (i + 1 < limit) {
            batch = llama_batch_get_one(const_cast<llama_token *>(&token), 1);
            if (llama_decode(g_ctx, batch) != 0) break;
        }
    }
    llama_sampler_free(sampler);
    return env->NewStringUTF(output.c_str());
}

extern "C" JNIEXPORT void JNICALL
Java_com_example_core_inference_NativeLlamaRuntime_nativeRelease(JNIEnv *, jobject) {
    std::lock_guard<std::mutex> lock(g_mutex);
    release_locked();
}
