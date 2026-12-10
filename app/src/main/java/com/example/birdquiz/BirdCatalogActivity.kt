package com.example.birdquiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.birdquiz.ui.theme.BirdquizTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BirdCatalogActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BirdquizTheme {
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

    val db = remember { AppDatabase.getDatabase(context) }
    val birdDao = db.birdDao()

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedBird by remember { mutableStateOf<Bird?>(null) }
    var allBirds by remember { mutableStateOf<List<Bird>>(emptyList()) }
    var currentNotes by remember { mutableStateOf<List<NoteEntity>>(emptyList()) }

    var audioUrl by remember { mutableStateOf<String?>(null) }
    var isLoadingAudio by remember { mutableStateOf(false) }
    var audioError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (birdDao.getAllBirds().first().isEmpty()) {
            val entities = BirdData.birds.map {
                BirdEntity(
                    id = it.id,
                    name = it.name,
                    description = it.description,
                    imageResId = it.imageResId,
                    isFavorite = false
                )
            }
            birdDao.insertAll(entities)
        }
        birdDao.getAllBirds().collect { entities ->
            allBirds = entities.map {
                Bird(
                    id = it.id,
                    name = it.name,
                    englishName = BirdData.birds.find { b -> b.id == it.id }?.englishName ?: "",
                    description = it.description,
                    imageResId = it.imageResId,
                    isFavorite = it.isFavorite
                )
            }
        }
    }

    LaunchedEffect(selectedBird) {
        selectedBird?.let { bird ->
            birdDao.getNotesForBird(bird.id).collect { notes ->
                currentNotes = notes
            }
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
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Все птицы") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Избранное") }
                )
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isTablet = maxWidth > 600.dp

                val onFavoriteToggle: (Bird) -> Unit = { bird ->
                    scope.launch {
                        val entity = allBirds.find { it.id == bird.id }?.let {
                            BirdEntity(it.id, it.name, it.description, it.imageResId, !it.isFavorite)
                        }
                        entity?.let { birdDao.updateBird(it) }
                    }
                }

                val onAddNote: (String) -> Unit = { text ->
                    scope.launch {
                        selectedBird?.let { selected ->
                            birdDao.insertNote(NoteEntity(birdId = selected.id, text = text))
                        }
                    }
                }

                val onUpdateNote: (NoteEntity) -> Unit = { note ->
                    scope.launch { birdDao.updateNote(note) }
                }

                val onDeleteNote: (NoteEntity) -> Unit = { note ->
                    scope.launch { birdDao.deleteNote(note) }
                }

                val onFindAudio: (String) -> Unit = { englishName ->
                    if (englishName.isBlank()) {
                        audioError = "Нет английского названия для поиска"
                    } else {
                        scope.launch {
                            isLoadingAudio = true
                            audioError = null
                            audioUrl = null
                            try {
                                val apiKey = "405d691447a68078bc2d747100173a41e3d43db9"
                                val response = RetrofitClient.api.searchRecordings(
                                    query = "en:\"$englishName\"",
                                    apiKey = apiKey,
                                    perPage = 1
                                )
                                if (response.recordings.isNotEmpty()) {
                                    audioUrl = response.recordings.first().fileUrl
                                } else {
                                    audioError = "Записи не найдены"
                                }
                            } catch (e: Exception) {
                                audioError = "Ошибка сети: ${e.message}"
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
                            bird = selectedBird,
                            notes = currentNotes,
                            onAddNote = onAddNote,
                            onUpdateNote = onUpdateNote,
                            onDeleteNote = onDeleteNote,
                            audioUrl = audioUrl,
                            isLoadingAudio = isLoadingAudio,
                            audioError = audioError,
                            onFindAudio = onFindAudio,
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
                            TextButton(
                                onClick = { selectedBird = null },
                                modifier = Modifier.padding(8.dp)
                            ) {
                                Text("< Назад к списку")
                            }
                            BirdDetailFragment(
                                bird = selectedBird,
                                notes = currentNotes,
                                onAddNote = onAddNote,
                                onUpdateNote = onUpdateNote,
                                onDeleteNote = onDeleteNote,
                                audioUrl = audioUrl,
                                isLoadingAudio = isLoadingAudio,
                                audioError = audioError,
                                onFindAudio = onFindAudio
                            )
                        }
                    }
                }
            }
        }
    }
}