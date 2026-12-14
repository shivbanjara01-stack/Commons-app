package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.local.AppDatabase
import com.example.data.local.FeedPostRow
import com.example.data.local.MemberRow
import com.example.data.local.PostDao
import com.example.data.local.PostEntity
import com.example.data.local.PostLikeEntity
import com.example.data.local.SessionPreferences
import com.example.data.local.UserDao
import com.example.data.local.UserEntity
import com.example.data.media.AvatarStorage
import com.example.data.security.PasswordHasher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.util.UUID

data class UserProfile(
  val id: String,
  val username: String,
  val displayName: String,
  val email: String,
  val bio: String,
  val tagline: String,
  val interests: List<String>,
  val avatarPath: String?,
  val avatarPresetIndex: Int,
  val avatarAccentIndex: Int,
  val createdAt: Long,
  val updatedAt: Long,
)

data class MemberSummary(
  val id: String,
  val username: String,
  val displayName: String,
  val bio: String,
  val tagline: String,
  val interests: List<String>,
  val avatarPath: String?,
  val avatarPresetIndex: Int,
  val avatarAccentIndex: Int,
  val createdAt: Long,
  val postCount: Int,
  val totalLikesReceived: Int,
)

data class FeedPost(
  val id: Long,
  val authorId: String,
  val authorDisplayName: String,
  val authorUsername: String,
  val authorAvatarPath: String?,
  val authorAvatarPresetIndex: Int,
  val authorAvatarAccentIndex: Int,
  val content: String,
  val topic: String,
  val createdAt: Long,
  val likeCount: Int,
  val isLikedByMe: Boolean,
)

@OptIn(ExperimentalCoroutinesApi::class)
class CommonsRepository(
  private val appContext: Context,
  private val userDao: UserDao,
  private val postDao: PostDao,
  private val sessionPreferences: SessionPreferences,
) {
  constructor(context: Context) : this(
    appContext = context.applicationContext,
    userDao = AppDatabase.getInstance(context).userDao(),
    postDao = AppDatabase.getInstance(context).postDao(),
    sessionPreferences = SessionPreferences(context.applicationContext),
  )

  val activeUserId: Flow<String?> = sessionPreferences.activeUserIdFlow

  val currentUser: Flow<UserProfile?> = activeUserId.flatMapLatest { uid ->
    if (uid.isNullOrBlank()) flowOf(null)
    else userDao.observeUserById(uid).map { it?.toDomain() }
  }

  fun observeAllMembers(): Flow<List<MemberSummary>> =
    userDao.observeMemberSummaries().map { rows -> rows.map { it.toDomain() } }

  fun observeFeed(currentUserId: String): Flow<List<FeedPost>> =
    postDao.observeFeed(currentUserId).map { rows -> rows.map { it.toDomain() } }

  fun observeMemberPosts(memberId: String, currentUserId: String): Flow<List<FeedPost>> =
    postDao.observePostsByAuthor(memberId, currentUserId).map { rows -> rows.map { it.toDomain() } }

  suspend fun signUp(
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
  ): Result<UserProfile> {
    val cleanName = displayName.trim()
    val cleanUsername = username.trim().removePrefix("@").lowercase()
    val cleanEmail = email.trim().lowercase()
    val cleanBio = bio.trim()
    val cleanTagline = tagline.trim()

    if (cleanName.length < 2) {
      return Result.failure(IllegalArgumentException("Please enter your full name (at least 2 characters)."))
    }
    if (!cleanUsername.matches(Regex("^[a-z0-9_]{3,24}$"))) {
      return Result.failure(
        IllegalArgumentException("Username must be 3-24 characters using letters, numbers, or underscores.")
      )
    }
    if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
      return Result.failure(IllegalArgumentException("Please enter a valid email address."))
    }
    if (password.length < 6) {
      return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
    }
    if (cleanBio.length > 240) {
      return Result.failure(IllegalArgumentException("Bio must be 240 characters or fewer."))
    }
    if (userDao.existsByUsername(cleanUsername)) {
      return Result.failure(IllegalArgumentException("That @username is already taken. Try another one."))
    }
    if (userDao.existsByEmail(cleanEmail)) {
      return Result.failure(IllegalArgumentException("An account with this email already exists. Try logging in."))
    }

    val userId = UUID.randomUUID().toString()
    val savedAvatarPath = if (pickedAvatarUri != null) {
      AvatarStorage.savePickedAvatar(appContext, userId, pickedAvatarUri).getOrNull()
    } else {
      null
    }

    val now = System.currentTimeMillis()
    val entity = UserEntity(
      id = userId,
      username = cleanUsername,
      displayName = cleanName,
      email = cleanEmail,
      passwordHash = PasswordHasher.hashPassword(password),
      bio = cleanBio,
      tagline = cleanTagline,
      interestsCsv = interests.map { it.trim() }.filter { it.isNotBlank() }.take(5).joinToString(","),
      avatarPath = savedAvatarPath,
      avatarPresetIndex = avatarPresetIndex.coerceIn(0, 7),
      avatarAccentIndex = avatarAccentIndex.coerceIn(0, 5),
      createdAt = now,
      updatedAt = now,
    )

    return runCatching {
      userDao.insertUser(entity)
      sessionPreferences.setActiveUserId(userId)
      entity.toDomain()
    }
  }

  suspend fun logIn(identifier: String, password: String): Result<UserProfile> {
    val cleanId = identifier.trim().removePrefix("@").lowercase()
    if (cleanId.isBlank() || password.isBlank()) {
      return Result.failure(IllegalArgumentException("Enter both your username/email and password."))
    }
    val user = userDao.getUserByUsernameOrEmail(cleanId)
      ?: return Result.failure(IllegalArgumentException("No profile found for \"$identifier\"."))

    if (!PasswordHasher.verifyPassword(password, user.passwordHash)) {
      return Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
    }

    sessionPreferences.setActiveUserId(user.id)
    return Result.success(user.toDomain())
  }

  suspend fun logOut() {
    sessionPreferences.setActiveUserId(null)
  }

  suspend fun updateProfile(
    userId: String,
    displayName: String,
    bio: String,
    tagline: String,
    interests: List<String>,
  ): Result<Unit> {
    val cleanName = displayName.trim()
    val cleanBio = bio.trim()
    val cleanTagline = tagline.trim()

    if (cleanName.length < 2) {
      return Result.failure(IllegalArgumentException("Display name must be at least 2 characters."))
    }
    if (cleanBio.length > 240) {
      return Result.failure(IllegalArgumentException("Bio cannot exceed 240 characters."))
    }
    if (cleanTagline.length > 60) {
      return Result.failure(IllegalArgumentException("Tagline cannot exceed 60 characters."))
    }

    val existing = userDao.getUserById(userId)
      ?: return Result.failure(IllegalStateException("Profile not found."))

    return runCatching {
      userDao.updateUser(
        existing.copy(
          displayName = cleanName,
          bio = cleanBio,
          tagline = cleanTagline,
          interestsCsv = interests.map { it.trim() }.filter { it.isNotBlank() }.take(5).joinToString(","),
          updatedAt = System.currentTimeMillis(),
        )
      )
    }
  }

  suspend fun updateProfilePicture(
    userId: String,
    pickedAvatarUri: Uri?,
    avatarPresetIndex: Int,
    avatarAccentIndex: Int,
    useCustomPhoto: Boolean,
  ): Result<Unit> {
    val existing = userDao.getUserById(userId)
      ?: return Result.failure(IllegalStateException("Profile not found."))

    return runCatching {
      val newAvatarPath = when {
        useCustomPhoto && pickedAvatarUri != null -> {
          AvatarStorage.savePickedAvatar(appContext, userId, pickedAvatarUri).getOrThrow()
        }
        useCustomPhoto -> existing.avatarPath
        else -> {
          AvatarStorage.deleteAvatarFile(existing.avatarPath)
          null
        }
      }

      userDao.updateUser(
        existing.copy(
          avatarPath = newAvatarPath,
          avatarPresetIndex = avatarPresetIndex.coerceIn(0, 7),
          avatarAccentIndex = avatarAccentIndex.coerceIn(0, 5),
          updatedAt = System.currentTimeMillis(),
        )
      )
    }
  }

  suspend fun createPost(authorId: String, content: String, topic: String): Result<Unit> {
    val clean = content.trim()
    if (clean.isBlank()) {
      return Result.failure(IllegalArgumentException("Write a short note before sharing."))
    }
    if (clean.length > 500) {
      return Result.failure(IllegalArgumentException("Post must be 500 characters or fewer."))
    }
    return runCatching {
      postDao.insertPost(
        PostEntity(
          authorId = authorId,
          content = clean,
          topic = topic,
          createdAt = System.currentTimeMillis(),
        )
      )
    }
  }

  suspend fun deletePost(postId: Long, authorId: String): Result<Unit> = runCatching {
    postDao.deletePost(postId, authorId)
  }

  suspend fun toggleLike(postId: Long, userId: String) {
    if (postDao.isLikedByUser(postId, userId)) {
      postDao.deleteLike(postId, userId)
    } else {
      postDao.insertLike(
        PostLikeEntity(
          postId = postId,
          userId = userId,
          createdAt = System.currentTimeMillis(),
        )
      )
    }
  }

  private fun UserEntity.toDomain() = UserProfile(
    id = id,
    username = username,
    displayName = displayName,
    email = email,
    bio = bio,
    tagline = tagline,
    interests = interestsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() },
    avatarPath = avatarPath,
    avatarPresetIndex = avatarPresetIndex,
    avatarAccentIndex = avatarAccentIndex,
    createdAt = createdAt,
    updatedAt = updatedAt,
  )

  private fun MemberRow.toDomain() = MemberSummary(
    id = id,
    username = username,
    displayName = displayName,
    bio = bio,
    tagline = tagline,
    interests = interestsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() },
    avatarPath = avatarPath,
    avatarPresetIndex = avatarPresetIndex,
    avatarAccentIndex = avatarAccentIndex,
    createdAt = createdAt,
    postCount = postCount,
    totalLikesReceived = totalLikesReceived,
  )

  private fun FeedPostRow.toDomain() = FeedPost(
    id = id,
    authorId = authorId,
    authorDisplayName = authorDisplayName,
    authorUsername = authorUsername,
    authorAvatarPath = authorAvatarPath,
    authorAvatarPresetIndex = authorAvatarPresetIndex,
    authorAvatarAccentIndex = authorAvatarAccentIndex,
    content = content,
    topic = topic,
    createdAt = createdAt,
    likeCount = likeCount,
    isLikedByMe = isLikedByMe == 1,
  )
}
