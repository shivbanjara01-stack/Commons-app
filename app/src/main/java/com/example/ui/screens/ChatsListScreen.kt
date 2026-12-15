package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.repository.AppUpdateInfo
import com.example.data.repository.FeedPost
import com.example.data.repository.MemberSummary
import com.example.data.repository.StatusAuthorGroup
import com.example.data.repository.UserProfile
import com.example.ui.components.ProfileAvatar
import com.example.ui.components.TelegramChannelAvatar
import com.example.ui.components.TelegramStoriesStrip
import com.example.ui.components.formatMessageClock
import com.example.ui.theme.TelegramSkyAccent
import com.example.ui.theme.TelegramVerifiedBlue

@Composable
fun ChatsListScreen(
  currentUser: UserProfile,
  statusGroups: List<StatusAuthorGroup>,
  latestBroadcast: FeedPost?,
  totalBroadcastCount: Int,
  members: List<MemberSummary>,
  currentUserId: String,
  isChannelSelected: Boolean,
  latestAppUpdate: AppUpdateInfo? = null,
  onOpenChannel: () -> Unit,
  onSelectMember: (MemberSummary) -> Unit,
  onOpenStatusViewer: (authorId: String) -> Unit,
  onAddStatus: () -> Unit,
  onOpenAppUpdate: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
  ) {
    item(key = "telegram_stories_strip") {
      TelegramStoriesStrip(
        currentUser = currentUser,
        statusGroups = statusGroups,
        onOpenMyStatus = { group ->
          if (group != null) onOpenStatusViewer(group.authorId) else onAddStatus()
        },
        onAddStatusClick = onAddStatus,
        onOpenGroup = { group -> onOpenStatusViewer(group.authorId) },
      )
    }

    if (latestAppUpdate != null && latestAppUpdate.versionCode > BuildConfig.VERSION_CODE) {
      item(key = "app_update_banner") {
        Surface(
          color = TelegramSkyAccent.copy(alpha = 0.12f),
          modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenAppUpdate)
            .testTag("chats_update_banner"),
        ) {
          Column {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
              Surface(
                shape = CircleShape,
                color = TelegramSkyAccent,
                modifier = Modifier.size(36.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Filled.SystemUpdate,
                    contentDescription = "Update available",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Update Available · v${latestAppUpdate.versionName}",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = TelegramSkyAccent,
                )
                Text(
                  text = latestAppUpdate.releaseNotes.ifBlank { "Tap to download the latest Royal APK" },
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Surface(
                shape = RoundedCornerShape(50),
                color = TelegramSkyAccent,
              ) {
                Text(
                  text = "Update",
                  style = MaterialTheme.typography.labelMedium,
                  color = Color.White,
                  fontWeight = FontWeight.SemiBold,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
              }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
          }
        }
      }
    }

    item(key = "pinned_royal_channel") {
      val rowBg = if (isChannelSelected) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
      } else {
        MaterialTheme.colorScheme.background
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(rowBg)
          .clickable(onClick = onOpenChannel)
          .testTag("royal_channel_row"),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
          TelegramChannelAvatar(size = 54.dp)
          Spacer(modifier = Modifier.width(14.dp))
          Column(modifier = Modifier.weight(1f)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
              ) {
                Text(
                  text = "Royal",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.width(5.dp))
                Icon(
                  imageVector = Icons.Filled.Verified,
                  contentDescription = "Verified Official Channel",
                  tint = TelegramVerifiedBlue,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                  shape = RoundedCornerShape(4.dp),
                  color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                ) {
                  Text(
                    text = "CHANNEL",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                  )
                }
              }

              Text(
                text = latestBroadcast?.let { formatMessageClock(it.createdAt) } ?: "Open",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = if (latestBroadcast != null) {
                  "Admin: ${latestBroadcast.content}"
                } else {
                  "Official Royal broadcasts • Open to everyone"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Filled.PushPin,
                  contentDescription = "Pinned channel",
                  tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                  modifier = Modifier.size(15.dp),
                )
                if (totalBroadcastCount > 0) {
                  Spacer(modifier = Modifier.width(6.dp))
                  Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                  ) {
                    Text(
                      text = "$totalBroadcastCount",
                      style = MaterialTheme.typography.labelSmall,
                      color = Color.White,
                      modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                  }
                }
              }
            }
          }
        }
        HorizontalDivider(
          color = MaterialTheme.colorScheme.outline,
          modifier = Modifier.padding(start = 84.dp),
        )
      }
    }

    item(key = "members_header") {
      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = "Members (${members.size}) · No friend requests needed",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.SemiBold,
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
      }
    }

    items(members, key = { it.id }) { member ->
      val isYou = member.id == currentUserId
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { onSelectMember(member) }
          .testTag("chat_member_${member.username}"),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
          ProfileAvatar(
            avatarPath = member.avatarPath,
            presetIndex = member.avatarPresetIndex,
            accentIndex = member.avatarAccentIndex,
            displayName = member.displayName,
            size = 48.dp,
          )
          Spacer(modifier = Modifier.width(14.dp))
          Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = member.displayName,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              if (member.isAdmin) {
                Spacer(modifier = Modifier.width(5.dp))
                Icon(
                  imageVector = Icons.Filled.Verified,
                  contentDescription = "Admin",
                  tint = TelegramVerifiedBlue,
                  modifier = Modifier.size(15.dp),
                )
              }
              if (isYou) {
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "(You)",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = member.bio.ifBlank {
                if (member.isAdmin) "Royal Channel Admin · Sends broadcasts to everyone"
                else "@${member.username} · Receives all Royal broadcasts"
              },
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        HorizontalDivider(
          color = MaterialTheme.colorScheme.outline,
          modifier = Modifier.padding(start = 78.dp),
        )
      }
    }

    item { Spacer(modifier = Modifier.height(80.dp)) }
  }
}
