package com.twkcpns.latihan

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Penyimpanan lokal: paket soal disimpan sebagai JSON, pengaturan di SharedPreferences. */
class Repository(context: Context) {

    private val file = File(context.filesDir, "packages.json")
    private val prefs = context.getSharedPreferences("twk_prefs", Context.MODE_PRIVATE)

    var apiKey: String
        get() = prefs.getString("api_key", "") ?: ""
        set(value) {
            prefs.edit().putString("api_key", value.trim()).apply()
        }

    var model: String
        get() = prefs.getString("model", DEFAULT_MODEL) ?: DEFAULT_MODEL
        set(value) {
            prefs.edit().putString("model", value.trim().ifBlank { DEFAULT_MODEL }).apply()
        }

    fun nextPackageNumber(topicId: String): Int {
        val key = "num_$topicId"
        val next = prefs.getInt(key, 0) + 1
        prefs.edit().putInt(key, next).apply()
        return next
    }

    fun loadPackages(): List<QuizPackage> {
        return try {
            if (!file.exists()) {
                emptyList()
            } else {
                val arr = JSONArray(file.readText())
                List(arr.length()) { arr.getJSONObject(it).toPackage() }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun savePackages(list: List<QuizPackage>) {
        val arr = JSONArray()
        list.forEach { arr.put(it.toJson()) }
        val tmp = File(file.parentFile, "packages.json.tmp")
        tmp.writeText(arr.toString())
        if (!tmp.renameTo(file)) {
            file.writeText(arr.toString())
            tmp.delete()
        }
    }

    private fun Question.toJson(): JSONObject = JSONObject()
        .put("text", text)
        .put("options", JSONArray(options))
        .put("answer", answerIndex)
        .put("explanation", explanation)

    private fun JSONObject.toQuestion(): Question {
        val opts = getJSONArray("options")
        return Question(
            text = getString("text"),
            options = List(opts.length()) { opts.getString(it) },
            answerIndex = getInt("answer"),
            explanation = optString("explanation")
        )
    }

    private fun QuizPackage.toJson(): JSONObject {
        val qs = JSONArray()
        questions.forEach { qs.put(it.toJson()) }
        return JSONObject()
            .put("id", id)
            .put("title", title)
            .put("topicId", topicId)
            .put("createdAt", createdAt)
            .put("completed", completed)
            .put("bestScore", bestScore)
            .put("questions", qs)
    }

    private fun JSONObject.toPackage(): QuizPackage {
        val qs = getJSONArray("questions")
        return QuizPackage(
            id = getString("id"),
            title = getString("title"),
            topicId = getString("topicId"),
            createdAt = getLong("createdAt"),
            questions = List(qs.length()) { qs.getJSONObject(it).toQuestion() },
            completed = optBoolean("completed", false),
            bestScore = optInt("bestScore", -1)
        )
    }

    companion object {
        const val DEFAULT_MODEL = "hydrogen"
    }
}
