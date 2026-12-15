package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.repository.FeedPost
import com.example.data.repository.UserProfile
import com.example.ui.theme.TelegramBlue
import com.example.ui.theme.TelegramBubbleInLight
import com.example.ui.theme.TelegramBubbleOutLight
import com.example.ui.theme.TelegramChatBgLight
import com.example.ui.theme.TelegramChatPatternLight
import com.example.ui.theme.TelegramCyan
import com.example.ui.theme.TelegramNightBubbleIn
import com.example.ui.theme.TelegramNightBubbleOut
import com.example.ui.theme.TelegramNightChatBg
import com.example.ui.theme.TelegramNightChatPattern
import com.example.ui.theme.TelegramNightHeader
import com.example.ui.theme.TelegramTimestampOutLight
import com.example.ui.theme.TelegramVerifiedBlue
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun formatMessageClock(timestampMillis: Long): String {
  return SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(timestampMillis))
}

fun formatChatDateHeader(timestampMillis: Long): String {
  val now = Calendar.getInstance()
  val target = Calendar.getInstance().apply { timeInMillis = timestampMillis }
  return when {
    now.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
      now.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR) -> "Today"
    now.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
      now.get(Calendar.DAY_OF_YEAR) - target.get(Calendar.DAY_OF_YEAR) == 1 -> "Yesterday"
    now.get(Calendar.YEAR) == target.get(Calendar.YEAR) ->
      SimpleDateFormat("MMMM d", Locale.getDefault()).format(Date(timestampMillis))
    else ->
      SimpleDateFormat("MMMM d, yyyy", Locale.getDefault()).format(Date(timestampMillis))
  }
}

@Composable
fun TelegramChannelAvatar(
  size: Dp = 48.dp,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .size(size)
      .clip(CircleShape)
      .background(
        Brush.linearGradient(
          colors = listOf(TelegramCyan, TelegramBlue),
        )
      ),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = Icons.Filled.Campaign,
      contentDescription = "Royal Official Channel",
      tint = Color.White,
      modifier = Modifier.size(size * 0.56f),
    )
  }
}

@Composable
fun TelegramDoodleWallpaper(
  isDarkTheme: Boolean = isSystemInDarkTheme(),
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  val bgColor = if (isDarkTheme) TelegramNightChatBg else TelegramChatBgLight
  val patternColor = if (isDarkTheme) TelegramNightChatPattern else TelegramChatPatternLight

  Box(
    modifier = modifier
      .background(bgColor)
      .drawBehind {
        val step = 64.dp.toPx()
        val stroke = 1.4.dp.toPx()
        val cols = (size.width / step).toInt() + 2
        val rows = (size.height / step).toInt() + 2

        for (r in 0..rows) {
          for (c in 0..cols) {
            val offsetX = if (r % 2 == 0) 0f else step * 0.5f
            val cx = c * step + offsetX
            val cy = r * step
            when ((r + c) % 4) {
              0 -> drawCircle(
                color = patternColor.copy(alpha = 0.55f),
                radius = 7.dp.toPx(),
                center = Offset(cx, cy),
                style = Stroke(width = stroke),
              )
              1 -> drawCircle(
                color = patternColor.copy(alpha = 0.42f),
                radius = 3.5.dp.toPx(),
                center = Offset(cx + 8.dp.toPx(), cy - 6.dp.toPx()),
              )
              2 -> {
                val rPx = 8.dp.toPx()
                drawLine(
                  color = patternColor.copy(alpha = 0.45f),
                  start = Offset(cx - rPx, cy),
                  end = Offset(cx + rPx, cy),
                  strokeWidth = stroke,
                )
                drawLine(
                  color = patternColor.copy(alpha = 0.45f),
                  start = Offset(cx, cy - rPx),
                  end = Offset(cx, cy + rPx),
                  strokeWidth = stroke,
                )
              }
              else -> drawArc(
                color = patternColor.copy(alpha = 0.48f),
                startAngle = 20f,
                sweepAngle = 220f,
                useCenter = false,
                topLeft = Offset(cx - 7.dp.toPx(), cy - 7.dp.toPx()),
                size = androidx.compose.ui.geometry.Size(14.dp.toPx(), 14.dp.toPx()),
                style = Stroke(width = stroke),
              )
            }
          }
        }
      },
  ) {
    content()
  }
}

@Composable
fun TelegramDatePill(dateLabel: String) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 8.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(50),
      color = Color.Black.copy(alpha = 0.28f),
    ) {
      Text(
        text = dateLabel,
        style = MaterialTheme.typography.labelMedium,
        color = Color.White,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
      )
    }
  }
}

@Composable
fun TelegramMessageBubble(
  post: FeedPost,
  isOutgoing: Boolean,
  canDelete: Boolean,
  isDarkTheme: Boolean = isSystemInDarkTheme(),
  onAuthorClick: () -> Unit,
  onLikeClick: () -> Unit,
  onDeleteClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val bubbleColor = when {
    isOutgoing && isDarkTheme -> TelegramNightBubbleOut
    isOutgoing -> TelegramBubbleOutLight
    isDarkTheme -> TelegramNightBubbleIn
    else -> TelegramBubbleInLight
  }

  val bubbleShape = if (isOutgoing) {
    RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 4.dp)
  } else {
    RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 4.dp, bottomEnd = 16.dp)
  }

  val likeColor by animateColorAsState(
    targetValue = if (post.isLikedByMe) Color(0xFFE53935) else MaterialTheme.colorScheme.onSurfaceVariant,
    animationSpec = spring(),
    label = "tg_like_color",
  )

  val timestampColor = if (isOutgoing && !isDarkTheme) {
    TelegramTimestampOutLight
  } else {
    MaterialTheme.colorScheme.onSurfaceVariant
  }

  Box(
    modifier = modifier.fillMaxWidth(),
    contentAlignment = if (isOutgoing) Alignment.CenterEnd else Alignment.CenterStart,
  ) {
    Surface(
      shape = bubbleShape,
      color = bubbleColor,
      tonalElevation = 1.dp,
      shadowElevation = 1.5.dp,
      border = if (isDarkTheme) BorderStroke(0.5.dp, Color.White.copy(alpha = 0.06f)) else null,
      modifier = Modifier.widthIn(min = 180.dp, max = 330.dp),
    ) {
      Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .weight(1f, fill = false)
              .clickable(onClick = onAuthorClick),
          ) {
            Text(
              text = post.authorDisplayName,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.SemiBold,
              color = if (isDarkTheme) Color(0xFF6AB3F3) else Color(0xFF168ACD),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
              imageVector = Icons.Filled.Verified,
              contentDescription = "Verified Admin",
              tint = TelegramVerifiedBlue,
              modifier = Modifier.size(14.dp),
            )
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
              shape = RoundedCornerShape(50),
              color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
            ) {
              Text(
                text = "#${post.topic}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
              )
            }

            if (canDelete) {
              IconButton(
                onClick = onDeleteClick,
                modifier = Modifier.size(28.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.DeleteOutline,
                  contentDescription = "Delete broadcast",
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(17.dp),
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
          text = post.content,
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Surface(
            shape = RoundedCornerShape(50),
            color = if (post.isLikedByMe) {
              Color(0xFFE53935).copy(alpha = 0.14f)
            } else {
              MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
            },
            modifier = Modifier
              .clip(RoundedCornerShape(50))
              .clickable(onClick = onLikeClick),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
              Icon(
                imageVector = if (post.isLikedByMe) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = if (post.isLikedByMe) "Unlike message" else "Like message",
                tint = likeColor,
                modifier = Modifier.size(14.dp),
              )
              if (post.likeCount > 0) {
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = "${post.likeCount}",
                  style = MaterialTheme.typography.labelSmall,
                  color = likeColor,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = formatMessageClock(post.createdAt),
              style = MaterialTheme.typography.labelSmall,
              color = timestampColor,
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
              imageVector = Icons.Filled.DoneAll,
              contentDescription = "Delivered to all members",
              tint = if (isDarkTheme) Color(0xFF6AB3F3) else TelegramTimestampOutLight,
              modifier = Modifier.size(14.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
fun TelegramDrawerContent(
  currentUser: UserProfile,
  currentRoute: String,
  broadcastCount: Int,
  statusCount: Int,
  songsCount: Int,
  memberCount: Int,
  hasAppUpdate: Boolean = false,
  currentVersionName: String = "1.0",
  isDarkTheme: Boolean,
  onToggleTheme: () -> Unit,
  onNavigate: (String) -> Unit,
  onOpenAppUpdate: () -> Unit = {},
  onSignOut: () -> Unit,
) {
  val headerBg = if (isDarkTheme) TelegramNightHeader else TelegramBlue

  ModalDrawerSheet(
    modifier = Modifier.widthIn(max = 304.dp),
  ) {
    Column(modifier = Modifier.fillMaxHeight()) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(headerBg)
          .statusBarsPadding()
          .padding(horizontal = 18.dp, vertical = 18.dp),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
          ) {
            ProfileAvatar(
              avatarPath = currentUser.avatarPath,
              presetIndex = currentUser.avatarPresetIndex,
              accentIndex = currentUser.avatarAccentIndex,
              displayName = currentUser.displayName,
              size = 62.dp,
              onClick = { onNavigate("profile") },
            )
            IconButton(
              onClick = onToggleTheme,
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(
                imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                contentDescription = if (isDarkTheme) "Switch to Day theme" else "Switch to Night theme",
                tint = Color.White,
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = currentUser.displayName,
              style = MaterialTheme.typography.titleMedium,
              color = Color.White,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            if (currentUser.isAdmin) {
              Spacer(modifier = Modifier.width(6.dp))
              Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = "Admin",
                tint = Color(0xFFA9DBFF),
                modifier = Modifier.size(16.dp),
              )
            }
          }
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "@${currentUser.username}" + if (currentUser.isAdmin) " · Admin" else " · Member",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.82f),
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      DrawerNavRow(
        label = "Chats",
        icon = Icons.Filled.Forum,
        selected = currentRoute == "chats",
        badgeText = if (broadcastCount > 0) "$broadcastCount" else null,
        onClick = { onNavigate("chats") },
      )
      DrawerNavRow(
        label = "Royal Channel",
        icon = Icons.Filled.Campaign,
        selected = currentRoute == "channel",
        badgeText = null,
        onClick = { onNavigate("channel") },
      )
      DrawerNavRow(
        label = "Status",
        icon = Icons.Filled.AutoAwesome,
        selected = currentRoute == "status",
        badgeText = if (statusCount > 0) "$statusCount" else null,
        onClick = { onNavigate("status") },
      )
      DrawerNavRow(
        label = "All Songs",
        icon = Icons.Filled.LibraryMusic,
        selected = currentRoute == "songs",
        badgeText = if (songsCount > 0) "$songsCount" else null,
        onClick = { onNavigate("songs") },
      )
      DrawerNavRow(
        label = "Contacts",
        icon = Icons.Filled.Groups,
        selected = currentRoute == "people",
        badgeText = "$memberCount",
        onClick = { onNavigate("people") },
      )
      DrawerNavRow(
        label = "My Profile & Bio",
        icon = Icons.Filled.Person,
        selected = currentRoute == "profile",
        badgeText = null,
        onClick = { onNavigate("profile") },
      )
      DrawerNavRow(
        label = "App Update",
        icon = Icons.Filled.SystemUpdate,
        selected = false,
        badgeText = if (hasAppUpdate) "NEW" else "v$currentVersionName",
        onClick = onOpenAppUpdate,
      )

      Spacer(modifier = Modifier.height(8.dp))
      HorizontalDivider(color = MaterialTheme.colorScheme.outline)
      Spacer(modifier = Modifier.height(8.dp))

      DrawerNavRow(
        label = "Sign Out",
        icon = Icons.AutoMirrored.Filled.Logout,
        selected = false,
        badgeText = null,
        onClick = onSignOut,
      )
    }
  }
}

@Composable
private fun DrawerNavRow(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  badgeText: String?,
  onClick: () -> Unit,
) {
  NavigationDrawerItem(
    label = { Text(label, style = MaterialTheme.typography.titleMedium) },
    icon = { Icon(imageVector = icon, contentDescription = null) },
    badge = if (badgeText != null) {
      {
        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
        ) {
          Text(
            text = badgeText,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
          )
        }
      }
    } else null,
    selected = selected,
    onClick = onClick,
    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
  )
}
