package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.AvatarRingColors
import java.io.File

private val AvatarEmblems: List<Pair<String, ImageVector>> = listOf(
  "Sunburst" to Icons.Filled.WbSunny,
  "Botanical" to Icons.Filled.Forest,
  "Spark" to Icons.Filled.AutoAwesome,
  "Studio" to Icons.Filled.Palette,
  "Coffee" to Icons.Filled.LocalCafe,
  "Melody" to Icons.Filled.MusicNote,
  "Compass" to Icons.Filled.Explore,
  "Kindred" to Icons.Filled.Favorite,
)

@Composable
fun ProfileAvatar(
  avatarPath: String?,
  previewUri: Uri? = null,
  presetIndex: Int,
  accentIndex: Int,
  displayName: String,
  size: Dp = 56.dp,
  showEditBadge: Boolean = false,
  onClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val ringColor = AvatarRingColors[accentIndex.coerceIn(0, AvatarRingColors.lastIndex)]
  val emblem = AvatarEmblems[presetIndex.coerceIn(0, AvatarEmblems.lastIndex)].second
  val borderWidth = if (size >= 80.dp) 3.5.dp else 2.5.dp

  Box(
    modifier = modifier
      .size(size)
      .then(
        if (onClick != null) {
          Modifier
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
        } else {
          Modifier
        }
      ),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .clip(CircleShape)
        .border(borderWidth, ringColor, CircleShape)
        .padding(borderWidth + 1.dp)
        .clip(CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      val imageModel: Any? = when {
        previewUri != null -> previewUri
        !avatarPath.isNullOrBlank() && File(avatarPath).exists() -> File(avatarPath)
        else -> null
      }

      if (imageModel != null) {
        AsyncImage(
          model = imageModel,
          contentDescription = "$displayName profile picture",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      } else {
        IllustratedAvatarCanvas(
          emblem = emblem,
          accentColor = ringColor,
          iconSize = size * 0.44f,
          contentDescription = "$displayName illustrated avatar",
        )
      }
    }

    if (showEditBadge) {
      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shadowElevation = 3.dp,
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .size(30.dp)
          .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Filled.CameraAlt,
            contentDescription = "Customize picture",
            modifier = Modifier.size(16.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun IllustratedAvatarCanvas(
  emblem: ImageVector,
  accentColor: Color,
  iconSize: Dp,
  contentDescription: String,
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        brush = Brush.linearGradient(
          colors = listOf(
            accentColor.copy(alpha = 0.16f),
            accentColor.copy(alpha = 0.34f),
          )
        )
      ),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawCircle(
        color = accentColor.copy(alpha = 0.14f),
        radius = size.minDimension * 0.42f,
        center = Offset(size.width * 0.25f, size.height * 0.22f),
      )
      drawCircle(
        color = accentColor.copy(alpha = 0.12f),
        radius = size.minDimension * 0.30f,
        center = Offset(size.width * 0.80f, size.height * 0.82f),
      )
    }
    Icon(
      imageVector = emblem,
      contentDescription = contentDescription,
      tint = accentColor,
      modifier = Modifier.size(iconSize),
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AvatarStudioSheet(
  displayName: String,
  currentAvatarPath: String?,
  currentPresetIndex: Int,
  currentAccentIndex: Int,
  isSaving: Boolean,
  onDismiss: () -> Unit,
  onSave: (pickedUri: Uri?, presetIndex: Int, accentIndex: Int, useCustomPhoto: Boolean) -> Unit,
) {
  var selectedUri by remember { mutableStateOf<Uri?>(null) }
  var useCustomPhoto by remember { mutableStateOf(!currentAvatarPath.isNullOrBlank()) }
  var selectedPreset by remember { mutableIntStateOf(currentPresetIndex) }
  var selectedAccent by remember { mutableIntStateOf(currentAccentIndex) }

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      selectedUri = uri
      useCustomPhoto = true
    }
  }

  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = stringResource(R.string.avatar_customize),
        style = MaterialTheme.typography.headlineMedium,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "Upload your own photo or pick an illustrated emblem and frame color.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(20.dp))

      ProfileAvatar(
        avatarPath = if (useCustomPhoto) currentAvatarPath else null,
        previewUri = if (useCustomPhoto) selectedUri else null,
        presetIndex = selectedPreset,
        accentIndex = selectedAccent,
        displayName = displayName,
        size = 112.dp,
      )

      Spacer(modifier = Modifier.height(16.dp))

      Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        OutlinedButton(
          onClick = {
            photoPickerLauncher.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
          },
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .testTag("pick_photo_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.PhotoLibrary,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(stringResource(R.string.avatar_pick_photo))
        }
      }

      if (useCustomPhoto) {
        TextButton(
          onClick = {
            useCustomPhoto = false
            selectedUri = null
          },
          modifier = Modifier.testTag("use_illustrated_avatar_button"),
        ) {
          Icon(Icons.Filled.Face, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(stringResource(R.string.avatar_use_illustrated))
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = stringResource(R.string.avatar_choose_style),
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.align(Alignment.Start),
      )
      Spacer(modifier = Modifier.height(10.dp))

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        AvatarEmblems.forEachIndexed { index, (label, icon) ->
          val isSelected = !useCustomPhoto && selectedPreset == index
          val color = AvatarRingColors[selectedAccent.coerceIn(0, AvatarRingColors.lastIndex)]
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (isSelected) color.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(
              width = if (isSelected) 2.dp else 1.dp,
              color = if (isSelected) color else MaterialTheme.colorScheme.outlineVariant,
            ),
            modifier = Modifier
              .clickable {
                selectedPreset = index
                useCustomPhoto = false
                selectedUri = null
              }
              .testTag("avatar_preset_$index"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(label, style = MaterialTheme.typography.labelMedium)
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      Text(
        text = stringResource(R.string.avatar_choose_ring),
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.align(Alignment.Start),
      )
      Spacer(modifier = Modifier.height(10.dp))

      Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        AvatarRingColors.forEachIndexed { index, color ->
          val isSelected = selectedAccent == index
          Box(
            modifier = Modifier
              .size(44.dp)
              .clip(CircleShape)
              .background(color)
              .border(
                width = if (isSelected) 3.dp else 0.dp,
                color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                shape = CircleShape,
              )
              .clickable { selectedAccent = index }
              .testTag("avatar_color_$index"),
            contentAlignment = Alignment.Center,
          ) {
            if (isSelected) {
              Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = "Selected frame color",
                tint = Color.White,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))

      Button(
        onClick = {
          onSave(selectedUri, selectedPreset, selectedAccent, useCustomPhoto)
        },
        enabled = !isSaving,
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("save_avatar_button"),
      ) {
        Text(if (isSaving) "Saving..." else stringResource(R.string.avatar_save))
      }
    }
  }
}
