package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.repository.FeedPost
import com.example.data.repository.MemberSummary
import com.example.data.repository.UserProfile
import com.example.ui.CommonsViewModel
import com.example.ui.components.PostCard
import com.example.ui.components.ProfileAvatar

@Composable
fun FeedScreen(
  currentUser: UserProfile,
  posts: List<FeedPost>,
  selectedTopic: String,
  members: List<MemberSummary>,
  onSelectTopic: (String) -> Unit,
  onCreatePost: (content: String, topic: String, onDone: () -> Unit) -> Unit,
  onToggleLike: (Long) -> Unit,
  onDeletePost: (Long) -> Unit,
  onInspectMember: (MemberSummary) -> Unit,
  showComposer: Boolean,
  onOpenComposer: () -> Unit,
  onDismissComposer: () -> Unit,
  isBusy: Boolean,
) {
  val topics = remember { listOf("All", "My Posts") + CommonsViewModel.TOPICS }
  val memberById = remember(members) { members.associateBy { it.id } }

  if (showComposer) {
    CreatePostSheet(
      currentUser = currentUser,
      isBusy = isBusy,
      onDismiss = onDismissComposer,
      onSubmit = { content, topic ->
        onCreatePost(content, topic, onDismissComposer)
      },
    )
  }

  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = 680.dp)
        .fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Card(
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
          ),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenComposer)
            .testTag("feed_composer_card"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp),
          ) {
            ProfileAvatar(
              avatarPath = currentUser.avatarPath,
              presetIndex = currentUser.avatarPresetIndex,
              accentIndex = currentUser.avatarAccentIndex,
              displayName = currentUser.displayName,
              size = 46.dp,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Hey ${currentUser.displayName.substringBefore(" ")}",
                style = MaterialTheme.typography.titleMedium,
              )
              Text(
                text = stringResource(R.string.feed_share_prompt),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
              Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Share a moment",
                modifier = Modifier.padding(10.dp),
              )
            }
          }
        }
      }

      item {
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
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
      }

      if (posts.isEmpty()) {
        item {
          Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 8.dp),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Image(
                painter = painterResource(id = R.drawable.img_empty_feed),
                contentDescription = "Empty community feed illustration",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .fillMaxWidth()
                  .height(170.dp)
                  .clip(RoundedCornerShape(18.dp)),
              )
              Spacer(modifier = Modifier.height(16.dp))
              Text(
                text = stringResource(R.string.feed_empty_title),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = stringResource(R.string.feed_empty_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(16.dp))
              Button(
                onClick = onOpenComposer,
                modifier = Modifier.testTag("empty_share_first_button"),
              ) {
                Text(stringResource(R.string.feed_share_first))
              }
            }
          }
        }
      } else {
        items(posts, key = { it.id }) { post ->
          PostCard(
            post = post,
            isOwnPost = post.authorId == currentUser.id,
            onAuthorClick = {
              memberById[post.authorId]?.let(onInspectMember)
            },
            onLikeClick = { onToggleLike(post.id) },
            onDeleteClick = { onDeletePost(post.id) },
          )
        }
      }

      item { Spacer(modifier = Modifier.height(72.dp)) }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun CreatePostSheet(
  currentUser: UserProfile,
  isBusy: Boolean,
  onDismiss: () -> Unit,
  onSubmit: (content: String, topic: String) -> Unit,
) {
  var content by remember { mutableStateOf("") }
  var topic by remember { mutableStateOf(CommonsViewModel.TOPICS.first()) }
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp)
        .padding(bottom = 24.dp)
        .navigationBarsPadding(),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        ProfileAvatar(
          avatarPath = currentUser.avatarPath,
          presetIndex = currentUser.avatarPresetIndex,
          accentIndex = currentUser.avatarAccentIndex,
          displayName = currentUser.displayName,
          size = 42.dp,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
          Text(currentUser.displayName, style = MaterialTheme.typography.titleMedium)
          Text(
            "Posting to everyone in Commons",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      OutlinedTextField(
        value = content,
        onValueChange = { if (it.length <= 500) content = it },
        label = { Text("Your moment or update") },
        supportingText = { Text("${content.length}/500") },
        minLines = 4,
        maxLines = 6,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("post_content_input"),
      )

      Spacer(modifier = Modifier.height(12.dp))
      Text("Topic", style = MaterialTheme.typography.titleMedium)
      Spacer(modifier = Modifier.height(8.dp))

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        CommonsViewModel.TOPICS.forEach { itemTopic ->
          FilterChip(
            selected = topic == itemTopic,
            onClick = { topic = itemTopic },
            label = { Text(itemTopic) },
          )
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      Button(
        onClick = { onSubmit(content, topic) },
        enabled = !isBusy && content.isNotBlank(),
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("publish_post_button"),
      ) {
        Text(if (isBusy) "Sharing..." else stringResource(R.string.share))
      }
    }
  }
}
