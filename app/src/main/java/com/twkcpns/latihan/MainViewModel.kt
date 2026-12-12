package com.twkcpns.latihan

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import java.io.IOException
import java.util.UUID

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = Repository(app)

    // ---------- Data & pengaturan ----------
    var packages by mutableStateOf(repo.loadPackages())
        private set

    var selectedTopicId by mutableStateOf(Topics.ALL)

    var isGenerating by mutableStateOf(false)
        private set

    var message by mutableStateOf<String?>(null)

    var showSettings by mutableStateOf(false)

    var apiKey by mutableStateOf(repo.apiKey)
        private set

    var model by mutableStateOf(repo.model)
        private set

    fun saveSettings(newKey: String, newModel: String) {
        repo.apiKey = newKey
        repo.model = newModel
        apiKey = repo.apiKey
        model = repo.model
    }

    // ---------- Generate paket dari Gemini ----------
    fun generatePackage() {
        if (isGenerating) return
        if (apiKey.isBlank()) {
            message = "Isi API key Gemini terlebih dahulu di Pengaturan."
            showSettings = true
            return
        }
        val topic = Topics.byId(selectedTopicId)
        isGenerating = true
        message = null
        viewModelScope.launch {
            try {
                val avoid = packages
                    .filter { it.topicId == topic.id }
                    .flatMap { it.questions }
                    .takeLast(40)
                    .map { it.text.take(90) }
                val questions = GeminiClient.generateQuestions(apiKey, model, topic, avoid)
                val number = repo.nextPackageNumber(topic.id)
                val pkg = QuizPackage(
                    id = UUID.randomUUID().toString(),
                    title = "${topic.name} - Paket $number",
                    topicId = topic.id,
                    createdAt = System.currentTimeMillis(),
                    questions = questions
                )
                packages = listOf(pkg) + packages
                repo.savePackages(packages)
            } catch (e: GeminiException) {
                message = e.message
            } catch (e: IOException) {
                message = "Gagal terhubung ke internet. Periksa koneksi Anda lalu coba lagi."
            } catch (e: Exception) {
                message = "Terjadi kesalahan: ${e.message}"
            } finally {
                isGenerating = false
            }
        }
    }

    fun deletePackage(id: String) {
        packages = packages.filter { it.id != id }
        repo.savePackages(packages)
    }

    private fun updatePackage(id: String, transform: (QuizPackage) -> QuizPackage) {
        packages = packages.map { if (it.id == id) transform(it) else it }
        repo.savePackages(packages)
    }

    // ---------- Sesi kuis ----------
    var quizPkgId by mutableStateOf<String?>(null)
        private set

    var quizRound by mutableIntStateOf(1)
        private set

    /** Daftar indeks soal yang dikerjakan pada ronde ini. */
    var quizQueue by mutableStateOf<List<Int>>(emptyList())
        private set

    var quizPos by mutableIntStateOf(0)
        private set

    var quizSelected by mutableStateOf<Int?>(null)
        private set

    /** Indeks soal yang dijawab salah pada ronde ini. */
    var quizWrong by mutableStateOf<List<Int>>(emptyList())
        private set

    var quizRoundCorrect by mutableIntStateOf(0)
        private set

    var quizRoundDone by mutableStateOf(false)
        private set

    val currentPackage: QuizPackage?
        get() = packages.firstOrNull { it.id == quizPkgId }

    val currentQuestion: Question?
        get() {
            val pkg = currentPackage ?: return null
            val idx = quizQueue.getOrNull(quizPos) ?: return null
            return pkg.questions.getOrNull(idx)
        }

    private fun beginRound(round: Int, queue: List<Int>) {
        quizRound = round
        quizQueue = queue
        quizPos = 0
        quizSelected = null
        quizWrong = emptyList()
        quizRoundCorrect = 0
        quizRoundDone = false
    }

    fun startQuiz(id: String) {
        val pkg = packages.firstOrNull { it.id == id } ?: return
        quizPkgId = id
        beginRound(1, pkg.questions.indices.toList())
    }

    fun selectAnswer(optionIndex: Int) {
        if (quizSelected != null || quizRoundDone) return
        val q = currentQuestion ?: return
        val questionIndex = quizQueue[quizPos]
        quizSelected = optionIndex
        if (optionIndex == q.answerIndex) {
            quizRoundCorrect += 1
        } else {
            quizWrong = quizWrong + questionIndex
        }
    }

    fun next() {
        if (quizSelected == null) return
        if (quizPos + 1 < quizQueue.size) {
            quizPos += 1
            quizSelected = null
        } else {
            finishRound()
        }
    }

    private fun finishRound() {
        quizRoundDone = true
        val id = quizPkgId ?: return
        val correct = quizRoundCorrect
        val allCorrect = quizWrong.isEmpty()
        val firstRound = quizRound == 1
        updatePackage(id) { p ->
            p.copy(
                completed = p.completed || allCorrect,
                bestScore = if (firstRound) maxOf(p.bestScore, correct) else p.bestScore
            )
        }
    }

    /** Ulangi hanya soal yang salah pada ronde sebelumnya. */
    fun retryWrong() {
        if (quizWrong.isEmpty()) return
        beginRound(quizRound + 1, quizWrong.shuffled())
    }

    /** Ulangi seluruh soal dari awal (urutan diacak). */
    fun restartAll() {
        val pkg = currentPackage ?: return
        beginRound(1, pkg.questions.indices.toList().shuffled())
    }

    fun exitQuiz() {
        quizPkgId = null
        quizQueue = emptyList()
        quizPos = 0
        quizSelected = null
        quizWrong = emptyList()
        quizRoundCorrect = 0
        quizRoundDone = false
        quizRound = 1
    }
}
