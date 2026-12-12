package com.twkcpns.latihan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TwkTheme {
                AppRoot()
            }
        }
    }
}

@Composable
fun AppRoot(vm: MainViewModel = viewModel()) {
    BackHandler(enabled = vm.showSettings || vm.quizPkgId != null) {
        if (vm.showSettings) {
            vm.showSettings = false
        } else {
            vm.exitQuiz()
        }
    }

    when {
        vm.showSettings -> SettingsScreen(vm)
        vm.quizPkgId != null -> QuizScreen(vm)
        else -> HomeScreen(vm)
    }
}
