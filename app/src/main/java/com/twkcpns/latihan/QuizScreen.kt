package com.twkcpns.latihan

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private enum class OptionState { IDLE, CORRECT, WRONG }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(vm: MainViewModel) {
    val pkg = vm.currentPackage
    if (pkg == null) {
        LaunchedEffect(Unit) { vm.exitQuiz() }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(pkg.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = { vm.exitQuiz() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = brandTopBarColors()
            )
        }
    ) { padding ->
        if (vm.quizRoundDone) {
            RoundResult(vm, pkg, Modifier.padding(padding))
        } else {
            QuestionView(vm, Modifier.padding(padding))
        }
    }
}

@Composable
private fun QuestionView(vm: MainViewModel, modifier: Modifier) {
    val q = vm.currentQuestion ?: return
    val selected = vm.quizSelected
    val answered = selected != null
    val total = vm.quizQueue.size
    val done = vm.quizPos + (if (answered) 1 else 0)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            "Ronde ${vm.quizRound} • Soal ${vm.quizPos + 1} dari $total",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        if (vm.quizRound > 1) {
            Text(
                "Mengulang soal yang sebelumnya salah",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        LinearProgressIndicator(
            progress = { done.toFloat() / total },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
        )

        Text(q.text, fontSize = 17.sp, lineHeight = 25.sp)
        Spacer(Modifier.height(12.dp))

        q.options.forEachIndexed { i, option ->
            val state = when {
                !answered -> OptionState.IDLE
                i == q.answerIndex -> OptionState.CORRECT
                i == selected -> OptionState.WRONG
                else -> OptionState.IDLE
            }
            OptionItem(
                letter = 'A' + i,
                text = option,
                state = state,
                enabled = !answered,
                onClick = { vm.selectAnswer(i) }
            )
        }

        if (answered) {
            Spacer(Modifier.height(8.dp))
            val correct = selected == q.answerIndex
            Text(
                if (correct) "Benar!" else "Kurang tepat. Jawaban benar: ${'A' + q.answerIndex}",
                fontWeight = FontWeight.Bold,
                color = if (correct) successColor() else MaterialTheme.colorScheme.error
            )
            if (q.explanation.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Pembahasan", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(2.dp))
                        Text(q.explanation, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Button(onClick = { vm.next() }, modifier = Modifier.fillMaxWidth()) {
                Text(if (vm.quizPos + 1 < total) "Soal Berikutnya" else "Lihat Hasil")
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun OptionItem(
    letter: Char,
    text: String,
    state: OptionState,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val (container, content) = when (state) {
        OptionState.CORRECT -> Color(0xFFC8E6C9) to Color(0xFF1B5E20)
        OptionState.WRONG -> Color(0xFFFFCDD2) to Color(0xFFB71C1C)
        OptionState.IDLE -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = container, contentColor = content),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            Text("$letter.", fontWeight = FontWeight.Bold, modifier = Modifier.width(28.dp))
            Text(text)
        }
    }
}

@Composable
private fun RoundResult(vm: MainViewModel, pkg: QuizPackage, modifier: Modifier) {
    val total = vm.quizQueue.size
    val correct = vm.quizRoundCorrect
    val wrong = vm.quizWrong
    val allCorrect = wrong.isEmpty()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        if (allCorrect) "Semua soal benar! 🎉" else "Ronde ${vm.quizRound} selesai",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Benar $correct dari $total",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (allCorrect) {
                            "Paket ini sudah tuntas."
                        } else {
                            "${wrong.size} soal masih salah. Ulangi sampai semuanya benar."
                        },
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (allCorrect) {
                    OutlinedButton(
                        onClick = { vm.restartAll() },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Latihan ulang dari awal") }
                } else {
                    Button(
                        onClick = { vm.retryWrong() },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Ulangi ${wrong.size} soal yang salah") }
                }
                OutlinedButton(
                    onClick = { vm.exitQuiz() },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Kembali ke Beranda") }
            }
        }

        if (!allCorrect) {
            item {
                Text(
                    "Pembahasan soal yang salah",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            items(wrong, key = { it }) { idx ->
                val q = pkg.questions[idx]
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text(q.text, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Jawaban benar: ${'A' + q.answerIndex}. ${q.options[q.answerIndex]}",
                            color = successColor(),
                            fontWeight = FontWeight.Medium
                        )
                        if (q.explanation.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(q.explanation, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
