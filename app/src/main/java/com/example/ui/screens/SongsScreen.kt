package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.media.AudioPlaybackState
import com.example.data.media.RoyalSong
import com.example.data.media.SongSource
import com.example.data.repository.UserProfile
import com.example.ui.CommonsViewModel
import com.example.ui.UiState
import com.example.ui.components.StatusGradientPresets
import com.example.ui.components.formatDurationClock
import com.example.ui.theme.TelegramBlue
import com.example.ui.theme.TelegramCyan
import com.example.ui.theme.TelegramSkyAccent

@Composable
fun SongsScreen(
  currentUser: UserProfile,
  allSongs: List<RoyalSong>,
  filteredSongs: List<RoyalSong>,
  selectedCategory: String,
  searchQuery: String,
  favoriteSongIds: Set<String>,
  playbackState: AudioPlaybackState,
  isBusy: Boolean,
  onSelectCategory: (String) -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onPlaySong: (RoyalSong) -> Unit,
  onTogglePlayPause: () -> Unit,
  onShufflePlayAll: () -> Unit,
  onToggleFavorite: (songId: String) -> Unit,
  onImportSongs: (List<Uri>) -> Unit,
  onImportFolder: (Uri?) -> Unit,
  onRemoveLocalSong: (songId: String) -> Unit,
  onAddSharedSong: (
    title: String,
    artist: String,
    category: String,
    audioUrl: String,
    durationSec: Int,
    coverGradientIndex: Int,
    onDone: () -> Unit,
  ) -> Unit,
  onDeleteSharedSong: (songId: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showAddSharedSongSheet by remember { mutableStateOf(false) }

  val pickAudioFilesLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenMultipleDocuments(),
    onResult = { uris -> if (uris.isNotEmpty()) onImportSongs(uris) },
  )

  val pickFolderLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocumentTree(),
    onResult = { treeUri -> onImportFolder(treeUri) },
  )

  if (showAddSharedSongSheet) {
    AddSharedSongSheet(
      isBusy = isBusy,
      onDismiss = { showAddSharedSongSheet = false },
      onPublish = { title, artist, cat, url, dur, grad ->
        onAddSharedSong(title, artist, cat, url, dur, grad) {
          showAddSharedSongSheet = false
        }
      },
    )
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = 680.dp)
        .fillMaxSize(),
      contentPadding = PaddingValues(bottom = 110.dp),
    ) {
      item(key = "songs_hero") {
        Card(
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = Color.Transparent),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .background(Brush.linearGradient(listOf(TelegramBlue, TelegramCyan)))
              .padding(18.dp),
          ) {
            Column {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.size(46.dp),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Icon(
                        imageVector = Icons.Filled.LibraryMusic,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp),
                      )
                    }
                  }
                  Spacer(modifier = Modifier.width(12.dp))
                  Column {
                    Text(
                      text = "All Songs",
                      style = MaterialTheme.typography.titleLarge,
                      fontWeight = FontWeight.Bold,
                      color = Color.White,
                    )
                    Text(
                      text = "${allSongs.size} playable tracks · Royal & Device",
                      style = MaterialTheme.typography.bodySmall,
                      color = Color.White.copy(alpha = 0.88f),
                    )
                  }
                }

                Button(
                  onClick = onShufflePlayAll,
                  colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = TelegramBlue,
                  ),
                  shape = RoundedCornerShape(50),
                  modifier = Modifier.testTag("shuffle_all_songs_button"),
                ) {
                  Icon(Icons.Filled.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Shuffle", fontWeight = FontWeight.Bold)
                }
              }

              Spacer(modifier = Modifier.height(14.dp))

              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = Color.White.copy(alpha = 0.18f),
                  modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { pickAudioFilesLauncher.launch(arrayOf("audio/*")) }
                    .minimumInteractiveComponentSize()
                    .testTag("pick_device_songs_button"),
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                  ) {
                    Icon(Icons.Filled.AudioFile, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pick Songs", style = MaterialTheme.typography.labelLarge, color = Color.White)
                  }
                }

                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = Color.White.copy(alpha = 0.18f),
                  modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { pickFolderLauncher.launch(null) }
                    .minimumInteractiveComponentSize()
                    .testTag("import_music_folder_button"),
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                  ) {
                    Icon(Icons.Filled.FolderOpen, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("All Folder", style = MaterialTheme.typography.labelLarge, color = Color.White)
                  }
                }
              }

              if (currentUser.isAdmin) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = Color.White.copy(alpha = 0.22f),
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { showAddSharedSongSheet = true }
                    .minimumInteractiveComponentSize()
                    .testTag("admin_add_shared_song_button"),
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                  ) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = "Add Channel Song (Admin · Visible to Everyone)",
                      style = MaterialTheme.typography.labelLarge,
                      color = Color.White,
                    )
                  }
                }
              }
            }
          }
        }
      }

      if (!playbackState.errorMessage.isNullOrBlank()) {
        item {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.errorContainer,
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 4.dp),
          ) {
            Text(
              text = playbackState.errorMessage,
              color = MaterialTheme.colorScheme.onErrorContainer,
              style = MaterialTheme.typography.bodyMedium,
              modifier = Modifier.padding(12.dp),
            )
          }
        }
      }

      item(key = "songs_search_and_cats") {
        Column(modifier = Modifier.fillMaxWidth()) {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Search song title, artist, or vibe…") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
              if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { onSearchQueryChange("") }) {
                  Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                }
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp)
              .testTag("songs_search_input"),
          )

          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
          ) {
            items(CommonsViewModel.SONG_CATEGORIES) { cat ->
              FilterChip(
                selected = selectedCategory == cat,
                onClick = { onSelectCategory(cat) },
                label = { Text(cat) },
                modifier = Modifier.testTag("song_category_$cat"),
              )
            }
          }
        }
      }

      if (filteredSongs.isEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier.padding(24.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.MusicNote,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp),
              )
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = "No matching songs",
                style = MaterialTheme.typography.titleMedium,
              )
              Text(
                text = if (selectedCategory == "My Device") {
                  "Tap \"Pick Songs\" or \"All Folder\" above to load songs from your phone."
                } else {
                  "Try clearing your search or choosing All categories."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      } else {
        items(filteredSongs, key = { it.id }) { song ->
          val isCurrent = playbackState.currentSong?.id == song.id
          val isPlayingThis = isCurrent && playbackState.isPlaying
          val isFav = song.id in favoriteSongIds
          val grad = StatusGradientPresets[song.coverGradientIndex.coerceIn(0, StatusGradientPresets.lastIndex)]

          Column(
            modifier = Modifier
              .fillMaxWidth()
              .background(if (isCurrent) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else Color.Transparent)
              .clickable {
                if (isCurrent) onTogglePlayPause() else onPlaySong(song)
              }
              .testTag("song_row_${song.id}"),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(48.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(Brush.linearGradient(grad)),
                contentAlignment = Alignment.Center,
              ) {
                when {
                  isCurrent && playbackState.isBuffering -> {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                  }
                  isPlayingThis -> {
                    Icon(
                      imageVector = Icons.Filled.GraphicEq,
                      contentDescription = "Playing",
                      tint = Color.White,
                      modifier = Modifier.size(24.dp),
                    )
                  }
                  isCurrent -> {
                    Icon(
                      imageVector = Icons.Filled.Pause,
                      contentDescription = "Paused",
                      tint = Color.White,
                      modifier = Modifier.size(24.dp),
                    )
                  }
                  else -> {
                    Icon(
                      imageVector = Icons.Filled.MusicNote,
                      contentDescription = null,
                      tint = Color.White,
                      modifier = Modifier.size(22.dp),
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.width(12.dp))

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = song.title,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                  color = if (isCurrent) TelegramSkyAccent else MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                  ) {
                    Text(
                      text = when (song.source) {
                        SongSource.BUILTIN_RAW -> "Royal"
                        SongSource.SHARED_REMOTE -> "Channel"
                        SongSource.DEVICE_LOCAL -> "Device"
                      },
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                  }
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "${song.artist} · ${formatDurationClock(song.durationSec)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }

              IconButton(onClick = { onToggleFavorite(song.id) }) {
                Icon(
                  imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                  contentDescription = "Favorite song",
                  tint = if (isFav) Color(0xFFE53935) else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }

              if (song.source == SongSource.DEVICE_LOCAL) {
                IconButton(onClick = { onRemoveLocalSong(song.id) }) {
                  Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = "Remove from list",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              } else if (song.source == SongSource.SHARED_REMOTE && currentUser.isAdmin) {
                IconButton(onClick = { onDeleteSharedSong(song.id) }) {
                  Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = "Delete channel song",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
            HorizontalDivider(
              color = MaterialTheme.colorScheme.outline,
              modifier = Modifier.padding(start = 76.dp),
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddSharedSongSheet(
  isBusy: Boolean,
  onDismiss: () -> Unit,
  onPublish: (
    title: String,
    artist: String,
    category: String,
    audioUrl: String,
    durationSec: Int,
    coverGradientIndex: Int,
  ) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var title by remember { mutableStateOf("") }
  var artist by remember { mutableStateOf("") }
  var category by remember { mutableStateOf(CommonsViewModel.SHARED_SONG_CATEGORIES.first()) }
  var audioUrl by remember { mutableStateOf("") }
  var durationText by remember { mutableStateOf("180") }
  var gradientIndex by remember { mutableIntStateOf(0) }

  val isValid = !isBusy &&
    title.trim().isNotEmpty() &&
    artist.trim().isNotEmpty() &&
    audioUrl.trim().matches(Regex("^https?://.+"))

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 24.dp)
        .navigationBarsPadding(),
    ) {
      Text(
        text = "Add Channel Song",
        style = MaterialTheme.typography.headlineMedium,
      )
      Text(
        text = "Everyone in Royal can stream this track in All Songs",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(14.dp))

      OutlinedTextField(
        value = title,
        onValueChange = { if (it.length <= 100) title = it },
        label = { Text("Song Title") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(modifier = Modifier.height(10.dp))

      OutlinedTextField(
        value = artist,
        onValueChange = { if (it.length <= 80) artist = it },
        label = { Text("Artist / Singer") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(modifier = Modifier.height(10.dp))

      OutlinedTextField(
        value = audioUrl,
        onValueChange = { if (it.length <= 500) audioUrl = it },
        label = { Text("Direct MP3 / Audio Stream URL (https://...)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(modifier = Modifier.height(10.dp))

      OutlinedTextField(
        value = durationText,
        onValueChange = { if (it.all { c -> c.isDigit() } && it.length <= 4) durationText = it },
        label = { Text("Duration (seconds)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(modifier = Modifier.height(10.dp))

      Text("Category", style = MaterialTheme.typography.labelLarge)
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 6.dp),
      ) {
        items(CommonsViewModel.SHARED_SONG_CATEGORIES) { cat ->
          FilterChip(
            selected = category == cat,
            onClick = { category = cat },
            label = { Text(cat) },
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))
      Button(
        onClick = {
          onPublish(
            title,
            artist,
            category,
            audioUrl,
            durationText.toIntOrNull()?.coerceIn(0, 3600) ?: 180,
            gradientIndex,
          )
        },
        enabled = isValid,
        colors = ButtonDefaults.buttonColors(
          containerColor = TelegramSkyAccent,
          contentColor = Color.White,
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp),
      ) {
        Text(if (isBusy) "Publishing…" else "Publish Song to Royal")
      }
    }
  }
}
