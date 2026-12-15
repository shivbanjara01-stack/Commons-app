package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.repository.FeedPost
import com.example.data.repository.MemberSummary
import com.example.data.repository.UserProfile
import com.example.ui.CommonsViewModel
import com.example.ui.UiState
import com.example.ui.components.TelegramDatePill
import com.example.ui.components.TelegramDoodleWallpaper
import com.example.ui.components.TelegramMessageBubble
import com.example.ui.components.formatChatDateHeader
import com.example.ui.theme.TelegramCyan
import com.example.ui.theme.TelegramNightHeader

@Composable
fun FeedScreen(
  currentUser: UserProfile,
  feedState: UiState<List<FeedPost>>,
  selectedTopic: String,
  showTopicFilterBar: Boolean,
  members: List<MemberSummary>,
  isDarkTheme: Boolean = isSystemInDarkTheme(),
  onSelectTopic: (String) -> Unit,
  onCreateBroadcast: (content: String, topic: String, onDone: () -> Unit) -> Unit,
  onToggleLike: (postId: String, currentlyLiked: Boolean) -> Unit,
  onDeleteBroadcast: (postId: String) -> Unit,
  onInspectMember: (MemberSummary) -> Unit,
  isBusy: Boolean,
  modifier: Modifier = Modifier,
) {
  val topics = remember { listOf("All") + CommonsViewModel.TOPICS }
  val memberById = remember(members) { members.associateBy { it.id } }

  var draftText by remember { mutableStateOf("") }
  var draftTopic by remember { mutableStateOf(CommonsViewModel.TOPICS.first()) }

  Column(
    modifier = modifier.fillMaxSize(),
  ) {
    AnimatedVisibility(visible = showTopicFilterBar) {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column {
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
          ) {
            items(topics) { topic ->
              FilterChip(
                selected = selectedTopic == topic,
                onClick = { onSelectTopic(topic) },
                label = { Text(topic) },
                modifier = Modifier.testTag("topic_filter_$topic"),
              )
            }
          }
          HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        }
      }
    }

    TelegramDoodleWallpaper(
      isDarkTheme = isDarkTheme,
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth(),
    ) {
      when (feedState) {
        UiState.Loading -> {
          Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
          ) {
            CircularProgressIndicator(color = Color.White)
          }
        }

        is UiState.Error -> {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .padding(24.dp),
            contentAlignment = Alignment.Center,
          ) {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.errorContainer,
            ) {
              Text(
                text = feedState.message,
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(16.dp),
              )
            }
          }
        }

        is UiState.Success -> {
          val posts = feedState.data
          if (posts.isEmpty()) {
            Box(
              modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
              contentAlignment = Alignment.Center,
            ) {
              Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isDarkTheme) TelegramNightHeader.copy(alpha = 0.92f) else Color.White.copy(alpha = 0.94f),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  modifier = Modifier.padding(24.dp),
                ) {
                  Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    modifier = Modifier.size(56.dp),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Icon(
                        imageVector = Icons.Filled.Campaign,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp),
                      )
                    }
                  }
                  Spacer(modifier = Modifier.height(14.dp))
                  Text(
                    text = stringResource(R.string.feed_empty_title),
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                  )
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(
                    text = if (currentUser.isAdmin) {
                      stringResource(R.string.feed_empty_admin_subtitle)
                    } else {
                      stringResource(R.string.feed_empty_member_subtitle)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                  )
                }
              }
            }
          } else {
            LazyColumn(
              reverseLayout = true,
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.fillMaxSize(),
            ) {
              itemsIndexed(posts, key = { _, post -> post.id }) { index, post ->
                val currentDay = formatChatDateHeader(post.createdAt)
                val olderDay = posts.getOrNull(index + 1)?.let { formatChatDateHeader(it.createdAt) }
                val showDateAbove = index == posts.lastIndex || currentDay != olderDay

                Column(modifier = Modifier.fillMaxWidth()) {
                  if (showDateAbove) {
                    TelegramDatePill(dateLabel = currentDay)
                  }
                  TelegramMessageBubble(
                    post = post,
                    isOutgoing = currentUser.isAdmin,
                    canDelete = currentUser.isAdmin,
                    isDarkTheme = isDarkTheme,
                    onAuthorClick = {
                      memberById[post.authorId]?.let(onInspectMember)
                    },
                    onLikeClick = { onToggleLike(post.id, post.isLikedByMe) },
                    onDeleteClick = { onDeleteBroadcast(post.id) },
                  )
                }
              }
            }
          }
        }
      }
    }

    Surface(
      color = if (isDarkTheme) TelegramNightHeader else Color.White,
      tonalElevation = 2.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        if (currentUser.isAdmin) {
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
          ) {
            items(CommonsViewModel.TOPICS) { itemTopic ->
              FilterChip(
                selected = draftTopic == itemTopic,
                onClick = { draftTopic = itemTopic },
                label = { Text("#$itemTopic", style = MaterialTheme.typography.labelSmall) },
              )
            }
          }

          Row(
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 10.dp, vertical = 8.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(24.dp),
              color = if (isDarkTheme) Color(0xFF17212B) else Color(0xFFF2F3F5),
              modifier = Modifier.weight(1f),
            ) {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp, vertical = 12.dp),
              ) {
                if (draftText.isEmpty()) {
                  Text(
                    text = stringResource(R.string.feed_admin_input_hint),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                BasicTextField(
                  value = draftText,
                  onValueChange = { if (it.length <= 500) draftText = it },
                  textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                  ),
                  cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                  maxLines = 5,
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("post_content_input"),
                )
              }
            }

            Spacer(modifier = Modifier.width(8.dp))

            val canSend = !isBusy && draftText.isNotBlank()
            Surface(
              shape = CircleShape,
              color = if (canSend) TelegramCyan else MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier
                .size(48.dp)
                .clip(CircleShape),
            ) {
              IconButton(
                onClick = {
                  val message = draftText
                  onCreateBroadcast(message, draftTopic) {
                    draftText = ""
                  }
                },
                enabled = canSend,
                modifier = Modifier.testTag("publish_post_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.Send,
                  contentDescription = "Send broadcast",
                  tint = if (canSend) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        } else {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
              .fillMaxWidth()
              .height(54.dp)
              .padding(horizontal = 16.dp)
              .testTag("reader_channel_footer"),
          ) {
            Icon(
              imageVector = Icons.Filled.Lock,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.feed_reader_footer),
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}
