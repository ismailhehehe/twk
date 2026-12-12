package com.twkcpns.latihan

data class Question(
    val text: String,
    val options: List<String>,
    val answerIndex: Int,
    val explanation: String
)

data class QuizPackage(
    val id: String,
    val title: String,
    val topicId: String,
    val createdAt: Long,
    val questions: List<Question>,
    /** true jika semua soal pernah dijawab benar sampai tuntas */
    val completed: Boolean = false,
    /** skor terbaik pada ronde pertama (-1 = belum pernah dikerjakan) */
    val bestScore: Int = -1
)
