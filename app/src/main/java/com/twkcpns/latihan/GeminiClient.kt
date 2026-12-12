package com.twkcpns.latihan

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class GeminiException(message: String) : Exception(message)

/** Memanggil Gemini API (REST) untuk membuat 15 soal TWK dalam format JSON. */
object GeminiClient {

    const val QUESTION_COUNT = 15

    suspend fun generateQuestions(
        apiKey: String,
        model: String,
        topic: Topic,
        avoid: List<String>
    ): List<Question> = withContext(Dispatchers.IO) {
        var lastError = "Gemini tidak mengembalikan soal yang valid."
        for (attempt in 1..2) {
            val raw = callApi(apiKey, model, buildPrompt(topic, avoid))
            try {
                val questions = parseQuestions(raw)
                if (questions.size >= QUESTION_COUNT) {
                    return@withContext questions.take(QUESTION_COUNT)
                }
                lastError = "Gemini hanya menghasilkan ${questions.size} soal valid dari $QUESTION_COUNT."
            } catch (e: JSONException) {
                lastError = "Format jawaban Gemini tidak valid."
            }
        }
        throw GeminiException("$lastError Silakan coba generate lagi.")
    }

    private fun buildPrompt(topic: Topic, avoid: List<String>): String {
        val scope = if (topic.id == Topics.ALL) {
            "campuran dari seluruh sub materi TWK, yaitu: " +
                Topics.list.filter { it.id != Topics.ALL }.joinToString("; ") { it.name } +
                ". Bagi rata soal ke berbagai sub materi."
        } else {
            "${topic.name}. Cakupan: ${topic.focus}"
        }
        val avoidText = if (avoid.isEmpty()) {
            ""
        } else {
            "\nHindari soal yang mirip dengan soal-soal berikut:\n" + avoid.joinToString("\n") { "- $it" } + "\n"
        }
        return """
Kamu adalah penyusun soal Seleksi Kompetensi Dasar (SKD) CPNS Indonesia untuk subtes Tes Wawasan Kebangsaan (TWK).
Buatlah TEPAT $QUESTION_COUNT soal pilihan ganda latihan TWK dengan topik: $scope

Aturan:
1. Gunakan Bahasa Indonesia baku. Gaya dan tingkat kesulitan seperti soal TWK SKD CPNS asli (campuran mudah, sedang, sulit; sertakan beberapa soal studi kasus/situasional singkat bila relevan).
2. Setiap soal memiliki 5 pilihan jawaban dan HANYA satu jawaban yang benar.
3. Fakta harus akurat dan sesuai sumber resmi (UUD NRI 1945, undang-undang, sejarah resmi, PUEBI/EYD). Jika tidak yakin dengan suatu fakta, jangan jadikan soal.
4. Jangan gunakan pilihan seperti "semua jawaban benar" atau "tidak ada jawaban yang benar". Jangan awali pilihan dengan huruf A/B/C/D/E.
5. Variasikan soal; jangan ada dua soal yang menanyakan hal yang sama.
6. Pembahasan singkat (1-3 kalimat) menjelaskan mengapa jawaban itu benar. Jangan menyebut huruf pilihan di pembahasan.
$avoidText
Keluarkan HANYA JSON valid dengan format persis seperti ini (tanpa teks lain):
{"soal":[{"pertanyaan":"...","pilihan":["...","...","...","...","..."],"jawaban":0,"pembahasan":"..."}]}
"jawaban" adalah indeks (angka 0 sampai 4) dari pilihan yang benar.
""".trimIndent()
    }

    private fun callApi(apiKey: String, model: String, prompt: String): String {
        val body = JSONObject()
            .put(
                "contents",
                JSONArray().put(
                    JSONObject().put("parts", JSONArray().put(JSONObject().put("text", prompt)))
                )
            )
            .put(
                "generationConfig",
                JSONObject()
                    .put("responseMimeType", "application/json")
                    .put("temperature", 0.9)
            )

        val url = URL("https://generativelanguage.googleapis.com/v1beta/models/${model.trim()}:generateContent")
        val conn = url.openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 20_000
            conn.readTimeout = 120_000
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            conn.setRequestProperty("x-goog-api-key", apiKey)
            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
            if (code !in 200..299) {
                throw GeminiException(errorMessage(code, text))
            }
            return extractText(text)
        } finally {
            conn.disconnect()
        }
    }

    private fun errorMessage(code: Int, body: String): String {
        val apiMessage: String? = try {
            JSONObject(body).optJSONObject("error")?.optString("message")
        } catch (e: Exception) {
            null
        }
        val prefix = when (code) {
            400 -> "Permintaan ditolak (400). Periksa API key dan nama model di Pengaturan."
            401, 403 -> "API key tidak valid atau tidak punya akses ($code)."
            404 -> "Model tidak ditemukan (404). Periksa nama model di Pengaturan."
            429 -> "Batas kuota Gemini tercapai (429). Coba lagi beberapa saat."
            500, 503 -> "Server Gemini sedang sibuk ($code). Coba lagi sebentar lagi."
            else -> "Gagal memanggil Gemini (HTTP $code)."
        }
        return if (apiMessage.isNullOrBlank()) prefix else "$prefix\n$apiMessage"
    }

    private fun extractText(responseBody: String): String {
        val root = JSONObject(responseBody)
        val candidates = root.optJSONArray("candidates")
        if (candidates == null || candidates.length() == 0) {
            val reason = root.optJSONObject("promptFeedback")?.optString("blockReason").orEmpty()
            val extra = if (reason.isNotEmpty()) " Alasan: $reason" else ""
            throw GeminiException("Gemini tidak memberikan jawaban.$extra")
        }
        val parts = candidates.getJSONObject(0).optJSONObject("content")?.optJSONArray("parts")
            ?: throw GeminiException("Jawaban Gemini kosong.")
        val sb = StringBuilder()
        for (i in 0 until parts.length()) {
            val part = parts.getJSONObject(i)
            if (part.optBoolean("thought", false)) continue
            sb.append(part.optString("text"))
        }
        return sb.toString()
    }

    private fun parseQuestions(raw: String): List<Question> {
        var s = raw.trim()
        if (s.startsWith("```")) {
            s = s.removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
        }
        val arr: JSONArray = if (s.startsWith("[")) {
            JSONArray(s)
        } else {
            val first = s.indexOf('{')
            val last = s.lastIndexOf('}')
            if (first < 0 || last <= first) throw JSONException("no json object")
            val obj = JSONObject(s.substring(first, last + 1))
            obj.optJSONArray("soal") ?: obj.optJSONArray("questions")
                ?: throw JSONException("no soal array")
        }

        val result = mutableListOf<Question>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val text = o.optString("pertanyaan").trim()
            val optArr = o.optJSONArray("pilihan") ?: continue
            if (text.isEmpty() || optArr.length() != 5) continue

            val options = List(5) { cleanOption(optArr.optString(it)) }
            if (options.any { it.isBlank() }) continue

            val answer = when (val a = o.opt("jawaban")) {
                is Number -> a.toInt()
                is String -> parseAnswerString(a)
                else -> -1
            }
            if (answer !in 0..4) continue

            // Acak urutan pilihan supaya posisi jawaban benar tersebar merata.
            val order = (0..4).shuffled()
            result.add(
                Question(
                    text = text,
                    options = order.map { options[it] },
                    answerIndex = order.indexOf(answer),
                    explanation = o.optString("pembahasan").trim()
                )
            )
        }
        return result
    }

    private fun parseAnswerString(a: String): Int {
        val c = a.trim().uppercase().firstOrNull() ?: return -1
        return if (c in 'A'..'E') c - 'A' else c.digitToIntOrNull() ?: -1
    }

    private fun cleanOption(s: String): String =
        s.trim().replace(Regex("^[A-Ea-e][.)]\\s+"), "")
}
