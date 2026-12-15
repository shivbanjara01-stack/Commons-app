package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.repository.FeedPost
import com.example.data.repository.UserProfile
import com.example.ui.CommonsViewModel
import com.example.ui.components.AvatarStudioSheet
import com.example.ui.components.PostCard
import com.example.ui.components.ProfileAvatar
import com.example.ui.components.StatPill
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
  user: UserProfile,
  myPosts: List<FeedPost>,
  totalCommunityMembers: Int,
  isBusy: Boolean,
  onUpdateProfile: (displayName: String, username: String, bio: String, tagline: String, interests: List<String>, onDone: () -> Unit) -> Unit,
  onUpdatePicture: (pickedUri: Uri?, presetIndex: Int, accentIndex: Int, useCustomPhoto: Boolean, onDone: () -> Unit) -> Unit,
  onToggleLike: (postId: String, currentlyLiked: Boolean) -> Unit,
  onDeletePost: (postId: String) -> Unit,
  onLogOut: () -> Unit,
) {
  var showEditBioSheet by remember { mutableStateOf(false) }
  var showAvatarStudio by remember { mutableStateOf(false) }
  var showLogoutConfirm by remember { mutableStateOf(false) }

  val totalLikesReceived = remember(myPosts) { myPosts.sumOf { it.likeCount } }
  val joinedDate = remember(user.createdAt) {
    SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date(user.createdAt))
  }

  if (showAvatarStudio) {
    AvatarStudioSheet(
      displayName = user.displayName,
      currentAvatarPath = user.avatarPath,
      currentPresetIndex = user.avatarPresetIndex,
      currentAccentIndex = user.avatarAccentIndex,
      isSaving = isBusy,
      onDismiss = { showAvatarStudio = false },
      onSave = { uri, preset, accent, useCustom ->
        onUpdatePicture(uri, preset, accent, useCustom) {
          showAvatarStudio = false
        }
      },
    )
  }

  if (showEditBioSheet) {
    EditProfileSheet(
      user = user,
      isBusy = isBusy,
      onDismiss = { showEditBioSheet = false },
      onSave = { name, username, bio, tagline, interests ->
        onUpdateProfile(name, username, bio, tagline, interests) {
          showEditBioSheet = false
        }
      },
    )
  }

  if (showLogoutConfirm) {
    AlertDialog(
      onDismissRequest = { showLogoutConfirm = false },
      title = { Text(stringResource(R.string.profile_log_out_confirm_title)) },
      text = { Text(stringResource(R.string.profile_log_out_confirm_body)) },
      confirmButton = {
        Button(
          onClick = {
            showLogoutConfirm = false
            onLogOut()
          },
          modifier = Modifier.testTag("confirm_logout_button"),
        ) {
          Text(stringResource(R.string.profile_log_out))
        }
      },
      dismissButton = {
        TextButton(onClick = { showLogoutConfirm = false }) {
          Text(stringResource(R.string.cancel))
        }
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
          shape = RoundedCornerShape(24.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
          ),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            ProfileAvatar(
              avatarPath = user.avatarPath,
              presetIndex = user.avatarPresetIndex,
              accentIndex = user.avatarAccentIndex,
              displayName = user.displayName,
              size = 104.dp,
              showEditBadge = true,
              onClick = { showAvatarStudio = true },
              modifier = Modifier.testTag("profile_avatar_button"),
            )

            Spacer(modifier = Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = user.displayName,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
              )
              if (user.isAdmin) {
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                  shape = RoundedCornerShape(50),
                  color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                  Text(
                    text = "Admin",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                  )
                }
              }
            }
            Text(
              text = "@${user.username} · Joined $joinedDate",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.primary,
            )

            if (user.tagline.isNotBlank()) {
              Spacer(modifier = Modifier.height(6.dp))
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Outlined.LocationOn,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = user.tagline,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.surfaceContainerLow,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = user.bio.ifBlank { stringResource(R.string.profile_bio_empty) },
                style = MaterialTheme.typography.bodyLarge,
                color = if (user.bio.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(14.dp),
              )
            }

            if (user.interests.isNotEmpty()) {
              Spacer(modifier = Modifier.height(12.dp))
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                user.interests.forEach { interest ->
                  AssistChip(onClick = {}, label = { Text(interest) })
                }
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              if (user.isAdmin) {
                StatPill(label = "Broadcasts", value = "${myPosts.size}", modifier = Modifier.weight(1f))
                StatPill(label = "Likes", value = "$totalLikesReceived", modifier = Modifier.weight(1f))
              }
              StatPill(label = "Members", value = "$totalCommunityMembers", modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              OutlinedButton(
                onClick = { showAvatarStudio = true },
                modifier = Modifier
                  .weight(1f)
                  .minimumInteractiveComponentSize()
                  .testTag("customize_picture_button"),
              ) {
                Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Picture")
              }
              Button(
                onClick = { showEditBioSheet = true },
                modifier = Modifier
                  .weight(1f)
                  .minimumInteractiveComponentSize()
                  .testTag("edit_bio_button"),
              ) {
                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Edit Bio")
              }
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
              onClick = { showLogoutConfirm = true },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("logout_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.Logout,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(stringResource(R.string.profile_log_out))
            }
          }
        }
      }

      if (user.isAdmin) {
        item {
          Text(
            text = "Your Broadcasts (${myPosts.size})",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = 4.dp),
          )
        }

        if (myPosts.isEmpty()) {
          item {
            Surface(
              shape = RoundedCornerShape(18.dp),
              color = MaterialTheme.colorScheme.surfaceContainerLow,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = "Broadcasts you send to everyone will show up here.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(18.dp),
              )
            }
          }
        } else {
          items(myPosts, key = { it.id }) { post ->
            PostCard(
              post = post,
              canDelete = true,
              onAuthorClick = {},
              onLikeClick = { onToggleLike(post.id, post.isLikedByMe) },
              onDeleteClick = { onDeletePost(post.id) },
            )
          }
        }
      } else {
        item {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "You automatically receive all broadcasts from the Royal Admin in the Broadcasts tab—no friend requests required.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(18.dp),
            )
          }
        }
      }

      item { Spacer(modifier = Modifier.height(24.dp)) }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun EditProfileSheet(
  user: UserProfile,
  isBusy: Boolean,
  onDismiss: () -> Unit,
  onSave: (displayName: String, username: String, bio: String, tagline: String, interests: List<String>) -> Unit,
) {
  var displayName by remember { mutableStateOf(user.displayName) }
  var username by remember { mutableStateOf(user.username) }
  var tagline by remember { mutableStateOf(user.tagline) }
  var bio by remember { mutableStateOf(user.bio) }
  val selectedInterests = remember { mutableStateListOf<String>().apply { addAll(user.interests) } }
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  val cleanUsername = username.trim().removePrefix("@").lowercase()
  val isValid = displayName.trim().length in 2..60 && cleanUsername.matches(Regex("^[a-z0-9_]{3,24}$"))

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 24.dp)
        .padding(bottom = 24.dp)
        .navigationBarsPadding(),
    ) {
      Text(
        text = stringResource(R.string.profile_edit_bio),
        style = MaterialTheme.typography.headlineMedium,
      )
      Spacer(modifier = Modifier.height(16.dp))

      OutlinedTextField(
        value = displayName,
        onValueChange = { if (it.length <= 60) displayName = it },
        label = { Text(stringResource(R.string.auth_display_name)) },
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("edit_display_name_input"),
      )
      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
        value = username,
        onValueChange = { username = it },
        label = { Text(stringResource(R.string.auth_username)) },
        leadingIcon = { Icon(Icons.Filled.AlternateEmail, contentDescription = null) },
        supportingText = { Text("3-24 lowercase letters, numbers, or _") },
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("edit_username_input"),
      )
      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
        value = tagline,
        onValueChange = { if (it.length <= 60) tagline = it },
        label = { Text(stringResource(R.string.auth_tagline_label)) },
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("edit_tagline_input"),
      )
      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
        value = bio,
        onValueChange = { if (it.length <= 240) bio = it },
        label = { Text(stringResource(R.string.auth_bio_label)) },
        supportingText = { Text("${bio.length}/240") },
        minLines = 3,
        maxLines = 5,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("edit_bio_input"),
      )

      Spacer(modifier = Modifier.height(14.dp))
      Text(stringResource(R.string.auth_interests_label), style = MaterialTheme.typography.titleMedium)
      Spacer(modifier = Modifier.height(8.dp))

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        CommonsViewModel.AVAILABLE_INTERESTS.forEach { interest ->
          val selected = interest in selectedInterests
          FilterChip(
            selected = selected,
            onClick = {
              if (selected) selectedInterests.remove(interest)
              else if (selectedInterests.size < 5) selectedInterests.add(interest)
            },
            label = { Text(interest) },
          )
        }
      }

      Spacer(modifier = Modifier.height(22.dp))

      Button(
        onClick = { onSave(displayName, cleanUsername, bio, tagline, selectedInterests.toList()) },
        enabled = !isBusy && isValid,
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("save_profile_changes_button"),
      ) {
        Text(if (isBusy) "Saving..." else stringResource(R.string.save_changes))
      }
    }
  }
}
