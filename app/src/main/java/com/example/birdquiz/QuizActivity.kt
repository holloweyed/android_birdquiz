package com.example.birdquiz

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.birdquiz.ui.theme.BirdquizTheme

class QuizActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val topicId = intent.getIntExtra("TOPIC_ID", 1)

        setContent {
            val themeMode = ThemePreferences.getTheme(this)
            val darkTheme = when (themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            BirdquizTheme(darkTheme = darkTheme) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    QuizScreen(topicId = topicId)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(topicId: Int) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val currentLang = configuration.locales[0].language

    val db = remember { AppDatabase.getDatabase(context) }
    val birdDao = db.birdDao()

    var questions by remember { mutableStateOf<List<LocalizedQuizQuestion>>(emptyList()) }
    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }

    val backText = stringResource(R.string.back)
    val quizCompletedText = stringResource(R.string.quiz_completed)
    val shareResultText = stringResource(R.string.share_result)
    val backToMainText = stringResource(R.string.back_to_main)
    val correctAnswerText = stringResource(R.string.correct_answer)
    val incorrectAnswerText = stringResource(R.string.incorrect_answer)
    val noQuestionsText = stringResource(R.string.no_questions)
    val quizTopicPlaceholder = stringResource(R.string.quiz_topic_placeholder)

    LaunchedEffect(topicId, currentLang) {
        isLoading = true
        val rawQuestions = birdDao.getLocalizedQuestionsRaw(topicId, currentLang)

        questions = rawQuestions.map { raw ->
            val options = listOf(
                getTranslationText(birdDao, raw.opt1Key, currentLang),
                getTranslationText(birdDao, raw.opt2Key, currentLang),
                getTranslationText(birdDao, raw.opt3Key, currentLang),
                getTranslationText(birdDao, raw.opt4Key, currentLang)
            )
            LocalizedQuizQuestion(
                id = raw.id,
                questionText = raw.questionText,
                options = options,
                correctAnswerIndex = raw.correctAnswerIndex
            )
        }
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(quizTopicPlaceholder) },
                navigationIcon = {
                    IconButton(onClick = { (context as? ComponentActivity)?.finish() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = backText)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isLoading) {
                CircularProgressIndicator()
            } else if (questions.isEmpty()) {
                Text(noQuestionsText)
            } else if (isFinished) {
                Text(quizCompletedText, fontSize = 24.sp)
                Text(stringResource(R.string.your_score, score, questions.size), fontSize = 20.sp)
                Spacer(modifier = Modifier.height(32.dp))

                val shareText = stringResource(R.string.share_text, "Quiz", score, questions.size)

                Button(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, shareResultText))
                    }
                ) { Text(shareResultText) }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedButton(
                    onClick = {
                        val intent = Intent(context, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        }
                        context.startActivity(intent)
                        (context as? ComponentActivity)?.finish()
                    }
                ) {
                    Text(backToMainText)
                }
            } else {
                val question = questions[currentQuestionIndex]
                Text(
                    stringResource(R.string.question_progress, currentQuestionIndex + 1, questions.size),
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(question.questionText, fontSize = 20.sp)
                Spacer(modifier = Modifier.height(24.dp))

                question.options.forEachIndexed { index, option ->
                    Button(
                        onClick = {
                            if (index == question.correctAnswerIndex) {
                                score++
                                Toast.makeText(context, correctAnswerText, Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, incorrectAnswerText, Toast.LENGTH_SHORT).show()
                            }

                            if (currentQuestionIndex < questions.size - 1) {
                                currentQuestionIndex++
                            } else {
                                isFinished = true
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Text(option)
                    }
                }
            }
        }
    }
}

suspend fun getTranslationText(dao: BirdDao, key: String, lang: String): String {
    return dao.getTranslationByKey(key, lang) ?: key
}