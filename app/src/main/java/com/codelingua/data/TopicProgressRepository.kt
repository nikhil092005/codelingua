package com.codelingua.data

import android.content.Context
import org.json.JSONObject
import java.util.HashSet

object TopicProgressRepository {

    private const val PREFS_NAME = "topic_progress"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun completedKey(language: String) = "completed_topics_$language"

    fun assetFileForLanguage(language: String): String? = when (language) {
        "Java" -> "java.json"
        "Python" -> "python.json"
        "Kotlin" -> "kotlin.json"
        "C++" -> "cpp.json"
        "C" -> "c.json"
        else -> null
    }

    fun loadTopicTitles(context: Context, language: String): List<String> {
        val fileName = assetFileForLanguage(language) ?: return emptyList()
        return try {
            val jsonText = context.assets.open(fileName).bufferedReader().use { it.readText() }
            val root = JSONObject(jsonText)
            val topicsArray = root.getJSONArray("topics")
            List(topicsArray.length()) { i ->
                topicsArray.getJSONObject(i).optString("title")
            }.filter { it.isNotBlank() }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun markTopicCompleted(context: Context, language: String, topicTitle: String) {
        if (language.isBlank() || topicTitle.isBlank()) return
        val key = completedKey(language)
        val existing = prefs(context).getStringSet(key, null)?.toMutableSet() ?: mutableSetOf()
        existing.add(topicTitle)
        prefs(context).edit().putStringSet(key, HashSet(existing)).apply()
    }

    fun getCompletedCount(context: Context, language: String, currentTitles: Set<String>): Int {
        val key = completedKey(language)
        val stored = prefs(context).getStringSet(key, emptySet()) ?: emptySet()
        return stored.count { it in currentTitles }
    }
}
