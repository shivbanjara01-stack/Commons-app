package com.example.ui

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.SessionPreferences
import com.example.data.media.AudioPlaybackState
import com.example.data.media.LocalAudioImporter
import com.example.data.media.RoyalAudioPlayer
import com.example.data.media.RoyalSong
import com.example.data.media.SongSource
import com.example.data.media.StatusMediaHelper
import com.example.data.repository.AppUpdateInfo
import com.example.data.repository.BroadcastDoc
import com.example.data.repository.BroadcastLikeDoc
import com.example.data.repository.CommonsRepository
import com.example.data.repository.FeedPost
import com.example.data.repository.MemberProfileDoc
import com.example.data.repository.MemberSummary
import com.example.data.repository.SharedSongDoc
import com.example.data.repository.StatusAuthorGroup
import com.example.data.repository.StatusDoc
import com.example.data.repository.StatusItem
import com.example.data.repository.StatusLikeDoc
import com.example.data.repository.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}

class CommonsViewModel(
  private val appContext: Application,
  private val repository: CommonsRepository,
  private val sessionPreferences: SessionPreferences,
  private val audioPlayer: RoyalAudioPlayer,
  private val currentUserId: String,
) : ViewModel() {

  private val _isBusy = MutableStateFlow(false)
  val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

  private val _snackbarMessage = MutableStateFlow<String?>(null)
  val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

  private val _selectedTopic = MutableStateFlow("All")
  val selectedTopic: StateFlow<String> = _selectedTopic.asStateFlow()

  private val _peopleQuery = MutableStateFlow("")
  val peopleQuery: StateFlow<String> = _peopleQuery.asStateFlow()

  private val _songCategory = MutableStateFlow("All")
  val songCategory: StateFlow<String> = _songCategory.asStateFlow()

  private val _songSearchQuery = MutableStateFlow("")
  val songSearchQuery: StateFlow<String> = _songSearchQuery.asStateFlow()

  val playbackState: StateFlow<AudioPlaybackState> = audioPlayer.state

  val darkThemeOverride: StateFlow<Boolean?> = sessionPreferences.darkThemeFlow
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = null,
    )

  val favoriteSongIds: StateFlow<Set<String>> = sessionPreferences.favoriteSongIdsFlow
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = emptySet(),
    )

  init {
    viewModelScope.launch {
      repository.ensureCurrentUserProfile().onFailure { err ->
        Log.w(TAG, "Profile sync warning", err)
      }
    }
  }

  val currentUserState: StateFlow<UiState<UserProfile?>> = repository
    .observeCurrentUserProfile(currentUserId)
    .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
    .catch { error ->
      val rootError = unwrapFirestoreErrorOrRethrow(error)
      Log.w(TAG, "Error observing current profile", rootError)
      emit(UiState.Error(rootError.localizedMessage ?: "Failed to load your profile"))
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = UiState.Loading,
    )

  private val rawBroadcastsFlow: Flow<List<BroadcastDoc>> = repository.observeBroadcastDocs(currentUserId)
  private val rawLikesFlow: Flow<List<BroadcastLikeDoc>> = repository.observeBroadcastLikes(currentUserId)
  private val rawMembersFlow: Flow<List<MemberProfileDoc>> = repository.observeMemberDocs(currentUserId)
  private val rawStatusesFlow: Flow<List<StatusDoc>> = repository.observeStatusDocs(currentUserId)
  private val rawStatusLikesFlow: Flow<List<StatusLikeDoc>> = repository.observeStatusLikes(currentUserId)
  private val rawSharedSongsFlow: Flow<List<SharedSongDoc>> = repository.observeSharedSongDocs(currentUserId)

  val allPostsState: StateFlow<UiState<List<FeedPost>>> = combine(
    rawBroadcastsFlow,
    rawLikesFlow,
    rawMembersFlow,
    currentUserState,
  ) { broadcasts, likes, membersList, userUi ->
    val currentProfile = (userUi as? UiState.Success)?.data
    val memberMap = membersList.associateBy { it.userId.ifBlank { it.id } }
    val likesByPost = likes.groupBy { it.broadcastId }

    val mapped = broadcasts.map { doc ->
      val docLikes = likesByPost[doc.id].orEmpty()
      val authorMember = memberMap[doc.authorId]
      val authorAvatarPath = if (doc.authorId == currentUserId) currentProfile?.avatarPath else null

      FeedPost(
        id = doc.id,
        authorId = doc.authorId,
        authorDisplayName = authorMember?.displayName?.ifBlank { doc.authorDisplayName } ?: doc.authorDisplayName,
        authorUsername = authorMember?.username?.ifBlank { doc.authorUsername } ?: doc.authorUsername,
        authorAvatarPath = authorAvatarPath,
        authorAvatarPresetIndex = (authorMember?.avatarPresetIndex ?: doc.authorAvatarPresetIndex).toInt().coerceIn(0, 7),
        authorAvatarAccentIndex = (authorMember?.avatarAccentIndex ?: doc.authorAvatarAccentIndex).toInt().coerceIn(0, 5),
        content = doc.content,
        topic = doc.topic,
        createdAt = doc.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
        likeCount = docLikes.size,
        isLikedByMe = docLikes.any { it.userId == currentUserId },
      )
    }
    UiState.Success(mapped) as UiState<List<FeedPost>>
  }.catch { error ->
    val rootError = unwrapFirestoreErrorOrRethrow(error)
    Log.w(TAG, "Error observing broadcasts", rootError)
    emit(UiState.Error(rootError.localizedMessage ?: "Failed to load Royal broadcasts"))
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
    initialValue = UiState.Loading,
  )

  val feedState: StateFlow<UiState<List<FeedPost>>> = combine(
    allPostsState,
    _selectedTopic,
  ) { state, topic ->
    when (state) {
      is UiState.Success -> {
        val filtered = if (topic == "All") state.data else state.data.filter { it.topic == topic }
        UiState.Success(filtered)
      }
      else -> state
    }
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
    initialValue = UiState.Loading,
  )

  val membersState: StateFlow<UiState<List<MemberSummary>>> = combine(
    rawMembersFlow,
    rawBroadcastsFlow,
    rawLikesFlow,
    currentUserState,
  ) { membersList, broadcasts, likes, userUi ->
    val currentProfile = (userUi as? UiState.Success)?.data
    val postsByAuthor = broadcasts.groupBy { it.authorId }
    val likesByPost = likes.groupBy { it.broadcastId }

    val summaries = membersList.map { doc ->
      val uid = doc.userId.ifBlank { doc.id }
      val authorPosts = postsByAuthor[uid].orEmpty()
      val totalLikes = authorPosts.sumOf { likesByPost[it.id]?.size ?: 0 }
      MemberSummary(
        id = uid,
        username = doc.username,
        displayName = doc.displayName,
        bio = doc.bio,
        tagline = doc.tagline,
        interests = doc.interests,
        avatarPath = if (uid == currentUserId) currentProfile?.avatarPath else null,
        avatarPresetIndex = doc.avatarPresetIndex.toInt().coerceIn(0, 7),
        avatarAccentIndex = doc.avatarAccentIndex.toInt().coerceIn(0, 5),
        isAdmin = doc.role == "admin",
        createdAt = doc.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
        postCount = authorPosts.size,
        totalLikesReceived = totalLikes,
      )
    }
    UiState.Success(summaries) as UiState<List<MemberSummary>>
  }.catch { error ->
    val rootError = unwrapFirestoreErrorOrRethrow(error)
    Log.w(TAG, "Error observing members", rootError)
    emit(UiState.Error(rootError.localizedMessage ?: "Failed to load Royal members"))
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
    initialValue = UiState.Loading,
  )

  val filteredMembers: StateFlow<List<MemberSummary>> = combine(membersState, _peopleQuery) { state, q ->
    val list = (state as? UiState.Success)?.data.orEmpty()
    val query = q.trim().lowercase()
    if (query.isBlank()) list
    else list.filter { member ->
      member.displayName.lowercase().contains(query) ||
        member.username.lowercase().contains(query) ||
        member.bio.lowercase().contains(query) ||
        member.tagline.lowercase().contains(query) ||
        member.interests.any { it.lowercase().contains(query) }
    }
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
    initialValue = emptyList(),
  )

  val statusesState: StateFlow<UiState<List<StatusItem>>> = combine(
    rawStatusesFlow,
    rawStatusLikesFlow,
    rawMembersFlow,
    currentUserState,
  ) { docs, likes, membersList, userUi ->
    val currentProfile = (userUi as? UiState.Success)?.data
    val memberMap = membersList.associateBy { it.userId.ifBlank { it.id } }
    val likesByStatus = likes.groupBy { it.statusId }
    val cutoff = System.currentTimeMillis() - STATUS_TTL_MILLIS

    val items = docs.mapNotNull { doc ->
      val createdMillis = doc.createdAt?.toDate()?.time ?: System.currentTimeMillis()
      if (createdMillis < cutoff) return@mapNotNull null
      val docLikes = likesByStatus[doc.id].orEmpty()
      val member = memberMap[doc.authorId]
      val avatarPath = if (doc.authorId == currentUserId) currentProfile?.avatarPath else null
      StatusItem(
        id = doc.id,
        authorId = doc.authorId,
        authorDisplayName = member?.displayName?.ifBlank { doc.authorDisplayName } ?: doc.authorDisplayName,
        authorUsername = member?.username?.ifBlank { doc.authorUsername } ?: doc.authorUsername,
        authorAvatarPath = avatarPath,
        authorAvatarPresetIndex = (member?.avatarPresetIndex ?: doc.authorAvatarPresetIndex).toInt().coerceIn(0, 7),
        authorAvatarAccentIndex = (member?.avatarAccentIndex ?: doc.authorAvatarAccentIndex).toInt().coerceIn(0, 5),
        isAuthorAdmin = doc.authorRole == "admin" || member?.role == "admin",
        caption = doc.caption,
        mediaType = doc.mediaType,
        imageBase64 = doc.imageBase64,
        bgStyleIndex = doc.bgStyleIndex.toInt().coerceIn(0, 5),
        moodEmoji = doc.moodEmoji,
        songTitle = doc.songTitle,
        createdAt = createdMillis,
        likeCount = docLikes.size,
        isLikedByMe = docLikes.any { it.userId == currentUserId },
      )
    }
    UiState.Success(items) as UiState<List<StatusItem>>
  }.catch { error ->
    val rootError = unwrapFirestoreErrorOrRethrow(error)
    Log.w(TAG, "Error observing statuses", rootError)
    emit(UiState.Error(rootError.localizedMessage ?: "Failed to load statuses"))
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
    initialValue = UiState.Loading,
  )

  val statusGroups: StateFlow<List<StatusAuthorGroup>> = statusesState.map { state ->
    val list = (state as? UiState.Success)?.data.orEmpty()
    list.groupBy { it.authorId }
      .values
      .map { authorStatuses ->
        val newest = authorStatuses.maxByOrNull { it.createdAt } ?: authorStatuses.first()
        StatusAuthorGroup(
          authorId = newest.authorId,
          authorDisplayName = newest.authorDisplayName,
          authorUsername = newest.authorUsername,
          authorAvatarPath = newest.authorAvatarPath,
          authorAvatarPresetIndex = newest.authorAvatarPresetIndex,
          authorAvatarAccentIndex = newest.authorAvatarAccentIndex,
          isAuthorAdmin = newest.isAuthorAdmin,
          statuses = authorStatuses.sortedBy { it.createdAt },
          latestCreatedAt = newest.createdAt,
        )
      }
      .sortedWith(
        compareByDescending<StatusAuthorGroup> { it.authorId == currentUserId }
          .thenByDescending { it.isAuthorAdmin }
          .thenByDescending { it.latestCreatedAt }
      )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
    initialValue = emptyList(),
  )

  private val sharedSongsFlow: Flow<List<RoyalSong>> = rawSharedSongsFlow
    .map { docs ->
      docs.map { doc ->
        RoyalSong(
          id = doc.id,
          title = doc.title,
          artist = doc.artist,
          category = doc.category,
          durationSec = doc.durationSec.toInt().coerceAtLeast(0),
          coverGradientIndex = doc.coverGradientIndex.toInt().coerceIn(0, 5),
          source = SongSource.SHARED_REMOTE,
          audioUrl = doc.audioUrl,
          addedByName = doc.addedByName,
        )
      }
    }
    .catch { error ->
      val rootError = unwrapFirestoreErrorOrRethrow(error)
      Log.w(TAG, "Error observing shared songs", rootError)
      emit(emptyList())
    }

  private val localSongsFlow: Flow<List<RoyalSong>> = sessionPreferences.localSongsFlow.map { list ->
    list.mapIndexed { idx, meta ->
      RoyalSong(
        id = meta.id,
        title = meta.title,
        artist = meta.artist,
        category = "My Device",
        durationSec = meta.durationSec,
        coverGradientIndex = idx % 6,
        source = SongSource.DEVICE_LOCAL,
        contentUri = meta.uriString,
        addedByName = "My Phone",
      )
    }
  }

  val allSongs: StateFlow<List<RoyalSong>> = combine(
    sharedSongsFlow,
    localSongsFlow,
  ) { shared, local ->
    val combined = shared + RoyalAudioPlayer.BUILTIN_SONGS + local
    audioPlayer.updateQueue(combined)
    combined
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
    initialValue = RoyalAudioPlayer.BUILTIN_SONGS,
  )

  val filteredSongs: StateFlow<List<RoyalSong>> = combine(
    allSongs,
    _songCategory,
    _songSearchQuery,
    favoriteSongIds,
  ) { songs, category, query, favs ->
    val q = query.trim().lowercase()
    songs.filter { song ->
      val matchesCat = when (category) {
        "All" -> true
        "Favorites" -> song.id in favs
        "My Device" -> song.source == SongSource.DEVICE_LOCAL
        else -> song.category.equals(category, ignoreCase = true)
      }
      val matchesQuery = q.isBlank() ||
        song.title.lowercase().contains(q) ||
        song.artist.lowercase().contains(q) ||
        song.category.lowercase().contains(q)
      matchesCat && matchesQuery
    }
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
    initialValue = RoyalAudioPlayer.BUILTIN_SONGS,
  )

  val appUpdateInfo: StateFlow<AppUpdateInfo?> = repository
    .observeAppUpdateInfo(currentUserId)
    .catch { error ->
      val rootError = unwrapFirestoreErrorOrRethrow(error)
      Log.w(TAG, "Error observing app update config", rootError)
      emit(null)
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = null,
    )

  fun observePostsForMember(memberId: String): Flow<List<FeedPost>> =
    allPostsState.map { state ->
      val list = (state as? UiState.Success)?.data.orEmpty()
      list.filter { it.authorId == memberId }
    }

  fun toggleDarkTheme(currentlyDark: Boolean) {
    viewModelScope.launch {
      sessionPreferences.setDarkTheme(!currentlyDark)
    }
  }

  fun updateProfile(
    displayName: String,
    username: String,
    bio: String,
    tagline: String,
    interests: List<String>,
    onDone: () -> Unit,
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      val result = repository.updateProfile(
        userId = currentUserId,
        displayName = displayName,
        username = username,
        bio = bio,
        tagline = tagline,
        interests = interests,
      )
      _isBusy.value = false
      result.onSuccess {
        _snackbarMessage.value = "Profile & bio updated"
        onDone()
      }.onFailure { err ->
        _snackbarMessage.value = err.message ?: "Failed to update profile"
      }
    }
  }

  fun updateProfilePicture(
    pickedAvatarUri: Uri?,
    avatarPresetIndex: Int,
    avatarAccentIndex: Int,
    useCustomPhoto: Boolean,
    onDone: () -> Unit,
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      val result = repository.updateProfilePicture(
        userId = currentUserId,
        pickedAvatarUri = pickedAvatarUri,
        avatarPresetIndex = avatarPresetIndex,
        avatarAccentIndex = avatarAccentIndex,
        useCustomPhoto = useCustomPhoto,
      )
      _isBusy.value = false
      result.onSuccess {
        _snackbarMessage.value = "Profile picture updated"
        onDone()
      }.onFailure { err ->
        _snackbarMessage.value = err.message ?: "Could not update picture"
      }
    }
  }

  fun createBroadcast(author: UserProfile, content: String, topic: String, onDone: () -> Unit) {
    viewModelScope.launch {
      _isBusy.value = true
      val result = repository.createBroadcast(author, content, topic)
      _isBusy.value = false
      result.onSuccess {
        onDone()
      }.onFailure { err ->
        _snackbarMessage.value = err.message ?: "Could not send message"
      }
    }
  }

  fun deleteBroadcast(broadcastId: String) {
    viewModelScope.launch {
      repository.deleteBroadcast(broadcastId).onSuccess {
        _snackbarMessage.value = "Message deleted"
      }.onFailure { err ->
        _snackbarMessage.value = err.message ?: "Could not delete message"
      }
    }
  }

  fun toggleLike(broadcastId: String, currentlyLiked: Boolean) {
    viewModelScope.launch {
      repository.toggleLike(broadcastId, currentlyLiked).onFailure { err ->
        _snackbarMessage.value = err.message ?: "Could not update reaction"
      }
    }
  }

  fun createStatus(
    author: UserProfile,
    caption: String,
    pickedPhotoUri: Uri?,
    bgStyleIndex: Int,
    moodEmoji: String?,
    songTitle: String?,
    onDone: () -> Unit,
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      val encodedBase64 = if (pickedPhotoUri != null) {
        val imgResult = StatusMediaHelper.encodeStatusImage(appContext, pickedPhotoUri)
        if (imgResult.isFailure) {
          _isBusy.value = false
          _snackbarMessage.value = imgResult.exceptionOrNull()?.message ?: "Could not process photo"
          return@launch
        }
        imgResult.getOrNull()
      } else null

      val mediaType = if (encodedBase64 != null) "image" else "text"
      val result = repository.createStatus(
        author = author,
        caption = caption,
        mediaType = mediaType,
        imageBase64 = encodedBase64,
        bgStyleIndex = bgStyleIndex,
        moodEmoji = moodEmoji,
        songTitle = songTitle,
      )
      _isBusy.value = false
      result.onSuccess {
        _snackbarMessage.value = "Status shared to everyone"
        onDone()
      }.onFailure { err ->
        _snackbarMessage.value = err.message ?: "Could not post status"
      }
    }
  }

  fun deleteStatus(statusId: String) {
    viewModelScope.launch {
      repository.deleteStatus(statusId).onSuccess {
        _snackbarMessage.value = "Status deleted"
      }.onFailure { err ->
        _snackbarMessage.value = err.message ?: "Could not delete status"
      }
    }
  }

  fun toggleStatusLike(statusId: String, currentlyLiked: Boolean) {
    viewModelScope.launch {
      repository.toggleStatusLike(statusId, currentlyLiked).onFailure { err ->
        _snackbarMessage.value = err.message ?: "Could not update status like"
      }
    }
  }

  fun playSong(song: RoyalSong, queue: List<RoyalSong> = filteredSongs.value) {
    val activeQueue = if (queue.isNotEmpty()) queue else allSongs.value
    audioPlayer.playSong(song, activeQueue)
  }

  fun playAllSongsShuffled() {
    val list = filteredSongs.value.ifEmpty { allSongs.value }
    if (list.isEmpty()) return
    if (!playbackState.value.shuffleEnabled) {
      audioPlayer.toggleShuffle()
    }
    audioPlayer.playSong(list.random(), list)
  }

  fun togglePlayPause() = audioPlayer.togglePlayPause()
  fun seekTo(positionMs: Long) = audioPlayer.seekTo(positionMs)
  fun playNextSong() = audioPlayer.playNext()
  fun playPreviousSong() = audioPlayer.playPrevious()
  fun toggleShuffle() = audioPlayer.toggleShuffle()
  fun toggleRepeatOne() = audioPlayer.toggleRepeatOne()
  fun stopPlayback() = audioPlayer.stopAndClear()

  fun importSongUris(uris: List<Uri>) {
    if (uris.isEmpty()) return
    viewModelScope.launch {
      _isBusy.value = true
      val imported = LocalAudioImporter.importFromUris(appContext, uris)
      sessionPreferences.addLocalSongs(imported)
      _isBusy.value = false
      _snackbarMessage.value = if (imported.isNotEmpty()) {
        "Added ${imported.size} song${if (imported.size == 1) "" else "s"} from device"
      } else {
        "No readable audio files found"
      }
    }
  }

  fun importSongFolder(treeUri: Uri?) {
    if (treeUri == null) return
    viewModelScope.launch {
      _isBusy.value = true
      val imported = LocalAudioImporter.importFromTreeUri(appContext, treeUri)
      sessionPreferences.addLocalSongs(imported)
      _isBusy.value = false
      _snackbarMessage.value = if (imported.isNotEmpty()) {
        "Imported ${imported.size} songs from folder"
      } else {
        "No audio files found in selected folder"
      }
    }
  }

  fun removeLocalSong(songId: String) {
    viewModelScope.launch {
      sessionPreferences.removeLocalSong(songId)
      _snackbarMessage.value = "Removed song from device list"
    }
  }

  fun toggleFavoriteSong(songId: String) {
    viewModelScope.launch {
      sessionPreferences.toggleFavoriteSong(songId)
    }
  }

  fun addSharedSong(
    author: UserProfile,
    title: String,
    artist: String,
    category: String,
    audioUrl: String,
    durationSec: Int,
    coverGradientIndex: Int,
    onDone: () -> Unit,
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      val result = repository.addSharedSong(
        author = author,
        title = title,
        artist = artist,
        category = category,
        audioUrl = audioUrl,
        durationSec = durationSec,
        coverGradientIndex = coverGradientIndex,
      )
      _isBusy.value = false
      result.onSuccess {
        _snackbarMessage.value = "Song published to Royal"
        onDone()
      }.onFailure { err ->
        _snackbarMessage.value = err.message ?: "Could not publish song"
      }
    }
  }

  fun deleteSharedSong(songId: String) {
    viewModelScope.launch {
      repository.deleteSharedSong(songId).onSuccess {
        _snackbarMessage.value = "Song removed"
      }.onFailure { err ->
        _snackbarMessage.value = err.message ?: "Could not remove song"
      }
    }
  }

  fun publishAppUpdate(
    versionCode: Int,
    versionName: String,
    releaseNotes: String,
    downloadUrl: String,
    onDone: () -> Unit,
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      val result = repository.publishAppUpdate(versionCode, versionName, releaseNotes, downloadUrl)
      _isBusy.value = false
      result.onSuccess {
        _snackbarMessage.value = "App update link published to everyone"
        onDone()
      }.onFailure { err ->
        _snackbarMessage.value = err.message ?: "Could not publish app update"
      }
    }
  }

  fun clearAppUpdate(onDone: () -> Unit) {
    viewModelScope.launch {
      _isBusy.value = true
      val result = repository.clearAppUpdate()
      _isBusy.value = false
      result.onSuccess {
        _snackbarMessage.value = "Update notice cleared"
        onDone()
      }.onFailure { err ->
        _snackbarMessage.value = err.message ?: "Could not clear update notice"
      }
    }
  }

  fun selectSongCategory(category: String) {
    _songCategory.value = category
  }

  fun updateSongSearchQuery(query: String) {
    _songSearchQuery.value = query
  }

  fun selectTopic(topic: String) {
    _selectedTopic.value = topic
  }

  fun updatePeopleQuery(query: String) {
    _peopleQuery.value = query
  }

  fun clearSnackbar() {
    _snackbarMessage.value = null
  }

  override fun onCleared() {
    super.onCleared()
    audioPlayer.release()
  }

  private fun unwrapFirestoreErrorOrRethrow(error: Throwable): Throwable {
    val firestoreError = generateSequence(error) { it.cause }
      .filterIsInstance<FirebaseFirestoreException>()
      .firstOrNull()
    if (firestoreError == null && error is CancellationException) throw error
    return firestoreError ?: error
  }

  companion object {
    private const val TAG = "CommonsVM"
    private const val STOP_TIMEOUT_MILLIS = 5000L
    private const val STATUS_TTL_MILLIS = 24L * 60L * 60L * 1000L

    val TOPICS = listOf("General", "Life", "Ideas", "Gratitude", "Creative")
    val SONG_CATEGORIES = listOf("All", "Royal Mix", "Hindi Vibes", "Lo-Fi", "Chill", "Pop", "Devotional", "My Device", "Favorites")
    val SHARED_SONG_CATEGORIES = listOf("Royal Mix", "Hindi Vibes", "Lo-Fi", "Chill", "Pop", "Devotional")
    val AVAILABLE_INTERESTS = listOf(
      "Community",
      "Design",
      "Tech",
      "Outdoors",
      "Books",
      "Music",
      "Cooking",
      "Wellness",
      "Photography",
      "Travel",
    )

    fun provideFactory(currentUserId: String): ViewModelProvider.Factory = viewModelFactory {
      initializer {
        val app = checkNotNull(this[APPLICATION_KEY])
        CommonsViewModel(
          appContext = app,
          repository = CommonsRepository(app),
          sessionPreferences = SessionPreferences(app),
          audioPlayer = RoyalAudioPlayer(app),
          currentUserId = currentUserId,
        )
      }
    }
  }
}
