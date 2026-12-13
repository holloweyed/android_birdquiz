package com.example.birdquiz

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.birdquiz.ui.theme.BirdquizTheme

class QuizSelectionActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeMode = ThemePreferences.getTheme(this)
            val darkTheme = when (themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            BirdquizTheme(darkTheme = darkTheme) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SelectionScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectionScreen() {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val currentLang = configuration.locales[0].language

    val db = remember { AppDatabase.getDatabase(context) }
    val birdDao = db.birdDao()

    var topics by remember { mutableStateOf<List<LocalizedQuizTopic>>(emptyList()) }

    val backText = stringResource(R.string.back)
    val titleText = stringResource(R.string.topic_selection_title)
    val subtitleText = stringResource(R.string.topic_selection_subtitle)

    LaunchedEffect(Unit) {
        if (birdDao.getQuizTopicCount() == 0) {
            birdDao.insertQuizTopics(BirdDataInitializer.quizTopics)
            birdDao.insertQuizQuestions(BirdDataInitializer.quizQuestions)
            birdDao.insertQuizTranslations(BirdDataInitializer.quizTranslations)
        }
    }

    LaunchedEffect(currentLang) {
        birdDao.getLocalizedTopics(currentLang).collect { loadedTopics ->
            topics = loadedTopics
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(titleText) },
                navigationIcon = {
                    IconButton(onClick = { (context as? ComponentActivity)?.finish() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = backText)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = subtitleText,
                    fontSize = 20.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }
            items(topics) { topic ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    onClick = {
                        val resultIntent = Intent(context, QuizActivity::class.java).apply {
                            putExtra("TOPIC_ID", topic.id)
                        }
                        context.startActivity(resultIntent)
                    }
                ) {
                    Text(
                        text = topic.title,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}