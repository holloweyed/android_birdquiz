package com.example.birdquiz

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.core.view.WindowCompat
import com.example.birdquiz.ui.theme.BirdquizTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (AppCompatDelegate.getApplicationLocales().isEmpty) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("ru"))
        }

        setContent {
            BirdquizTheme {
                val view = LocalView.current
                if (!view.isInEditMode) {
                    SideEffect {
                        val window = (view.context as Activity).window
                        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val context = LocalContext.current

    var isAnimating by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showLanguageMenu by remember { mutableStateOf(false) }

    val rotation by animateFloatAsState(
        targetValue = if (isAnimating) 360f else 0f,
        animationSpec = tween(durationMillis = 1000),
        label = "birdRotation"
    )

    LaunchedEffect(isAnimating) {
        if (isAnimating) {
            delay(1000)
            isAnimating = false
        }
    }

    val selectionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val topic = result.data?.getStringExtra("TOPIC") ?: "Птицы леса"
            Toast.makeText(context, "Выбрана тема: $topic", Toast.LENGTH_SHORT).show()
            val quizIntent = Intent(context, QuizActivity::class.java).apply {
                putExtra("TOPIC", topic)
            }
            context.startActivity(quizIntent)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Меню")
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.menu_about)) },
                            onClick = {
                                showMenu = false
                                showAboutDialog = true
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.menu_language)) },
                            onClick = {
                                showMenu = false
                                showLanguageMenu = true
                            }
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(dimensionResource(R.dimen.screen_padding))
        ) {
            val isLandscape = maxWidth > maxHeight

            if (isLandscape) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MainHeaderFragment(
                        rotation = rotation,
                        modifier = Modifier.weight(1f)
                    )
                    MainActionsFragment(
                        onStartQuizClick = {
                            isAnimating = true
                            selectionLauncher.launch(Intent(context, QuizSelectionActivity::class.java))
                        },
                        onCatalogClick = {
                            context.startActivity(Intent(context, BirdCatalogActivity::class.java))
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    MainHeaderFragment(rotation = rotation)
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacer_large)))
                    MainActionsFragment(
                        onStartQuizClick = {
                            isAnimating = true
                            selectionLauncher.launch(Intent(context, QuizSelectionActivity::class.java))
                        },
                        onCatalogClick = {
                            context.startActivity(Intent(context, BirdCatalogActivity::class.java))
                        }
                    )
                }
            }
        }
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text(stringResource(R.string.about_title)) },
            text = { Text(stringResource(R.string.about_text)) },
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("OK")
                }
            }
        )
    }

    if (showLanguageMenu) {
        AlertDialog(
            onDismissRequest = { showLanguageMenu = false },
            title = { Text(stringResource(R.string.menu_language)) },
            text = {
                Column {
                    TextButton(onClick = {
                        setAppLanguage(context, "ru")
                        showLanguageMenu = false
                    }) {
                        Text(stringResource(R.string.language_ru))
                    }
                    TextButton(onClick = {
                        setAppLanguage(context, "en")
                        showLanguageMenu = false
                    }) {
                        Text(stringResource(R.string.language_en))
                    }
                }
            },
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            confirmButton = {
                TextButton(onClick = { showLanguageMenu = false }) {
                    Text("OK")
                }
            }
        )
    }
}

fun setAppLanguage(context: Context, languageCode: String) {
    if (Build.VERSION.SDK_INT >= 33) {
        val localeManager = context.getSystemService(android.app.LocaleManager::class.java)
        localeManager.applicationLocales = android.os.LocaleList(java.util.Locale.forLanguageTag(languageCode))
    } else {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(languageCode))
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    BirdquizTheme {
        MainScreen()
    }
}