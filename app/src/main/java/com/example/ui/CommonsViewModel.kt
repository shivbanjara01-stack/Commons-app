package com.example.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.repository.CommonsRepository
import com.example.data.repository.FeedPost
import com.example.data.repository.MemberSummary
import com.example.data.repository.UserProfile
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SessionUiState {
  data object Loading : SessionUiState
  data class SignedOut(val existingMembers: List<MemberSummary>) : SessionUiState
  data class SignedIn(val user: UserProfile) : SessionUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class CommonsViewModel(
  private val repository: CommonsRepository,
) : ViewModel() {

  private val _isBusy = MutableStateFlow(false)
  val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

  private val _authError = MutableStateFlow<String?>(null)
  val authError: StateFlow<String?> = _authError.asStateFlow()

  private val _snackbarMessage = MutableStateFlow<String?>(null)
  val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

  private val _selectedTopic = MutableStateFlow("All")
  val selectedTopic: StateFlow<String> = _selectedTopic.asStateFlow()

  private val _peopleQuery = MutableStateFlow("")
  val peopleQuery: StateFlow<String> = _peopleQuery.asStateFlow()

  val members: StateFlow<List<MemberSummary>> = repository.observeAllMembers()
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = emptyList(),
    )

  val filteredMembers: StateFlow<List<MemberSummary>> = combine(members, _peopleQuery) { list, q ->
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
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = emptyList(),
  )

  val sessionState: StateFlow<SessionUiState> = combine(
    repository.currentUser,
    members,
  ) { currentUser, allMembers ->
    if (currentUser != null) SessionUiState.SignedIn(currentUser)
    else SessionUiState.SignedOut(allMembers)
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000),
    initialValue = SessionUiState.Loading,
  )

  val feedPosts: StateFlow<List<FeedPost>> = repository.activeUserId
    .flatMapLatest { uid ->
      if (uid.isNullOrBlank()) flowOf(emptyList())
      else repository.observeFeed(uid)
    }
    .combine(_selectedTopic) { posts, topic ->
      val currentUid = (sessionState.value as? SessionUiState.SignedIn)?.user?.id
      when (topic) {
        "All" -> posts
        "My Posts" -> posts.filter { it.authorId == currentUid }
        else -> posts.filter { it.topic == topic }
      }
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = emptyList(),
    )

  fun observePostsForMember(memberId: String): StateFlow<List<FeedPost>> =
    repository.activeUserId.flatMapLatest { uid ->
      if (uid.isNullOrBlank()) flowOf(emptyList())
      else repository.observeMemberPosts(memberId, uid)
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = emptyList(),
    )

  fun signUp(
    displayName: String,
    username: String,
    email: String,
    password: String,
    bio: String,
    tagline: String,
    interests: List<String>,
    pickedAvatarUri: Uri?,
    avatarPresetIndex: Int,
    avatarAccentIndex: Int,
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      _authError.value = null
      val result = repository.signUp(
        displayName = displayName,
        username = username,
        email = email,
        password = password,
        bio = bio,
        tagline = tagline,
        interests = interests,
        pickedAvatarUri = pickedAvatarUri,
        avatarPresetIndex = avatarPresetIndex,
        avatarAccentIndex = avatarAccentIndex,
      )
      _isBusy.value = false
      result.onSuccess {
        _snackbarMessage.value = "Welcome to Commons, ${it.displayName}!"
      }.onFailure { err ->
        _authError.value = err.message ?: "Could not create profile."
      }
    }
  }

  fun logIn(identifier: String, password: String) {
    viewModelScope.launch {
      _isBusy.value = true
      _authError.value = null
      val result = repository.logIn(identifier, password)
      _isBusy.value = false
      result.onSuccess {
        _snackbarMessage.value = "Welcome back, ${it.displayName}!"
      }.onFailure { err ->
        _authError.value = err.message ?: "Login failed."
      }
    }
  }

  fun logOut() {
    viewModelScope.launch {
      repository.logOut()
      _selectedTopic.value = "All"
      _peopleQuery.value = ""
      _authError.value = null
    }
  }

  fun updateProfile(
    userId: String,
    displayName: String,
    bio: String,
    tagline: String,
    interests: List<String>,
    onDone: () -> Unit,
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      val result = repository.updateProfile(userId, displayName, bio, tagline, interests)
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
    userId: String,
    pickedAvatarUri: Uri?,
    avatarPresetIndex: Int,
    avatarAccentIndex: Int,
    useCustomPhoto: Boolean,
    onDone: () -> Unit,
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      val result = repository.updateProfilePicture(
        userId = userId,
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

  fun createPost(authorId: String, content: String, topic: String, onDone: () -> Unit) {
    viewModelScope.launch {
      _isBusy.value = true
      val result = repository.createPost(authorId, content, topic)
      _isBusy.value = false
      result.onSuccess {
        _snackbarMessage.value = "Shared with everyone!"
        onDone()
      }.onFailure { err ->
        _snackbarMessage.value = err.message ?: "Could not share moment"
      }
    }
  }

  fun deletePost(postId: Long, authorId: String) {
    viewModelScope.launch {
      repository.deletePost(postId, authorId).onSuccess {
        _snackbarMessage.value = "Moment removed"
      }
    }
  }

  fun toggleLike(postId: Long, userId: String) {
    viewModelScope.launch {
      repository.toggleLike(postId, userId)
    }
  }

  fun selectTopic(topic: String) {
    _selectedTopic.value = topic
  }

  fun updatePeopleQuery(query: String) {
    _peopleQuery.value = query
  }

  fun clearAuthError() {
    _authError.value = null
  }

  fun clearSnackbar() {
    _snackbarMessage.value = null
  }

  companion object {
    val TOPICS = listOf("General", "Life", "Ideas", "Gratitude", "Creative")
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

    val Factory: ViewModelProvider.Factory = viewModelFactory {
      initializer {
        val app = checkNotNull(this[APPLICATION_KEY])
        CommonsViewModel(CommonsRepository(app))
      }
    }
  }
}
