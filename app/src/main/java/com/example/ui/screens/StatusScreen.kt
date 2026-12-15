package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.media.StatusMediaHelper
import com.example.data.repository.StatusAuthorGroup
import com.example.data.repository.StatusItem
import com.example.data.repository.UserProfile
import com.example.ui.UiState
import com.example.ui.components.StatusGradientPresets
import com.example.ui.components.TelegramStoriesStrip
import com.example.ui.components.TelegramStoryRingAvatar
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.TelegramSkyAccent
import com.example.ui.theme.TelegramVerifiedBlue

@Composable
fun StatusScreen(
  currentUser: UserProfile,
  statusesState: UiState<List<StatusItem>>,
  statusGroups: List<StatusAuthorGroup>,
  onCreateTextStatus: () -> Unit,
  onCreatePhotoStatus: () -> Unit,
  onOpenStatusGroup: (authorId: String) -> Unit,
  onToggleStatusLike: (statusId: String, currentlyLiked: Boolean) -> Unit,
  onDeleteStatus: (statusId: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val myGroup = remember(statusGroups, currentUser.id) {
    statusGroups.firstOrNull { it.authorId == currentUser.id }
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
      contentPadding = PaddingValues(bottom = 96.dp),
    ) {
      if (statusGroups.isNotEmpty()) {
        item(key = "stories_strip") {
          TelegramStoriesStrip(
            currentUser = currentUser,
            statusGroups = statusGroups,
            onOpenMyStatus = { group ->
              if (group != null) onOpenStatusGroup(group.authorId) else onCreateTextStatus()
            },
            onAddStatusClick = onCreateTextStatus,
            onOpenGroup = { group -> onOpenStatusGroup(group.authorId) },
          )
        }
      }

      item(key = "my_status_card") {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
          ),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  if (myGroup != null) onOpenStatusGroup(myGroup.authorId) else onCreateTextStatus()
                },
            ) {
              TelegramStoryRingAvatar(
                avatarPath = currentUser.avatarPath,
                presetIndex = currentUser.avatarPresetIndex,
                accentIndex = currentUser.avatarAccentIndex,
                displayName = currentUser.displayName,
                hasActiveStatus = myGroup != null,
                showAddBadge = myGroup == null,
                size = 54.dp,
                onClick = {
                  if (myGroup != null) onOpenStatusGroup(myGroup.authorId) else onCreateTextStatus()
                },
              )
              Spacer(modifier = Modifier.width(14.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "My Status",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = if (myGroup != null) {
                    "${myGroup.statuses.size} active update${if (myGroup.statuses.size == 1) "" else "s"} · Tap to view"
                  } else {
                    "Share a text card or photo status with everyone"
                  },
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Button(
                onClick = onCreateTextStatus,
                colors = ButtonDefaults.buttonColors(
                  containerColor = TelegramSkyAccent,
                  contentColor = Color.White,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                  .weight(1f)
                  .minimumInteractiveComponentSize()
                  .testTag("create_text_status_button"),
              ) {
                Icon(Icons.Filled.TextFields, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Text Status")
              }
              OutlinedButton(
                onClick = onCreatePhotoStatus,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                  .weight(1f)
                  .minimumInteractiveComponentSize()
                  .testTag("create_photo_status_button"),
              ) {
                Icon(Icons.Filled.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Photo Status")
              }
            }
          }
        }
      }

      when (statusesState) {
        UiState.Loading -> {
          item {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
              contentAlignment = Alignment.Center,
            ) {
              CircularProgressIndicator()
            }
          }
        }

        is UiState.Error -> {
          item {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.errorContainer,
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            ) {
              Text(
                text = statusesState.message,
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(16.dp),
              )
            }
          }
        }

        is UiState.Success -> {
          val statuses = statusesState.data
          item(key = "recent_updates_header") {
            Surface(
              color = MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = "Recent Updates (${statuses.size}) · Last 24 hours",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
              )
            }
          }

          if (statuses.isEmpty()) {
            item {
              Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(16.dp),
              ) {
                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  modifier = Modifier.padding(28.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.AddCircleOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(44.dp),
                  )
                  Spacer(modifier = Modifier.height(10.dp))
                  Text(
                    text = "No active statuses yet",
                    style = MaterialTheme.typography.titleMedium,
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = "Be the first to share a 24-hour Status with everyone in Royal.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                  )
                }
              }
            }
          } else {
            items(statuses, key = { it.id }) { status ->
              StatusListRow(
                status = status,
                canDelete = status.authorId == currentUser.id || currentUser.isAdmin,
                onOpen = { onOpenStatusGroup(status.authorId) },
                onLike = { onToggleStatusLike(status.id, status.isLikedByMe) },
                onDelete = { onDeleteStatus(status.id) },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun StatusListRow(
  status: StatusItem,
  canDelete: Boolean,
  onOpen: () -> Unit,
  onLike: () -> Unit,
  onDelete: () -> Unit,
) {
  val gradient = StatusGradientPresets[status.bgStyleIndex.coerceIn(0, StatusGradientPresets.lastIndex)]
  val imageBytes = remember(status.id, status.imageBase64) {
    StatusMediaHelper.decodeBase64Bytes(status.imageBase64)
  }

  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
    ),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 6.dp)
      .clickable(onClick = onOpen)
      .testTag("status_card_${status.id}"),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
    ) {
      Box(
        modifier = Modifier
          .size(64.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(Brush.linearGradient(gradient)),
        contentAlignment = Alignment.Center,
      ) {
        if (status.mediaType == "image" && imageBytes != null) {
          AsyncImage(
            model = imageBytes,
            contentDescription = status.caption.ifBlank { "Status photo" },
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        } else {
          Text(
            text = status.moodEmoji ?: status.caption.take(2),
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
          )
        }
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = status.authorDisplayName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (status.isAuthorAdmin) {
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
              imageVector = Icons.Filled.Verified,
              contentDescription = "Admin",
              tint = TelegramVerifiedBlue,
              modifier = Modifier.size(15.dp),
            )
          }
        }
        if (status.caption.isNotBlank()) {
          Text(
            text = status.caption,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = formatRelativeTime(status.createdAt),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          if (!status.songTitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
              imageVector = Icons.Filled.MusicNote,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(12.dp),
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
              text = status.songTitle,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      Column(horizontalAlignment = Alignment.End) {
        IconButton(onClick = onLike) {
          Icon(
            imageVector = if (status.isLikedByMe) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
            contentDescription = "Like status",
            tint = if (status.isLikedByMe) Color(0xFFE53935) else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        if (status.likeCount > 0) {
          Text(
            text = "${status.likeCount}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 14.dp),
          )
        }
        if (canDelete) {
          IconButton(onClick = onDelete) {
            Icon(
              imageVector = Icons.Filled.DeleteOutline,
              contentDescription = "Delete status",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}
