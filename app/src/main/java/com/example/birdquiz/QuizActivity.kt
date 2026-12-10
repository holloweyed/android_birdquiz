package com.example.birdquiz

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.birdquiz.ui.theme.BirdquizTheme
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
class QuizActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val topic = intent.getStringExtra("TOPIC") ?: "Птицы леса"

        setContent {
            BirdquizTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    QuizScreen(topic = topic)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(topic: String) {
    val context = LocalContext.current
    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }

    val questions = QuizData.questionsByTopic[topic] ?: emptyList()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Тема: $topic") },
                navigationIcon = {
                    IconButton(onClick = { (context as? ComponentActivity)?.finish() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(padding).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (questions.isEmpty()) {
                Text("Для этой темы пока нет вопросов.")
            } else if (isFinished) {
                Text("Викторина завершена!", fontSize = 24.sp)
                Text("Ваш результат: $score из ${questions.size}", fontSize = 20.sp)
                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "Я прошел викторину на тему '$topic' и набрал $score из ${questions.size} баллов!")
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Поделиться результатом"))
                    }
                ) { Text("Поделиться результатом") }

                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(onClick = { (context as? ComponentActivity)?.finish() }) {
                    Text("Вернуться на главный экран")
                }
            } else {
                val question = questions[currentQuestionIndex]
                Text("Вопрос ${currentQuestionIndex + 1}/${questions.size}", fontSize = 18.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Text(question.question, fontSize = 20.sp)
                Spacer(modifier = Modifier.height(24.dp))

                question.options.forEachIndexed { index, option ->
                    Button(
                        onClick = {
                            if (index == question.correctAnswerIndex) {
                                score++
                                Toast.makeText(context, "Верно!", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Неверно!", Toast.LENGTH_SHORT).show()
                            }

                            if (currentQuestionIndex < questions.size - 1) {
                                currentQuestionIndex++
                            } else {
                                isFinished = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Text(option)
                    }
                }
            }
        }
    }
}