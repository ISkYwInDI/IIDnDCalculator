package ru.university.examproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ru.university.examproject.ui.DiceCalculatorScreen
import ru.university.examproject.ui.theme.ExamProjectTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ExamProjectTheme {
                DiceCalculatorScreen()
            }
        }
    }
}
