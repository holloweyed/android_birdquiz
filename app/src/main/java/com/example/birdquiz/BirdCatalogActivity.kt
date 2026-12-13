package com.example.birdquiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.birdquiz.ui.theme.BirdquizTheme
import kotlinx.coroutines.launch

class BirdCatalogActivity : ComponentActivity() {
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
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    BirdCatalogScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BirdCatalogScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val configuration = LocalConfiguration.current
    val currentLang = configuration.locales[0].language

    val db = remember { AppDatabase.getDatabase(context) }
    val birdDao = db.birdDao()

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedBird by remember { mutableStateOf<LocalizedBird?>(null) }
    var allBirds by remember { mutableStateOf<List<LocalizedBird>>(emptyList()) }
    var currentNotes by remember { mutableStateOf<List<NoteEntity>>(emptyList()) }

    var audioUrl by remember { mutableStateOf<String?>(null) }
    var isLoadingAudio by remember { mutableStateOf(false) }
    var audioError by remember { mutableStateOf<String?>(null) }

    val backText = stringResource(R.string.back)
    val tabAllBirdsText = stringResource(R.string.tab_all_birds)
    val tabFavoritesText = stringResource(R.string.tab_favorites)
    val backToListText = stringResource(R.string.back_to_list)
    val errorNoEnglishName = stringResource(R.string.error_no_english_name)
    val errorNoRecordings = stringResource(R.string.error_no_recordings)
    val errorNetworkTemplate = stringResource(R.string.error_network, "%s")

    LaunchedEffect(Unit) {
        if (birdDao.getBirdCount() == 0) {
            birdDao.insertBirds(BirdDataInitializer.baseBirds)
            birdDao.insertBirdTranslations(BirdDataInitializer.birdTranslations)
        }
    }

    LaunchedEffect(currentLang) {
        birdDao.getLocalizedBirds(currentLang).collect { birds ->
            allBirds = birds
        }
    }

    LaunchedEffect(selectedBird) {
        selectedBird?.let { bird ->
            birdDao.getNotesForBird(bird.id).collect { notes -> currentNotes = notes }
        }
        audioUrl = null
        audioError = null
        isLoadingAudio = false
    }

    val displayedBirds = if (selectedTab == 0) allBirds else allBirds.filter { it.isFavorite }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.catalog_title)) },
                navigationIcon = {
                    IconButton(onClick = { (context as? ComponentActivity)?.finish() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = backText)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text(tabAllBirdsText) })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text(tabFavoritesText) })
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isTablet = maxWidth > 600.dp

                val onFavoriteToggle: (LocalizedBird) -> Unit = { bird ->
                    scope.launch {
                        if (bird.isFavorite) {
                            birdDao.removeFavoriteById(bird.id)
                        } else {
                            birdDao.addToFavorites(FavoriteEntity(bird.id))
                        }
                    }
                }

                val onAddNote: (String) -> Unit = { text ->
                    scope.launch {
                        selectedBird?.let { selected -> birdDao.insertNote(NoteEntity(birdId = selected.id, text = text)) }
                    }
                }
                val onUpdateNote: (NoteEntity) -> Unit = { note -> scope.launch { birdDao.updateNote(note) } }
                val onDeleteNote: (NoteEntity) -> Unit = { note -> scope.launch { birdDao.deleteNote(note) } }

                val onFindAudio: (String) -> Unit = { englishName ->
                    if (englishName.isBlank()) {
                        audioError = errorNoEnglishName
                    } else {
                        scope.launch {
                            isLoadingAudio = true
                            audioError = null
                            audioUrl = null
                            try {
                                val apiKey = "405d691447a68078bc2d747100173a41e3d43db9"
                                val response = RetrofitClient.api.searchRecordings("en:\"$englishName\"", apiKey, 1)
                                if (response.recordings.isNotEmpty()) {
                                    audioUrl = response.recordings.first().fileUrl
                                } else {
                                    audioError = errorNoRecordings
                                }
                            } catch (e: Exception) {
                                audioError = String.format(errorNetworkTemplate, e.message ?: "")
                            } finally {
                                isLoadingAudio = false
                            }
                        }
                    }
                }

                if (isTablet) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        BirdListFragment(
                            birds = displayedBirds,
                            onBirdSelected = { selectedBird = it },
                            onFavoriteToggle = onFavoriteToggle,
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(modifier = Modifier.fillMaxHeight().width(1.dp))
                        BirdDetailFragment(
                            bird = selectedBird, notes = currentNotes,
                            onAddNote = onAddNote, onUpdateNote = onUpdateNote, onDeleteNote = onDeleteNote,
                            audioUrl = audioUrl, isLoadingAudio = isLoadingAudio, audioError = audioError, onFindAudio = onFindAudio,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    if (selectedBird == null) {
                        BirdListFragment(
                            birds = displayedBirds,
                            onBirdSelected = { selectedBird = it },
                            onFavoriteToggle = onFavoriteToggle
                        )
                    } else {
                        Column {
                            TextButton(onClick = { selectedBird = null }, modifier = Modifier.padding(8.dp)) {
                                Text(backToListText)
                            }
                            BirdDetailFragment(
                                bird = selectedBird, notes = currentNotes,
                                onAddNote = onAddNote, onUpdateNote = onUpdateNote, onDeleteNote = onDeleteNote,
                                audioUrl = audioUrl, isLoadingAudio = isLoadingAudio, audioError = audioError, onFindAudio = onFindAudio
                            )
                        }
                    }
                }
            }
        }
    }
}