package com.example.birdquiz

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

@Composable
fun BirdListFragment(
    birds: List<LocalizedBird>,
    onBirdSelected: (LocalizedBird) -> Unit,
    onFavoriteToggle: (LocalizedBird) -> Unit,
    modifier: Modifier = Modifier
) {
    val addToFavText = stringResource(R.string.add_to_favorites)
    val removeFromFavText = stringResource(R.string.remove_from_favorites)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(birds) { bird ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onBirdSelected(bird) },
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = bird.name, fontSize = 18.sp)
                    IconButton(onClick = { onFavoriteToggle(bird) }) {
                        Icon(
                            imageVector = if (bird.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = if (bird.isFavorite) removeFromFavText else addToFavText,
                            tint = if (bird.isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BirdDetailFragment(
    bird: LocalizedBird?,
    notes: List<NoteEntity>,
    onAddNote: (String) -> Unit,
    onUpdateNote: (NoteEntity) -> Unit,
    onDeleteNote: (NoteEntity) -> Unit,
    audioUrl: String?,
    isLoadingAudio: Boolean,
    audioError: String?,
    onFindAudio: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDialog by remember { mutableStateOf(false) }
    var currentEditingNote by remember { mutableStateOf<NoteEntity?>(null) }
    var inputText by remember { mutableStateOf("") }

    val selectBirdText = stringResource(R.string.select_bird)
    val myNotesText = stringResource(R.string.my_notes)
    val addNoteText = stringResource(R.string.add_note)
    val newNoteText = stringResource(R.string.new_note)
    val editNoteText = stringResource(R.string.edit_note)
    val noteHintText = stringResource(R.string.note_text_hint)
    val saveText = stringResource(R.string.save)
    val cancelText = stringResource(R.string.cancel)
    val findAndListenText = stringResource(R.string.find_and_listen)
    val listenBirdText = stringResource(R.string.listen_bird)
    val editText = stringResource(R.string.edit)
    val deleteText = stringResource(R.string.delete)

    if (bird == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(selectBirdText, fontSize = 18.sp)
        }
    } else {
        Column(
            modifier = modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = bird.imageResId),
                contentDescription = bird.name,
                modifier = Modifier.size(200.dp).clip(RoundedCornerShape(16.dp))
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = bird.name, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = bird.description, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.shake_hint),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (audioError != null) {
                Text(text = audioError, color = MaterialTheme.colorScheme.error)
            }

            if (audioUrl != null) {
                val context = LocalContext.current
                val exoPlayer = remember(audioUrl) {
                    ExoPlayer.Builder(context).build().apply {
                        setMediaItem(MediaItem.fromUri(audioUrl))
                        prepare()
                    }
                }
                DisposableEffect(exoPlayer) { onDispose { exoPlayer.release() } }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play() }) {
                        Icon(
                            imageVector = if (exoPlayer.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = listenBirdText, modifier = Modifier.size(32.dp)
                        )
                    }
                    Text(listenBirdText, fontSize = 16.sp)
                }
            } else {
                Button(onClick = { onFindAudio(bird.englishName) }, enabled = !isLoadingAudio) {
                    if (isLoadingAudio) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                    } else {
                        Text(findAndListenText)
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(myNotesText, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Button(onClick = { currentEditingNote = null; inputText = ""; showDialog = true }) {
                    Text(addNoteText)
                }
            }

            notes.forEach { note ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(note.text, modifier = Modifier.weight(1f))
                        IconButton(onClick = { currentEditingNote = note; inputText = note.text; showDialog = true }) {
                            Icon(Icons.Outlined.Edit, contentDescription = editText)
                        }
                        IconButton(onClick = { onDeleteNote(note) }) {
                            Icon(Icons.Outlined.Delete, contentDescription = deleteText, tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text(if (currentEditingNote == null) newNoteText else editNoteText) },
                text = {
                    OutlinedTextField(value = inputText, onValueChange = { inputText = it }, label = { Text(noteHintText) })
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (currentEditingNote == null) onAddNote(inputText) else onUpdateNote(currentEditingNote!!.copy(text = inputText))
                        showDialog = false
                    }) { Text(saveText) }
                },
                dismissButton = {
                    TextButton(onClick = { showDialog = false }) { Text(cancelText) }
                }
            )
        }
    }
}