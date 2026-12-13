package com.example.birdquiz

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.core.os.LocaleListCompat
import androidx.core.view.WindowCompat
import com.example.birdquiz.ui.theme.BirdquizTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (AppCompatDelegate.getApplicationLocales().isEmpty) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("ru"))
        }

        setContent {
            var themeMode by remember { mutableStateOf(ThemePreferences.getTheme(this)) }
            val darkTheme = when (themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            BirdquizTheme(darkTheme = darkTheme) {
                val view = LocalView.current
                if (!view.isInEditMode) {
                    SideEffect {
                        val window = (view.context as Activity).window
                        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(
                        onThemeChange = { newMode ->
                            themeMode = newMode
                            ThemePreferences.saveTheme(this, newMode)
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onThemeChange: (ThemeMode) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isAnimating by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showLanguageMenu by remember { mutableStateOf(false) }
    var showThemeMenu by remember { mutableStateOf(false) }

    val rotation by animateFloatAsState(
        targetValue = if (isAnimating) 360f else 0f,
        animationSpec = tween(durationMillis = 1000),
        label = "birdRotation"
    )

    val menuText = stringResource(R.string.menu)
    val okText = stringResource(R.string.ok)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = menuText)
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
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
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.menu_theme)) },
                            onClick = {
                                showMenu = false
                                showThemeMenu = true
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
                            scope.launch {
                                delay(1000)
                                context.startActivity(Intent(context, QuizSelectionActivity::class.java))
                            }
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
                            scope.launch {
                                delay(1000)
                                context.startActivity(Intent(context, QuizSelectionActivity::class.java))
                            }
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
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text(okText)
                }
            },
            containerColor = MaterialTheme.colorScheme.surfaceVariant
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
            confirmButton = {
                TextButton(onClick = { showLanguageMenu = false }) {
                    Text(okText)
                }
            },
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }

    if (showThemeMenu) {
        AlertDialog(
            onDismissRequest = { showThemeMenu = false },
            title = { Text(stringResource(R.string.menu_theme)) },
            text = {
                Column {
                    TextButton(onClick = { onThemeChange(ThemeMode.LIGHT); showThemeMenu = false }) {
                        Text(stringResource(R.string.theme_light))
                    }
                    TextButton(onClick = { onThemeChange(ThemeMode.DARK); showThemeMenu = false }) {
                        Text(stringResource(R.string.theme_dark))
                    }
                    TextButton(onClick = { onThemeChange(ThemeMode.SYSTEM); showThemeMenu = false }) {
                        Text(stringResource(R.string.theme_system))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeMenu = false }) {
                    Text(okText)
                }
            },
            containerColor = MaterialTheme.colorScheme.surfaceVariant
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
        MainScreen(onThemeChange = {})
    }
}