package com.example.ui.screens

import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.repository.MemberSummary
import com.example.ui.CommonsViewModel
import com.example.ui.components.AvatarStudioSheet
import com.example.ui.components.ProfileAvatar
import com.example.ui.theme.RoyalBrandTextStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthScreen(
  existingMembers: List<MemberSummary>,
  isBusy: Boolean,
  authError: String?,
  onClearError: () -> Unit,
  onLogIn: (identifier: String, password: String) -> Unit,
  onSignUp: (
    displayName: String,
    username: String,
    email: String,
    password: String,
    bio: String,
    tagline: String,
    interests: List<String>,
    pickedAvatarUri: Uri?,
    presetIndex: Int,
    accentIndex: Int,
  ) -> Unit,
) {
  var isSignUpMode by rememberSaveable { mutableStateOf(existingMembers.isEmpty()) }

  // Log In state
  var loginIdentifier by rememberSaveable { mutableStateOf("") }
  var loginPassword by rememberSaveable { mutableStateOf("") }
  var loginShowPassword by rememberSaveable { mutableStateOf(false) }

  // Sign Up state
  var displayName by rememberSaveable { mutableStateOf("") }
  var username by rememberSaveable { mutableStateOf("") }
  var email by rememberSaveable { mutableStateOf("") }
  var signUpPassword by rememberSaveable { mutableStateOf("") }
  var signUpShowPassword by rememberSaveable { mutableStateOf(false) }
  var tagline by rememberSaveable { mutableStateOf("") }
  var bio by rememberSaveable { mutableStateOf("") }
  val selectedInterests = remember { mutableStateListOf<String>() }

  var pickedAvatarUri by remember { mutableStateOf<Uri?>(null) }
  var presetIndex by rememberSaveable { mutableIntStateOf(0) }
  var accentIndex by rememberSaveable { mutableIntStateOf(0) }
  var showAvatarStudio by remember { mutableStateOf(false) }

  if (showAvatarStudio) {
    AvatarStudioSheet(
      displayName = displayName.ifBlank { "Your Profile" },
      currentAvatarPath = null,
      currentPresetIndex = presetIndex,
      currentAccentIndex = accentIndex,
      isSaving = false,
      onDismiss = { showAvatarStudio = false },
      onSave = { uri, preset, accent, useCustom ->
        pickedAvatarUri = if (useCustom) uri else null
        presetIndex = preset
        accentIndex = accent
        showAvatarStudio = false
      },
    )
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 560.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Editorial Hero Banner
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(176.dp)
          .clip(RoundedCornerShape(24.dp)),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_welcome_hero),
          contentDescription = "Commons community illustration",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.68f)),
              )
            )
            .padding(18.dp),
          contentAlignment = Alignment.BottomStart,
        ) {
          Column {
            Text(
              text = stringResource(R.string.auth_welcome_title),
              style = RoyalBrandTextStyle,
              color = Color.White,
            )
            Text(
              text = stringResource(R.string.app_tagline),
              style = MaterialTheme.typography.bodyMedium,
              color = Color.White.copy(alpha = 0.9f),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        SegmentedButton(
          selected = !isSignUpMode,
          onClick = {
            isSignUpMode = false
            onClearError()
          },
          shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
          modifier = Modifier.testTag("tab_login"),
        ) {
          Text(stringResource(R.string.auth_log_in))
        }
        SegmentedButton(
          selected = isSignUpMode,
          onClick = {
            isSignUpMode = true
            onClearError()
          },
          shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
          modifier = Modifier.testTag("tab_signup"),
        ) {
          Text(stringResource(R.string.auth_sign_up))
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      if (!authError.isNullOrBlank()) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.errorContainer,
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
        ) {
          Text(
            text = authError,
            color = MaterialTheme.colorScheme.onErrorContainer,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(14.dp),
          )
        }
      }

      AnimatedContent(
        targetState = isSignUpMode,
        label = "auth_mode_transition",
      ) { signUp ->
        if (!signUp) {
          Column(modifier = Modifier.fillMaxWidth()) {
            if (existingMembers.isNotEmpty()) {
              Text(
                text = stringResource(R.string.auth_quick_profiles),
                style = MaterialTheme.typography.titleMedium,
              )
              Spacer(modifier = Modifier.height(8.dp))
              LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
              ) {
                items(existingMembers, key = { it.id }) { member ->
                  Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(
                      width = if (loginIdentifier.equals(member.username, ignoreCase = true)) 2.dp else 1.dp,
                      color = if (loginIdentifier.equals(member.username, ignoreCase = true))
                        MaterialTheme.colorScheme.primary
                      else
                        MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier
                      .clickable {
                        loginIdentifier = member.username
                        onClearError()
                      }
                      .testTag("quick_profile_${member.username}"),
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                      ProfileAvatar(
                        avatarPath = member.avatarPath,
                        presetIndex = member.avatarPresetIndex,
                        accentIndex = member.avatarAccentIndex,
                        displayName = member.displayName,
                        size = 38.dp,
                      )
                      Spacer(modifier = Modifier.width(10.dp))
                      Column {
                        Text(
                          text = member.displayName,
                          style = MaterialTheme.typography.labelLarge,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                          text = "@${member.username}",
                          style = MaterialTheme.typography.labelSmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                      }
                    }
                  }
                }
              }
              Spacer(modifier = Modifier.height(16.dp))
            }

            OutlinedTextField(
              value = loginIdentifier,
              onValueChange = {
                loginIdentifier = it
                onClearError()
              },
              label = { Text(stringResource(R.string.auth_username_or_email)) },
              leadingIcon = { Icon(Icons.Filled.AlternateEmail, contentDescription = null) },
              singleLine = true,
              keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("login_identifier_input"),
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
              value = loginPassword,
              onValueChange = {
                loginPassword = it
                onClearError()
              },
              label = { Text(stringResource(R.string.auth_password)) },
              leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
              trailingIcon = {
                IconButton(onClick = { loginShowPassword = !loginShowPassword }) {
                  Icon(
                    imageVector = if (loginShowPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = if (loginShowPassword) "Hide password" else "Show password",
                  )
                }
              },
              visualTransformation = if (loginShowPassword) VisualTransformation.None else PasswordVisualTransformation(),
              singleLine = true,
              keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
              ),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("login_password_input"),
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
              onClick = { onLogIn(loginIdentifier, loginPassword) },
              enabled = !isBusy,
              modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("login_submit_button"),
            ) {
              if (isBusy) {
                CircularProgressIndicator(
                  modifier = Modifier.size(20.dp),
                  strokeWidth = 2.dp,
                  color = MaterialTheme.colorScheme.onPrimary,
                )
              } else {
                Text(stringResource(R.string.auth_sign_in_cta))
              }
            }

            Spacer(modifier = Modifier.height(12.dp))
            TextButton(
              onClick = {
                isSignUpMode = true
                onClearError()
              },
              modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
              Text("New here? Create a profile")
            }
          }
        } else {
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            ProfileAvatar(
              avatarPath = null,
              previewUri = pickedAvatarUri,
              presetIndex = presetIndex,
              accentIndex = accentIndex,
              displayName = displayName.ifBlank { "New Member" },
              size = 92.dp,
              showEditBadge = true,
              onClick = { showAvatarStudio = true },
              modifier = Modifier.testTag("signup_avatar_picker"),
            )
            Spacer(modifier = Modifier.height(6.dp))
            TextButton(
              onClick = { showAvatarStudio = true },
              modifier = Modifier.testTag("signup_customize_picture_button"),
            ) {
              Text(stringResource(R.string.avatar_customize))
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
              value = displayName,
              onValueChange = {
                displayName = it
                onClearError()
              },
              label = { Text(stringResource(R.string.auth_display_name)) },
              leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
              singleLine = true,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_name_input"),
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
              value = username,
              onValueChange = {
                username = it
                onClearError()
              },
              label = { Text(stringResource(R.string.auth_username)) },
              leadingIcon = { Icon(Icons.Filled.AlternateEmail, contentDescription = null) },
              supportingText = { Text("3-24 lowercase letters, numbers, or _") },
              singleLine = true,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_username_input"),
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
              value = email,
              onValueChange = {
                email = it
                onClearError()
              },
              label = { Text(stringResource(R.string.auth_email)) },
              leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
              singleLine = true,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_email_input"),
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
              value = signUpPassword,
              onValueChange = {
                signUpPassword = it
                onClearError()
              },
              label = { Text(stringResource(R.string.auth_password)) },
              leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
              trailingIcon = {
                IconButton(onClick = { signUpShowPassword = !signUpShowPassword }) {
                  Icon(
                    imageVector = if (signUpShowPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = if (signUpShowPassword) "Hide password" else "Show password",
                  )
                }
              },
              visualTransformation = if (signUpShowPassword) VisualTransformation.None else PasswordVisualTransformation(),
              supportingText = { Text("Minimum 6 characters") },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_password_input"),
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
              value = tagline,
              onValueChange = { if (it.length <= 60) tagline = it },
              label = { Text(stringResource(R.string.auth_tagline_label)) },
              singleLine = true,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_tagline_input"),
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
              value = bio,
              onValueChange = { if (it.length <= 240) bio = it },
              label = { Text(stringResource(R.string.auth_bio_label)) },
              supportingText = { Text("${bio.length}/240") },
              minLines = 3,
              maxLines = 4,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_bio_input"),
            )

            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = stringResource(R.string.auth_interests_label),
              style = MaterialTheme.typography.titleMedium,
              modifier = Modifier.align(Alignment.Start),
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.fillMaxWidth(),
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
              onClick = {
                onSignUp(
                  displayName,
                  username,
                  email,
                  signUpPassword,
                  bio,
                  tagline,
                  selectedInterests.toList(),
                  pickedAvatarUri,
                  presetIndex,
                  accentIndex,
                )
              },
              enabled = !isBusy,
              modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("signup_submit_button"),
            ) {
              if (isBusy) {
                CircularProgressIndicator(
                  modifier = Modifier.size(20.dp),
                  strokeWidth = 2.dp,
                  color = MaterialTheme.colorScheme.onPrimary,
                )
              } else {
                Text(stringResource(R.string.auth_create_profile))
              }
            }

            Spacer(modifier = Modifier.height(24.dp))
          }
        }
      }
    }
  }
}
