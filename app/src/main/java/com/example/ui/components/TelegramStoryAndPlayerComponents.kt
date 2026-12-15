package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.BuildConfig
import com.example.data.media.AudioPlaybackState
import com.example.data.media.RoyalSong
import com.example.data.media.SongSource
import com.example.data.media.StatusMediaHelper
import com.example.data.repository.AppUpdateInfo
import com.example.data.repository.StatusAuthorGroup
import com.example.data.repository.StatusItem
import com.example.data.repository.UserProfile
import com.example.ui.theme.TelegramBlue
import com.example.ui.theme.TelegramCyan
import com.example.ui.theme.TelegramSkyAccent
import com.example.ui.theme.TelegramVerifiedBlue
import kotlinx.coroutines.delay

val StatusGradientPresets: List<List<Color>> = listOf(
  listOf(Color(0xFF1E88E5), Color(0xFF2AABEE)),
  listOf(Color(0xFF5E35B1), Color(0xFF3949AB)),
  listOf(Color(0xFFD81B60), Color(0xFFFB8C00)),
  listOf(Color(0xFF00897B), Color(0xFF43A047)),
  listOf(Color(0xFF17212B), Color(0xFF2B5278)),
  listOf(Color(0xFF8E24AA), Color(0xFF2AABEE)),
)

val MoodEmojiPresets = listOf("✨", "🔥", "❤️", "🎵", "🌙", "🙏", "😎")

fun formatDurationClock(totalSeconds: Int): String {
  val safe = totalSeconds.coerceAtLeast(0)
  val mins = safe / 60
  val secs = safe % 60
  return "%d:%02d".format(mins, secs)
}

@Composable
fun TelegramStoryRingAvatar(
  avatarPath: String?,
  presetIndex: Int,
  accentIndex: Int,
  displayName: String,
  hasActiveStatus: Boolean,
  showAddBadge: Boolean = false,
  size: Dp = 56.dp,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val ringBrush = if (hasActiveStatus) {
    Brush.sweepGradient(
      colors = listOf(
        Color(0xFF2AABEE),
        Color(0xFF3390EC),
        Color(0xFF4CD964),
        Color(0xFF2AABEE),
      )
    )
  } else {
    Brush.linearGradient(
      colors = listOf(
        MaterialTheme.colorScheme.outline,
        MaterialTheme.colorScheme.outline,
      )
    )
  }

  Box(
    modifier = modifier
      .size(size + 8.dp)
      .clip(CircleShape)
      .border(
        width = if (hasActiveStatus) 2.5.dp else 1.5.dp,
        brush = ringBrush,
        shape = CircleShape,
      )
      .padding(4.dp)
      .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    ProfileAvatar(
      avatarPath = avatarPath,
      presetIndex = presetIndex,
      accentIndex = accentIndex,
      displayName = displayName,
      size = size,
    )
    if (showAddBadge) {
      Surface(
        shape = CircleShape,
        color = TelegramSkyAccent,
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.background),
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .size(20.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = "Add status",
            tint = Color.White,
            modifier = Modifier.size(13.dp),
          )
        }
      }
    }
  }
}

@Composable
fun TelegramStoriesStrip(
  currentUser: UserProfile,
  statusGroups: List<StatusAuthorGroup>,
  onOpenMyStatus: (myGroup: StatusAuthorGroup?) -> Unit,
  onAddStatusClick: () -> Unit,
  onOpenGroup: (StatusAuthorGroup) -> Unit,
  modifier: Modifier = Modifier,
) {
  val myGroup = statusGroups.firstOrNull { it.authorId == currentUser.id }
  val otherGroups = statusGroups.filter { it.authorId != currentUser.id }

  Surface(
    color = MaterialTheme.colorScheme.surface,
    modifier = modifier.fillMaxWidth(),
  ) {
    Column {
      LazyRow(
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        item(key = "my_story") {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
              .width(66.dp)
              .testTag("story_ring_my_status"),
          ) {
            TelegramStoryRingAvatar(
              avatarPath = currentUser.avatarPath,
              presetIndex = currentUser.avatarPresetIndex,
              accentIndex = currentUser.avatarAccentIndex,
              displayName = currentUser.displayName,
              hasActiveStatus = myGroup != null,
              showAddBadge = myGroup == null,
              size = 52.dp,
              onClick = {
                if (myGroup != null) onOpenMyStatus(myGroup) else onAddStatusClick()
              },
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = if (myGroup != null) "My Status" else "Add Status",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        items(otherGroups, key = { it.authorId }) { group ->
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
              .width(66.dp)
              .testTag("story_ring_${group.authorUsername}"),
          ) {
            TelegramStoryRingAvatar(
              avatarPath = group.authorAvatarPath,
              presetIndex = group.authorAvatarPresetIndex,
              accentIndex = group.authorAvatarAccentIndex,
              displayName = group.authorDisplayName,
              hasActiveStatus = true,
              size = 52.dp,
              onClick = { onOpenGroup(group) },
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = group.authorDisplayName.substringBefore(" "),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              if (group.isAuthorAdmin) {
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                  imageVector = Icons.Filled.Verified,
                  contentDescription = null,
                  tint = TelegramVerifiedBlue,
                  modifier = Modifier.size(11.dp),
                )
              }
            }
          }
        }
      }
      HorizontalDivider(color = MaterialTheme.colorScheme.outline)
    }
  }
}

@Composable
fun StatusViewerDialog(
  groups: List<StatusAuthorGroup>,
  initialAuthorId: String,
  currentUserId: String,
  isCurrentUserAdmin: Boolean,
  onToggleLike: (statusId: String, currentlyLiked: Boolean) -> Unit,
  onDeleteStatus: (statusId: String) -> Unit,
  onPlayTaggedSong: (songTitle: String) -> Unit,
  onDismiss: () -> Unit,
) {
  var groupIndex by remember(initialAuthorId) {
    mutableIntStateOf(groups.indexOfFirst { it.authorId == initialAuthorId }.coerceAtLeast(0))
  }
  var itemIndex by remember(initialAuthorId) { mutableIntStateOf(0) }
  var progress by remember { mutableStateOf(0f) }
  var isPaused by remember { mutableStateOf(false) }

  val currentGroup = groups.getOrNull(groupIndex)
  val currentStatus = currentGroup?.statuses?.getOrNull(itemIndex)

  LaunchedEffect(groups.size, currentGroup?.statuses?.size) {
    if (currentGroup == null || currentStatus == null) {
      if (groups.isEmpty()) onDismiss()
      else {
        groupIndex = groupIndex.coerceIn(0, groups.lastIndex)
        itemIndex = 0
      }
    }
  }

  LaunchedEffect(groupIndex, itemIndex, isPaused, currentStatus?.id) {
    if (currentStatus == null) return@LaunchedEffect
    progress = 0f
    val stepMs = 50L
    val totalMs = 5000L
    var elapsed = 0L
    while (elapsed < totalMs) {
      delay(stepMs)
      if (!isPaused) {
        elapsed += stepMs
        progress = (elapsed.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
      }
    }
    if (itemIndex < currentGroup.statuses.lastIndex) {
      itemIndex++
    } else if (groupIndex < groups.lastIndex) {
      groupIndex++
      itemIndex = 0
    } else {
      onDismiss()
    }
  }

  if (currentGroup == null || currentStatus == null) return

  val gradient = StatusGradientPresets[currentStatus.bgStyleIndex.coerceIn(0, StatusGradientPresets.lastIndex)]
  val imageBytes = remember(currentStatus.id, currentStatus.imageBase64) {
    StatusMediaHelper.decodeBase64Bytes(currentStatus.imageBase64)
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(Color.Black)
        .pointerInput(currentStatus.id) {
          detectTapGestures(
            onPress = {
              isPaused = true
              tryAwaitRelease()
              isPaused = false
            },
            onTap = { offset ->
              if (offset.x < size.width * 0.35f) {
                if (itemIndex > 0) {
                  itemIndex--
                } else if (groupIndex > 0) {
                  groupIndex--
                  itemIndex = groups[groupIndex].statuses.lastIndex.coerceAtLeast(0)
                }
              } else {
                if (itemIndex < currentGroup.statuses.lastIndex) {
                  itemIndex++
                } else if (groupIndex < groups.lastIndex) {
                  groupIndex++
                  itemIndex = 0
                } else {
                  onDismiss()
                }
              }
            },
          )
        },
    ) {
      if (currentStatus.mediaType == "image" && imageBytes != null) {
        AsyncImage(
          model = imageBytes,
          contentDescription = currentStatus.caption.ifBlank { "Status photo" },
          contentScale = ContentScale.Fit,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(
                  Color.Black.copy(alpha = 0.55f),
                  Color.Transparent,
                  Color.Black.copy(alpha = 0.72f),
                )
              )
            )
        )
      } else {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(colors = gradient)),
          contentAlignment = Alignment.Center,
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 28.dp),
          ) {
            if (!currentStatus.moodEmoji.isNullOrBlank()) {
              Text(
                text = currentStatus.moodEmoji,
                style = MaterialTheme.typography.displaySmall,
              )
              Spacer(modifier = Modifier.height(14.dp))
            }
            Text(
              text = currentStatus.caption,
              style = MaterialTheme.typography.headlineMedium,
              fontWeight = FontWeight.Bold,
              color = Color.White,
              textAlign = TextAlign.Center,
            )
          }
        }
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .statusBarsPadding()
          .padding(horizontal = 14.dp, vertical = 12.dp),
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(4.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          currentGroup.statuses.forEachIndexed { idx, _ ->
            val segProgress = when {
              idx < itemIndex -> 1f
              idx == itemIndex -> progress
              else -> 0f
            }
            LinearProgressIndicator(
              progress = { segProgress },
              color = Color.White,
              trackColor = Color.White.copy(alpha = 0.35f),
              modifier = Modifier
                .weight(1f)
                .height(3.dp)
                .clip(RoundedCornerShape(50)),
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          ProfileAvatar(
            avatarPath = currentGroup.authorAvatarPath,
            presetIndex = currentGroup.authorAvatarPresetIndex,
            accentIndex = currentGroup.authorAvatarAccentIndex,
            displayName = currentGroup.authorDisplayName,
            size = 40.dp,
          )
          Spacer(modifier = Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = currentGroup.authorDisplayName,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              if (currentGroup.isAuthorAdmin) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                  imageVector = Icons.Filled.Verified,
                  contentDescription = "Admin",
                  tint = Color(0xFFA9DBFF),
                  modifier = Modifier.size(16.dp),
                )
              }
            }
            Text(
              text = "@${currentGroup.authorUsername} · ${formatRelativeTime(currentStatus.createdAt)}",
              style = MaterialTheme.typography.labelMedium,
              color = Color.White.copy(alpha = 0.8f),
            )
          }

          if (currentStatus.authorId == currentUserId || isCurrentUserAdmin) {
            IconButton(
              onClick = { onDeleteStatus(currentStatus.id) },
            ) {
              Icon(
                imageVector = Icons.Filled.DeleteOutline,
                contentDescription = "Delete status",
                tint = Color.White,
              )
            }
          }

          IconButton(onClick = onDismiss) {
            Icon(
              imageVector = Icons.Filled.Close,
              contentDescription = "Close status viewer",
              tint = Color.White,
            )
          }
        }
      }

      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 20.dp, vertical = 18.dp),
      ) {
        if (currentStatus.mediaType == "image" && currentStatus.caption.isNotBlank()) {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.Black.copy(alpha = 0.56f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = listOfNotNull(currentStatus.moodEmoji, currentStatus.caption).joinToString(" "),
              style = MaterialTheme.typography.bodyLarge,
              color = Color.White,
              textAlign = TextAlign.Center,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            )
          }
          Spacer(modifier = Modifier.height(10.dp))
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          if (!currentStatus.songTitle.isNullOrBlank()) {
            Surface(
              shape = RoundedCornerShape(50),
              color = Color.White.copy(alpha = 0.18f),
              modifier = Modifier
                .clip(RoundedCornerShape(50))
                .clickable { onPlayTaggedSong(currentStatus.songTitle) },
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.MusicNote,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = currentStatus.songTitle,
                  style = MaterialTheme.typography.labelLarge,
                  color = Color.White,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          } else {
            Spacer(modifier = Modifier.width(8.dp))
          }

          Surface(
            shape = RoundedCornerShape(50),
            color = if (currentStatus.isLikedByMe) Color(0xFFE53935) else Color.White.copy(alpha = 0.2f),
            modifier = Modifier
              .clip(RoundedCornerShape(50))
              .clickable { onToggleLike(currentStatus.id, currentStatus.isLikedByMe) }
              .minimumInteractiveComponentSize(),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
              Icon(
                imageVector = if (currentStatus.isLikedByMe) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = "Like status",
                tint = Color.White,
                modifier = Modifier.size(18.dp),
              )
              if (currentStatus.likeCount > 0) {
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "${currentStatus.likeCount}",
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateStatusSheet(
  availableSongs: List<RoyalSong>,
  initialStartWithPhoto: Boolean = false,
  isBusy: Boolean,
  onDismiss: () -> Unit,
  onPublishStatus: (
    caption: String,
    pickedPhotoUri: Uri?,
    bgStyleIndex: Int,
    moodEmoji: String?,
    songTitle: String?,
  ) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var caption by remember { mutableStateOf("") }
  var pickedUri by remember { mutableStateOf<Uri?>(null) }
  var bgIndex by remember { mutableIntStateOf(0) }
  var selectedMood by remember { mutableStateOf<String?>(null) }
  var selectedSong by remember { mutableStateOf<String?>(null) }

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
    onResult = { uri -> if (uri != null) pickedUri = uri },
  )

  LaunchedEffect(initialStartWithPhoto) {
    if (initialStartWithPhoto) {
      photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }
  }

  val previewGradient = StatusGradientPresets[bgIndex.coerceIn(0, StatusGradientPresets.lastIndex)]
  val canPublish = !isBusy && (pickedUri != null || caption.isNotBlank())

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
        text = "Share Status",
        style = MaterialTheme.typography.headlineMedium,
      )
      Text(
        text = "Visible to everyone in Royal for 24 hours",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(14.dp))

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(170.dp)
          .clip(RoundedCornerShape(20.dp))
          .background(Brush.linearGradient(colors = previewGradient)),
        contentAlignment = Alignment.Center,
      ) {
        if (pickedUri != null) {
          AsyncImage(
            model = pickedUri,
            contentDescription = "Selected status photo",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(Color.Black.copy(alpha = 0.25f)),
          )
        }
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.padding(16.dp),
        ) {
          if (!selectedMood.isNullOrBlank()) {
            Text(text = selectedMood.orEmpty(), style = MaterialTheme.typography.headlineLarge)
            Spacer(modifier = Modifier.height(6.dp))
          }
          Text(
            text = caption.ifBlank {
              if (pickedUri != null) "Photo ready to share" else "Type your status update…"
            },
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            textAlign = TextAlign.Center,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        OutlinedButton(
          onClick = {
            photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
          },
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .testTag("pick_status_photo_button"),
        ) {
          Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (pickedUri == null) "Add Photo" else "Change Photo")
        }
        if (pickedUri != null) {
          OutlinedButton(
            onClick = { pickedUri = null },
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(Icons.Filled.TextFields, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Text Only")
          }
        }
      }

      if (pickedUri == null) {
        Spacer(modifier = Modifier.height(12.dp))
        Text("Card Color", style = MaterialTheme.typography.labelLarge)
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          StatusGradientPresets.forEachIndexed { idx, colors ->
            Box(
              modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(colors = colors))
                .border(
                  width = if (idx == bgIndex) 3.dp else 0.dp,
                  color = if (idx == bgIndex) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                  shape = CircleShape,
                )
                .clickable { bgIndex = idx },
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
      OutlinedTextField(
        value = caption,
        onValueChange = { if (it.length <= 280) caption = it },
        label = { Text(if (pickedUri != null) "Caption (optional)" else "Status text") },
        supportingText = { Text("${caption.length}/280") },
        maxLines = 3,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("status_caption_input"),
      )

      Spacer(modifier = Modifier.height(8.dp))
      Text("Mood Emoji", style = MaterialTheme.typography.labelLarge)
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 6.dp),
      ) {
        items(MoodEmojiPresets) { emoji ->
          FilterChip(
            selected = selectedMood == emoji,
            onClick = { selectedMood = if (selectedMood == emoji) null else emoji },
            label = { Text(emoji) },
          )
        }
      }

      if (availableSongs.isNotEmpty()) {
        Spacer(modifier = Modifier.height(6.dp))
        Text("Tag a Song (optional)", style = MaterialTheme.typography.labelLarge)
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          contentPadding = PaddingValues(vertical = 6.dp),
        ) {
          items(availableSongs.take(12), key = { it.id }) { song ->
            FilterChip(
              selected = selectedSong == song.title,
              onClick = { selectedSong = if (selectedSong == song.title) null else song.title },
              label = { Text("🎵 ${song.title}") },
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      Button(
        onClick = { onPublishStatus(caption, pickedUri, bgIndex, selectedMood, selectedSong) },
        enabled = canPublish,
        colors = ButtonDefaults.buttonColors(
          containerColor = TelegramSkyAccent,
          contentColor = Color.White,
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .testTag("publish_status_button"),
      ) {
        if (isBusy) {
          CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
          Spacer(modifier = Modifier.width(8.dp))
          Text("Sharing…")
        } else {
          Text("Post Status")
        }
      }
    }
  }
}

@Composable
fun TelegramMiniPlayerBar(
  playbackState: AudioPlaybackState,
  onOpenPlayer: () -> Unit,
  onTogglePlayPause: () -> Unit,
  onNext: () -> Unit,
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val song = playbackState.currentSong ?: return
  val progress = if (playbackState.durationMs > 0L) {
    (playbackState.positionMs.toFloat() / playbackState.durationMs.toFloat()).coerceIn(0f, 1f)
  } else 0f

  Surface(
    color = MaterialTheme.colorScheme.surfaceContainer,
    tonalElevation = 2.dp,
    modifier = modifier
      .fillMaxWidth()
      .clickable(onClick = onOpenPlayer)
      .testTag("telegram_mini_player"),
  ) {
    Column {
      HorizontalDivider(color = MaterialTheme.colorScheme.outline)
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 10.dp, vertical = 6.dp),
      ) {
        val grad = StatusGradientPresets[song.coverGradientIndex.coerceIn(0, StatusGradientPresets.lastIndex)]
        Box(
          modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Brush.linearGradient(grad)),
          contentAlignment = Alignment.Center,
        ) {
          if (playbackState.isBuffering) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
          } else {
            Icon(
              imageVector = if (playbackState.isPlaying) Icons.Filled.GraphicEq else Icons.Filled.MusicNote,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(20.dp),
            )
          }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = song.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = song.artist,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        IconButton(onClick = onTogglePlayPause) {
          Icon(
            imageVector = if (playbackState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
            contentDescription = if (playbackState.isPlaying) "Pause" else "Play",
            tint = TelegramSkyAccent,
          )
        }
        IconButton(onClick = onNext) {
          Icon(
            imageVector = Icons.Filled.SkipNext,
            contentDescription = "Next song",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(onClick = onClose) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = "Stop player",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      LinearProgressIndicator(
        progress = { progress },
        color = TelegramCyan,
        trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
        modifier = Modifier
          .fillMaxWidth()
          .height(2.dp),
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingSheet(
  playbackState: AudioPlaybackState,
  favoriteSongIds: Set<String>,
  onToggleFavorite: (songId: String) -> Unit,
  onTogglePlayPause: () -> Unit,
  onSeekTo: (Long) -> Unit,
  onPrevious: () -> Unit,
  onNext: () -> Unit,
  onToggleShuffle: () -> Unit,
  onToggleRepeatOne: () -> Unit,
  onSelectQueueSong: (RoyalSong) -> Unit,
  onDismiss: () -> Unit,
) {
  val song = playbackState.currentSong ?: return
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val grad = StatusGradientPresets[song.coverGradientIndex.coerceIn(0, StatusGradientPresets.lastIndex)]
  val infiniteTransition = rememberInfiniteTransition(label = "disc_spin")
  val rotation by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 8000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "disc_angle",
  )

  val durationMs = playbackState.durationMs.coerceAtLeast(1000L)
  val currentSec = (playbackState.positionMs / 1000L).toInt()
  val totalSec = (durationMs / 1000L).toInt()
  val isFav = song.id in favoriteSongIds

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 24.dp)
        .padding(bottom = 28.dp)
        .navigationBarsPadding(),
    ) {
      Box(
        modifier = Modifier
          .size(210.dp)
          .clip(RoundedCornerShape(28.dp))
          .background(Brush.linearGradient(grad)),
        contentAlignment = Alignment.Center,
      ) {
        Surface(
          shape = CircleShape,
          color = Color.White.copy(alpha = 0.2f),
          modifier = Modifier
            .size(116.dp)
            .rotate(if (playbackState.isPlaying) rotation else 0f),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Filled.MusicNote,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(54.dp),
            )
          }
        }
        Surface(
          shape = RoundedCornerShape(50),
          color = Color.Black.copy(alpha = 0.34f),
          modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = 14.dp),
        ) {
          Text(
            text = when (song.source) {
              SongSource.BUILTIN_RAW -> "Royal Mix · ${song.category}"
              SongSource.SHARED_REMOTE -> "Channel Song · ${song.category}"
              SongSource.DEVICE_LOCAL -> "My Device Audio"
            },
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = song.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = song.artist,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        IconButton(onClick = { onToggleFavorite(song.id) }) {
          Icon(
            imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
            contentDescription = "Favorite song",
            tint = if (isFav) Color(0xFFE53935) else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      Slider(
        value = playbackState.positionMs.toFloat().coerceIn(0f, durationMs.toFloat()),
        onValueChange = { onSeekTo(it.toLong()) },
        valueRange = 0f..durationMs.toFloat(),
        colors = SliderDefaults.colors(
          thumbColor = TelegramSkyAccent,
          activeTrackColor = TelegramSkyAccent,
        ),
        modifier = Modifier.fillMaxWidth(),
      )
      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = formatDurationClock(currentSec),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = formatDurationClock(totalSec),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly,
        modifier = Modifier.fillMaxWidth(),
      ) {
        IconButton(onClick = onToggleShuffle) {
          Icon(
            imageVector = Icons.Filled.Shuffle,
            contentDescription = "Shuffle",
            tint = if (playbackState.shuffleEnabled) TelegramSkyAccent else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(onClick = onPrevious, modifier = Modifier.size(48.dp)) {
          Icon(
            imageVector = Icons.Filled.SkipPrevious,
            contentDescription = "Previous",
            modifier = Modifier.size(34.dp),
          )
        }
        Surface(
          shape = CircleShape,
          color = TelegramSkyAccent,
          modifier = Modifier.size(64.dp),
        ) {
          IconButton(onClick = onTogglePlayPause) {
            if (playbackState.isBuffering) {
              CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 2.5.dp, color = Color.White)
            } else {
              Icon(
                imageVector = if (playbackState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = if (playbackState.isPlaying) "Pause" else "Play",
                tint = Color.White,
                modifier = Modifier.size(34.dp),
              )
            }
          }
        }
        IconButton(onClick = onNext, modifier = Modifier.size(48.dp)) {
          Icon(
            imageVector = Icons.Filled.SkipNext,
            contentDescription = "Next",
            modifier = Modifier.size(34.dp),
          )
        }
        IconButton(onClick = onToggleRepeatOne) {
          Icon(
            imageVector = Icons.Filled.RepeatOne,
            contentDescription = "Repeat one",
            tint = if (playbackState.repeatOne) TelegramSkyAccent else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (playbackState.queue.size > 1) {
        Spacer(modifier = Modifier.height(18.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        Spacer(modifier = Modifier.height(12.dp))
        Text(
          text = "Up Next (${playbackState.queue.size} songs)",
          style = MaterialTheme.typography.titleMedium,
          modifier = Modifier.align(Alignment.Start),
        )
        Spacer(modifier = Modifier.height(8.dp))
        playbackState.queue.take(8).forEach { qSong ->
          val active = qSong.id == song.id
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else Color.Transparent)
              .clickable { onSelectQueueSong(qSong) }
              .padding(horizontal = 10.dp, vertical = 8.dp),
          ) {
            Icon(
              imageVector = if (active && playbackState.isPlaying) Icons.Filled.GraphicEq else Icons.Filled.MusicNote,
              contentDescription = null,
              tint = if (active) TelegramSkyAccent else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = qSong.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = qSong.artist,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Text(
              text = formatDurationClock(qSong.durationSec),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppUpdateSheet(
  latestAppUpdate: AppUpdateInfo?,
  isAdmin: Boolean,
  isBusy: Boolean,
  onPublishUpdate: (
    versionCode: Int,
    versionName: String,
    releaseNotes: String,
    downloadUrl: String,
  ) -> Unit,
  onClearUpdate: () -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  val currentVersionCode = BuildConfig.VERSION_CODE
  val currentVersionName = BuildConfig.VERSION_NAME
  val hasNewerUpdate = latestAppUpdate != null && latestAppUpdate.versionCode > currentVersionCode

  var versionCodeText by remember(latestAppUpdate?.versionCode) {
    mutableStateOf((latestAppUpdate?.versionCode ?: (currentVersionCode + 1)).toString())
  }
  var versionNameText by remember(latestAppUpdate?.versionName) {
    mutableStateOf(latestAppUpdate?.versionName ?: "1.1")
  }
  var downloadUrlText by remember(latestAppUpdate?.downloadUrl) {
    mutableStateOf(latestAppUpdate?.downloadUrl ?: "")
  }
  var releaseNotesText by remember(latestAppUpdate?.releaseNotes) {
    mutableStateOf(latestAppUpdate?.releaseNotes ?: "")
  }
  var openLinkError by remember { mutableStateOf<String?>(null) }

  val parsedVersionCode = versionCodeText.trim().toIntOrNull()
  val cleanUrl = downloadUrlText.trim()
  val isFormValid = !isBusy &&
    parsedVersionCode != null &&
    parsedVersionCode in 1..999_999 &&
    versionNameText.trim().isNotBlank() &&
    versionNameText.trim().length <= 32 &&
    cleanUrl.length in 10..500 &&
    cleanUrl.matches(Regex("^https?://.+"))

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
      Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
          shape = CircleShape,
          color = TelegramSkyAccent.copy(alpha = 0.14f),
          modifier = Modifier.size(44.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Filled.SystemUpdate,
              contentDescription = null,
              tint = TelegramSkyAccent,
            )
          }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
          Text(
            text = "Royal App Update",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Installed: v$currentVersionName (Build $currentVersionCode)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          if (latestAppUpdate != null) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = "Latest Release: v${latestAppUpdate.versionName}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
              )
              Surface(
                shape = RoundedCornerShape(50),
                color = if (hasNewerUpdate) {
                  TelegramSkyAccent.copy(alpha = 0.16f)
                } else {
                  Color(0xFF4CAF50).copy(alpha = 0.16f)
                },
              ) {
                Text(
                  text = if (hasNewerUpdate) "UPDATE AVAILABLE" else "UP TO DATE",
                  style = MaterialTheme.typography.labelSmall,
                  color = if (hasNewerUpdate) TelegramSkyAccent else Color(0xFF2E7D32),
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Build ${latestAppUpdate.versionCode}",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (latestAppUpdate.releaseNotes.isNotBlank()) {
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = latestAppUpdate.releaseNotes,
                style = MaterialTheme.typography.bodyMedium,
              )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Button(
              onClick = {
                openLinkError = null
                runCatching {
                  val intent = Intent(Intent.ACTION_VIEW, Uri.parse(latestAppUpdate.downloadUrl))
                  context.startActivity(intent)
                }.onFailure {
                  openLinkError = "Could not open update link in browser."
                }
              },
              colors = ButtonDefaults.buttonColors(
                containerColor = TelegramSkyAccent,
                contentColor = Color.White,
              ),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("download_app_update_button"),
            ) {
              Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(if (hasNewerUpdate) "Download Update (v${latestAppUpdate.versionName})" else "Open Download Link")
            }

            if (openLinkError != null) {
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = openLinkError.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
              )
            }
          } else {
            Text(
              text = "You're on the current Royal build (v$currentVersionName).",
              style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = if (isAdmin) {
                "Publish a direct https:// APK link below to notify everyone inside Royal."
              } else {
                "When the Royal Admin posts a new APK release link, it will appear right here."
              },
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      if (isAdmin) {
        Spacer(modifier = Modifier.height(18.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        Spacer(modifier = Modifier.height(14.dp))

        Text(
          text = "Publish Direct Update Link (Admin)",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = "Share your GitHub Releases / Drive APK link so every member sees an Update button in Royal.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(12.dp))
        Row(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          OutlinedTextField(
            value = versionCodeText,
            onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) versionCodeText = it },
            label = { Text("Version Code") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier
              .weight(1f)
              .testTag("update_version_code_input"),
          )
          OutlinedTextField(
            value = versionNameText,
            onValueChange = { if (it.length <= 32) versionNameText = it },
            label = { Text("Version Name") },
            singleLine = true,
            modifier = Modifier
              .weight(1f)
              .testTag("update_version_name_input"),
          )
        }

        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
          value = downloadUrlText,
          onValueChange = { if (it.length <= 500) downloadUrlText = it },
          label = { Text("APK Download URL (https://...)") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("update_download_url_input"),
        )

        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
          value = releaseNotesText,
          onValueChange = { if (it.length <= 300) releaseNotesText = it },
          label = { Text("What's New (optional)") },
          maxLines = 3,
          supportingText = { Text("${releaseNotesText.length}/300") },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("update_release_notes_input"),
        )

        Spacer(modifier = Modifier.height(12.dp))
        Button(
          onClick = {
            val code = parsedVersionCode ?: return@Button
            onPublishUpdate(code, versionNameText.trim(), releaseNotesText.trim(), cleanUrl)
          },
          enabled = isFormValid,
          colors = ButtonDefaults.buttonColors(
            containerColor = TelegramBlue,
            contentColor = Color.White,
          ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("publish_app_update_button"),
        ) {
          if (isBusy) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Publishing…")
          } else {
            Text("Publish Update to Everyone")
          }
        }

        if (latestAppUpdate != null) {
          Spacer(modifier = Modifier.height(6.dp))
          TextButton(
            onClick = onClearUpdate,
            enabled = !isBusy,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("clear_app_update_button"),
          ) {
            Text(
              text = "Clear Update Notice",
              color = MaterialTheme.colorScheme.error,
            )
          }
        }
      }
    }
  }
}
