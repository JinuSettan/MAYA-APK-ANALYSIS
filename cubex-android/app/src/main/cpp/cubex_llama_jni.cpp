#include <jni.h>
#include <string>
#include "llama.h"

extern "C"
JNIEXPORT jstring JNICALL
Java_com_example_core_inference_NativeLlamaRuntime_nativeRuntimeInfo(
        JNIEnv* env,
        jobject /* this */) {
    const char* info = llama_print_system_info();
    return env->NewStringUTF(info != nullptr ? info : "llama.cpp native runtime loaded");
}
