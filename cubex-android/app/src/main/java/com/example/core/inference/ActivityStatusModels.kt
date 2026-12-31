package com.example.core.inference

import org.json.JSONArray
import org.json.JSONObject

/**
 * Explicit real-time AI activity stages emitted only when the corresponding
 * application or backend event actually occurs.
 */
enum class AiActivityStage(val label: String) {
    THINKING("Thinking..."),
    PREPARING("Preparing..."),
    SEARCHING("Searching..."),
    WRITING("Writing..."),
    COMPLETED("Completed"),
    ERROR("Stopped"),
}

data class SearchSource(
    val domain: String,
    val title: String? = null,
    val faviconUrl: String? = null,
)

data class ActivityTimelineEntry(
    val stage: AiActivityStage,
    val detail: String? = null,
    val sources: List<SearchSource> = emptyList(),
    val elapsedMs: Long = 0L,
)

/**
 * Lightweight zero-dependency serializer for persisting real recorded activity
 * timelines in Room SQLite across app restarts.
 */
object ActivityLogCodec {

    fun encode(entries: List<ActivityTimelineEntry>): String {
        if (entries.isEmpty()) return ""
        val array = JSONArray()
        for (entry in entries) {
            val obj = JSONObject()
            obj.put("stage", entry.stage.name)
            if (entry.detail != null) obj.put("detail", entry.detail)
            obj.put("elapsedMs", entry.elapsedMs)
            if (entry.sources.isNotEmpty()) {
                val srcArr = JSONArray()
                for (src in entry.sources) {
                    val sObj = JSONObject()
                    sObj.put("domain", src.domain)
                    if (src.title != null) sObj.put("title", src.title)
                    if (src.faviconUrl != null) sObj.put("faviconUrl", src.faviconUrl)
                    srcArr.put(sObj)
                }
                obj.put("sources", srcArr)
            }
            array.put(obj)
        }
        return array.toString()
    }

    fun decode(raw: String): List<ActivityTimelineEntry> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            val result = ArrayList<ActivityTimelineEntry>(array.length())
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val stageName = obj.optString("stage")
                val stage = AiActivityStage.entries.firstOrNull { it.name == stageName } ?: continue
                val detail = obj.optString("detail").ifBlank { null }
                val elapsedMs = obj.optLong("elapsedMs", 0L)
                val sourcesList = mutableListOf<SearchSource>()
                val srcArr = obj.optJSONArray("sources")
                if (srcArr != null) {
                    for (j in 0 until srcArr.length()) {
                        val sObj = srcArr.getJSONObject(j)
                        val domain = sObj.optString("domain").trim()
                        if (domain.isNotEmpty()) {
                            sourcesList.add(
                                SearchSource(
                                    domain = domain,
                                    title = sObj.optString("title").ifBlank { null },
                                    faviconUrl = sObj.optString("faviconUrl").ifBlank { null },
                                ),
                            )
                        }
                    }
                }
                result.add(
                    ActivityTimelineEntry(
                        stage = stage,
                        detail = detail,
                        sources = sourcesList,
                        elapsedMs = elapsedMs,
                    ),
                )
            }
            result
        }.getOrElse { emptyList() }
    }
}
