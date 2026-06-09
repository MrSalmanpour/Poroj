package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.ExamDesignerScreen
import com.example.ui.screens.ExamsHomeScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.ExamViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val examViewModel: ExamViewModel = viewModel()
                    val selectedId by examViewModel.selectedExamId.collectAsState()

                    if (selectedId == null) {
                        ExamsHomeScreen(
                            viewModel = examViewModel,
                            onOpenExam = { examViewModel.selectExam(it) }
                        )
                    } else {
                        ExamDesignerScreen(
                            viewModel = examViewModel,
                            onBack = { examViewModel.selectExam(null) }
                        )
                    }
                }
            }
        }
    }
}
