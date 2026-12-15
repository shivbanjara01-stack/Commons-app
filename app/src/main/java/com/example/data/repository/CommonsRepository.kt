package com.example.data.repository

import android.content.Context
import android.net.Uri
import androidx.annotation.Keep
import com.example.R
import com.example.data.local.SessionPreferences
import com.example.data.media.AvatarStorage
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

const val ADMIN_EMAIL = "shivbanjara01@gmail.com"

@Keep
@IgnoreExtraProperties
data class MemberProfileDoc(
  @DocumentId val id: String = "",
  val userId: String = "",
  val username: String = "",
  val displayName: String = "",
  val bio: String = "",
  val tagline: String = "",
  val interests: List<String> = emptyList(),
  val avatarPresetIndex: Long = 0L,
  val avatarAccentIndex: Long = 0L,
  val role: String = "member",
  val visibility: String = "community",
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class BroadcastDoc(
  @DocumentId val id: String = "",
  val authorId: String = "",
  val authorDisplayName: String = "",
  val authorUsername: String = "",
  val authorAvatarPresetIndex: Long = 0L,
  val authorAvatarAccentIndex: Long = 0L,
  val content: String = "",
  val topic: String = "General",
  val audience: String = "everyone",
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class BroadcastLikeDoc(
  @DocumentId val id: String = "",
  val broadcastId: String = "",
  val userId: String = "",
  val audience: String = "everyone",
  val createdAt: Timestamp? = null,
)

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
  val isAdmin: Boolean,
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
  val isAdmin: Boolean,
  val createdAt: Long,
  val postCount: Int,
  val totalLikesReceived: Int,
)

data class FeedPost(
  val id: String,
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

@Keep
@IgnoreExtraProperties
data class StatusDoc(
  @DocumentId val id: String = "",
  val authorId: String = "",
  val authorDisplayName: String = "",
  val authorUsername: String = "",
  val authorAvatarPresetIndex: Long = 0L,
  val authorAvatarAccentIndex: Long = 0L,
  val authorRole: String = "member",
  val caption: String = "",
  val mediaType: String = "text",
  val imageBase64: String? = null,
  val bgStyleIndex: Long = 0L,
  val moodEmoji: String? = null,
  val songTitle: String? = null,
  val audience: String = "everyone",
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class StatusLikeDoc(
  @DocumentId val id: String = "",
  val statusId: String = "",
  val userId: String = "",
  val audience: String = "everyone",
  val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SharedSongDoc(
  @DocumentId val id: String = "",
  val addedByUid: String = "",
  val addedByName: String = "",
  val title: String = "",
  val artist: String = "",
  val category: String = "Royal Mix",
  val audioUrl: String = "",
  val durationSec: Long = 0L,
  val coverGradientIndex: Long = 0L,
  val audience: String = "everyone",
  val createdAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

data class StatusItem(
  val id: String,
  val authorId: String,
  val authorDisplayName: String,
  val authorUsername: String,
  val authorAvatarPath: String?,
  val authorAvatarPresetIndex: Int,
  val authorAvatarAccentIndex: Int,
  val isAuthorAdmin: Boolean,
  val caption: String,
  val mediaType: String,
  val imageBase64: String?,
  val bgStyleIndex: Int,
  val moodEmoji: String?,
  val songTitle: String?,
  val createdAt: Long,
  val likeCount: Int,
  val isLikedByMe: Boolean,
)

data class StatusAuthorGroup(
  val authorId: String,
  val authorDisplayName: String,
  val authorUsername: String,
  val authorAvatarPath: String?,
  val authorAvatarPresetIndex: Int,
  val authorAvatarAccentIndex: Int,
  val isAuthorAdmin: Boolean,
  val statuses: List<StatusItem>,
  val latestCreatedAt: Long,
)

@Keep
@IgnoreExtraProperties
data class AppUpdateConfigDoc(
  @DocumentId val id: String = "",
  val versionCode: Long = 1L,
  val versionName: String = "1.0",
  val releaseNotes: String = "",
  val downloadUrl: String = "",
  val updatedByUid: String = "",
  val audience: String = "everyone",
  val updatedAt: Timestamp? = null,
)

data class AppUpdateInfo(
  val versionCode: Int,
  val versionName: String,
  val releaseNotes: String,
  val downloadUrl: String,
  val updatedAt: Long,
)

class CommonsRepository(
  private val appContext: Context,
  private val db: FirebaseFirestore,
  private val sessionPreferences: SessionPreferences,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  constructor(context: Context) : this(
    appContext = context.applicationContext,
    db = FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    ),
    sessionPreferences = SessionPreferences(context.applicationContext),
  )

  private fun requireUserId(): String {
    return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
  }

  fun isCurrentUserVerifiedAdmin(): Boolean {
    val user = auth.currentUser ?: return false
    return user.email.equals(ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified
  }

  suspend fun ensureCurrentUserProfile(): Result<Unit> {
    val user = auth.currentUser
      ?: return Result.failure(IllegalStateException("Not signed in"))
    val uid = user.uid
    val email = user.email?.trim()?.lowercase()?.takeIf { it.contains("@") }
      ?: "$uid@users.royal"
    val isAdmin = isCurrentUserVerifiedAdmin()
    val expectedRole = if (isAdmin) "admin" else "member"

    return try {
      val privateRef = db.collection("users").document(uid)
      val privateSnap = privateRef.get().await()
      if (!privateSnap.exists()) {
        privateRef.set(
          mapOf(
            "userId" to uid,
            "email" to email,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }

      val memberRef = db.collection("members").document(uid)
      val memberSnap = memberRef.get().await()
      if (!memberSnap.exists()) {
        val rawName = user.displayName?.trim().orEmpty()
        val displayName = rawName.ifBlank {
          email.substringBefore("@").replaceFirstChar { it.uppercase() }
        }.take(60).let { if (it.length < 2) "Royal Member" else it }

        val baseHandle = (rawName.ifBlank { email.substringBefore("@") })
          .lowercase()
          .replace(Regex("[^a-z0-9_]"), "")
          .ifBlank { "royal" }
          .take(18)
        val suffix = uid.lowercase().replace(Regex("[^a-z0-9]"), "").take(4).ifBlank { "01" }
        val username = "${baseHandle}_$suffix".take(24).let {
          if (it.length < 3) "user_$suffix" else it
        }

        memberRef.set(
          mapOf(
            "userId" to uid,
            "username" to username,
            "displayName" to displayName,
            "bio" to "",
            "tagline" to "",
            "interests" to emptyList<String>(),
            "avatarPresetIndex" to if (isAdmin) 0 else (uid.hashCode().let { kotlin.math.abs(it) % 8 }),
            "avatarAccentIndex" to if (isAdmin) 0 else (uid.hashCode().let { kotlin.math.abs(it) % 6 }),
            "role" to expectedRole,
            "visibility" to "community",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      } else if (isAdmin && memberSnap.getString("role") != "admin") {
        memberRef.update(
          mapOf(
            "role" to "admin",
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }

      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, "members/$uid")
      Result.failure(e)
    }
  }

  fun observeCurrentUserProfile(uid: String): Flow<UserProfile?> = flow {
    val path = "members/$uid"
    val memberFlow = db.collection("members").document(uid)
      .snapshots()
      .map { snap ->
        snap.toObject(MemberProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      }
      .catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
          .filterIsInstance<FirebaseFirestoreException>()
          .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val ex = firestoreError ?: (error as? Exception)
        if (ex != null && auth.currentUser?.uid == uid) {
          handleFirestoreError(ex, OperationType.GET, path)
        }
        throw error
      }

    emitAll(
      combine(memberFlow, sessionPreferences.observeAvatarPath(uid)) { doc, localAvatarPath ->
        doc?.let {
          val authEmail = auth.currentUser?.email.orEmpty()
          val verifiedAdmin = isCurrentUserVerifiedAdmin() || it.role == "admin"
          UserProfile(
            id = it.id.ifBlank { uid },
            username = it.username,
            displayName = it.displayName,
            email = authEmail,
            bio = it.bio,
            tagline = it.tagline,
            interests = it.interests,
            avatarPath = localAvatarPath,
            avatarPresetIndex = it.avatarPresetIndex.toInt().coerceIn(0, 7),
            avatarAccentIndex = it.avatarAccentIndex.toInt().coerceIn(0, 5),
            isAdmin = verifiedAdmin,
            createdAt = it.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
            updatedAt = it.updatedAt?.toDate()?.time ?: System.currentTimeMillis(),
          )
        }
      }
    )
  }

  fun observeBroadcastDocs(currentUserId: String): Flow<List<BroadcastDoc>> = flow {
    val path = "broadcasts"
    emitAll(
      db.collection(path)
        .whereEqualTo("audience", "everyone")
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(BroadcastDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val ex = firestoreError ?: (error as? Exception)
          if (ex != null && auth.currentUser?.uid == currentUserId) {
            handleFirestoreError(ex, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  fun observeBroadcastLikes(currentUserId: String): Flow<List<BroadcastLikeDoc>> = flow {
    val path = "broadcast_likes"
    emitAll(
      db.collection(path)
        .whereEqualTo("audience", "everyone")
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(BroadcastLikeDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val ex = firestoreError ?: (error as? Exception)
          if (ex != null && auth.currentUser?.uid == currentUserId) {
            handleFirestoreError(ex, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  fun observeMemberDocs(currentUserId: String): Flow<List<MemberProfileDoc>> = flow {
    val path = "members"
    emitAll(
      db.collection(path)
        .whereEqualTo("visibility", "community")
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(MemberProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedWith(
              compareByDescending<MemberProfileDoc> { it.role == "admin" }
                .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
            )
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val ex = firestoreError ?: (error as? Exception)
          if (ex != null && auth.currentUser?.uid == currentUserId) {
            handleFirestoreError(ex, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  suspend fun updateProfile(
    userId: String,
    displayName: String,
    username: String,
    bio: String,
    tagline: String,
    interests: List<String>,
  ): Result<Unit> {
    val cleanName = displayName.trim()
    val cleanUsername = username.trim().removePrefix("@").lowercase()
    val cleanBio = bio.trim()
    val cleanTagline = tagline.trim()
    val cleanInterests = interests.map { it.trim() }.filter { it.isNotBlank() }.take(5)

    if (cleanName.length < 2 || cleanName.length > 60) {
      return Result.failure(IllegalArgumentException("Display name must be 2-60 characters."))
    }
    if (!cleanUsername.matches(Regex("^[a-z0-9_]{3,24}$"))) {
      return Result.failure(
        IllegalArgumentException("Username must be 3-24 lowercase letters, numbers, or underscores.")
      )
    }
    if (cleanBio.length > 240) {
      return Result.failure(IllegalArgumentException("Bio cannot exceed 240 characters."))
    }
    if (cleanTagline.length > 60) {
      return Result.failure(IllegalArgumentException("Tagline cannot exceed 60 characters."))
    }

    var docPath = "members/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
      val docRef = db.collection("members").document(uid)
      docPath = docRef.path
      docRef.update(
        mapOf(
          "displayName" to cleanName,
          "username" to cleanUsername,
          "bio" to cleanBio,
          "tagline" to cleanTagline,
          "interests" to cleanInterests,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateProfilePicture(
    userId: String,
    pickedAvatarUri: Uri?,
    avatarPresetIndex: Int,
    avatarAccentIndex: Int,
    useCustomPhoto: Boolean,
  ): Result<Unit> {
    var docPath = "members/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
      val currentPath = AvatarStorage.let { null }
      if (useCustomPhoto && pickedAvatarUri != null) {
        val savedPath = AvatarStorage.savePickedAvatar(appContext, uid, pickedAvatarUri).getOrThrow()
        sessionPreferences.setAvatarPath(uid, savedPath)
      } else if (!useCustomPhoto) {
        sessionPreferences.setAvatarPath(uid, null)
      }

      val docRef = db.collection("members").document(uid)
      docPath = docRef.path
      docRef.update(
        mapOf(
          "avatarPresetIndex" to avatarPresetIndex.coerceIn(0, 7),
          "avatarAccentIndex" to avatarAccentIndex.coerceIn(0, 5),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun createBroadcast(
    author: UserProfile,
    content: String,
    topic: String,
  ): Result<Unit> {
    val clean = content.trim()
    if (clean.isBlank()) {
      return Result.failure(IllegalArgumentException("Write a message before sending."))
    }
    if (clean.length > 500) {
      return Result.failure(IllegalArgumentException("Message must be 500 characters or fewer."))
    }
    if (!isCurrentUserVerifiedAdmin()) {
      return Result.failure(IllegalStateException("Only the Royal Admin can send broadcasts."))
    }

    var docPath = "broadcasts"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("broadcasts").document()
      docPath = docRef.path
      docRef.set(
        mapOf(
          "authorId" to uid,
          "authorDisplayName" to author.displayName.take(60),
          "authorUsername" to author.username.take(24),
          "authorAvatarPresetIndex" to author.avatarPresetIndex.coerceIn(0, 7),
          "authorAvatarAccentIndex" to author.avatarAccentIndex.coerceIn(0, 5),
          "content" to clean,
          "topic" to topic,
          "audience" to "everyone",
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteBroadcast(broadcastId: String): Result<Unit> {
    if (!isCurrentUserVerifiedAdmin()) {
      return Result.failure(IllegalStateException("Only the Royal Admin can delete broadcasts."))
    }
    val docPath = "broadcasts/$broadcastId"
    return try {
      requireUserId()
      require(broadcastId.isNotBlank()) { "Broadcast ID cannot be blank." }
      db.collection("broadcasts").document(broadcastId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  suspend fun toggleLike(broadcastId: String, currentlyLiked: Boolean): Result<Unit> {
    val uidOrFallback = auth.currentUser?.uid ?: "unauthenticated"
    val likeId = "${broadcastId}_${uidOrFallback}"
    var docPath = "broadcast_likes/$likeId"
    return try {
      val uid = requireUserId()
      val exactLikeId = "${broadcastId}_$uid"
      val docRef = db.collection("broadcast_likes").document(exactLikeId)
      docPath = docRef.path
      if (currentlyLiked) {
        docRef.delete().await()
      } else {
        docRef.set(
          mapOf(
            "broadcastId" to broadcastId,
            "userId" to uid,
            "audience" to "everyone",
            "createdAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  fun observeStatusDocs(currentUserId: String): Flow<List<StatusDoc>> = flow {
    val path = "statuses"
    emitAll(
      db.collection(path)
        .whereEqualTo("audience", "everyone")
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(StatusDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val ex = firestoreError ?: (error as? Exception)
          if (ex != null && auth.currentUser?.uid == currentUserId) {
            handleFirestoreError(ex, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  fun observeStatusLikes(currentUserId: String): Flow<List<StatusLikeDoc>> = flow {
    val path = "status_likes"
    emitAll(
      db.collection(path)
        .whereEqualTo("audience", "everyone")
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(StatusLikeDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val ex = firestoreError ?: (error as? Exception)
          if (ex != null && auth.currentUser?.uid == currentUserId) {
            handleFirestoreError(ex, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  suspend fun createStatus(
    author: UserProfile,
    caption: String,
    mediaType: String,
    imageBase64: String?,
    bgStyleIndex: Int,
    moodEmoji: String?,
    songTitle: String?,
  ): Result<Unit> {
    val cleanCaption = caption.trim().take(280)
    val cleanImage = imageBase64?.takeIf { it.isNotBlank() }
    val cleanMood = moodEmoji?.trim()?.take(16)?.takeIf { it.isNotBlank() }
    val cleanSong = songTitle?.trim()?.take(100)?.takeIf { it.isNotBlank() }
    val cleanType = if (mediaType == "image" && cleanImage != null) "image" else "text"

    if (cleanType == "text" && cleanCaption.isBlank()) {
      return Result.failure(IllegalArgumentException("Write something or pick a photo for your status."))
    }
    if (cleanType == "image" && (cleanImage == null || cleanImage.length > 160_000)) {
      return Result.failure(IllegalArgumentException("Photo could not be processed. Try another image."))
    }

    var docPath = "statuses"
    return try {
      val uid = requireUserId()
      val verifiedRole = if (isCurrentUserVerifiedAdmin()) "admin" else "member"
      val docRef = db.collection("statuses").document()
      docPath = docRef.path
      val payload = mapOf(
        "authorId" to uid,
        "authorDisplayName" to author.displayName.take(60),
        "authorUsername" to author.username.take(24),
        "authorAvatarPresetIndex" to author.avatarPresetIndex.coerceIn(0, 7),
        "authorAvatarAccentIndex" to author.avatarAccentIndex.coerceIn(0, 5),
        "authorRole" to verifiedRole,
        "caption" to cleanCaption,
        "mediaType" to cleanType,
        "imageBase64" to cleanImage,
        "bgStyleIndex" to bgStyleIndex.coerceIn(0, 5),
        "moodEmoji" to cleanMood,
        "songTitle" to cleanSong,
        "audience" to "everyone",
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      ).filterValues { it != null }
      docRef.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteStatus(statusId: String): Result<Unit> {
    val docPath = "statuses/$statusId"
    return try {
      requireUserId()
      require(statusId.isNotBlank()) { "Status ID cannot be blank." }
      db.collection("statuses").document(statusId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  suspend fun toggleStatusLike(statusId: String, currentlyLiked: Boolean): Result<Unit> {
    val uidOrFallback = auth.currentUser?.uid ?: "unauthenticated"
    val likeId = "${statusId}_${uidOrFallback}"
    var docPath = "status_likes/$likeId"
    return try {
      val uid = requireUserId()
      val exactLikeId = "${statusId}_$uid"
      val docRef = db.collection("status_likes").document(exactLikeId)
      docPath = docRef.path
      if (currentlyLiked) {
        docRef.delete().await()
      } else {
        docRef.set(
          mapOf(
            "statusId" to statusId,
            "userId" to uid,
            "audience" to "everyone",
            "createdAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  fun observeSharedSongDocs(currentUserId: String): Flow<List<SharedSongDoc>> = flow {
    val path = "songs"
    emitAll(
      db.collection(path)
        .whereEqualTo("audience", "everyone")
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(SharedSongDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val ex = firestoreError ?: (error as? Exception)
          if (ex != null && auth.currentUser?.uid == currentUserId) {
            handleFirestoreError(ex, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  suspend fun addSharedSong(
    author: UserProfile,
    title: String,
    artist: String,
    category: String,
    audioUrl: String,
    durationSec: Int,
    coverGradientIndex: Int,
  ): Result<Unit> {
    val cleanTitle = title.trim()
    val cleanArtist = artist.trim()
    val cleanUrl = audioUrl.trim()
    if (cleanTitle.isBlank() || cleanTitle.length > 100) {
      return Result.failure(IllegalArgumentException("Song title must be 1-100 characters."))
    }
    if (cleanArtist.isBlank() || cleanArtist.length > 80) {
      return Result.failure(IllegalArgumentException("Artist name must be 1-80 characters."))
    }
    if (!cleanUrl.matches(Regex("^https?://.+")) || cleanUrl.length > 500) {
      return Result.failure(IllegalArgumentException("Enter a valid http:// or https:// audio link."))
    }
    if (!isCurrentUserVerifiedAdmin()) {
      return Result.failure(IllegalStateException("Only the Royal Admin can publish channel songs."))
    }

    var docPath = "songs"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("songs").document()
      docPath = docRef.path
      docRef.set(
        mapOf(
          "addedByUid" to uid,
          "addedByName" to author.displayName.take(60),
          "title" to cleanTitle,
          "artist" to cleanArtist,
          "category" to category,
          "audioUrl" to cleanUrl,
          "durationSec" to durationSec.coerceIn(0, 3600),
          "coverGradientIndex" to coverGradientIndex.coerceIn(0, 5),
          "audience" to "everyone",
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteSharedSong(songId: String): Result<Unit> {
    if (!isCurrentUserVerifiedAdmin()) {
      return Result.failure(IllegalStateException("Only the Royal Admin can remove channel songs."))
    }
    val docPath = "songs/$songId"
    return try {
      requireUserId()
      require(songId.isNotBlank()) { "Song ID cannot be blank." }
      db.collection("songs").document(songId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  fun observeAppUpdateInfo(currentUserId: String): Flow<AppUpdateInfo?> = flow {
    val path = "app_config"
    emitAll(
      db.collection(path)
        .whereEqualTo("audience", "everyone")
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(AppUpdateConfigDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .firstOrNull { it.id == "latest" }
            ?.let { doc ->
              AppUpdateInfo(
                versionCode = doc.versionCode.toInt().coerceAtLeast(1),
                versionName = doc.versionName,
                releaseNotes = doc.releaseNotes,
                downloadUrl = doc.downloadUrl,
                updatedAt = doc.updatedAt?.toDate()?.time ?: System.currentTimeMillis(),
              )
            }
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val ex = firestoreError ?: (error as? Exception)
          if (ex != null && auth.currentUser?.uid == currentUserId) {
            handleFirestoreError(ex, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  suspend fun publishAppUpdate(
    versionCode: Int,
    versionName: String,
    releaseNotes: String,
    downloadUrl: String,
  ): Result<Unit> {
    val cleanVersionName = versionName.trim()
    val cleanNotes = releaseNotes.trim().take(300)
    val cleanUrl = downloadUrl.trim()
    if (versionCode < 1 || versionCode > 999_999) {
      return Result.failure(IllegalArgumentException("Version code must be between 1 and 999999."))
    }
    if (cleanVersionName.isBlank() || cleanVersionName.length > 32) {
      return Result.failure(IllegalArgumentException("Version name must be 1-32 characters."))
    }
    if (!cleanUrl.matches(Regex("^https?://.+")) || cleanUrl.length > 500) {
      return Result.failure(IllegalArgumentException("Enter a valid http:// or https:// download URL."))
    }
    if (!isCurrentUserVerifiedAdmin()) {
      return Result.failure(IllegalStateException("Only the Royal Admin can publish app updates."))
    }

    val docPath = "app_config/latest"
    return try {
      val uid = requireUserId()
      db.collection("app_config").document("latest").set(
        mapOf(
          "versionCode" to versionCode,
          "versionName" to cleanVersionName,
          "releaseNotes" to cleanNotes,
          "downloadUrl" to cleanUrl,
          "updatedByUid" to uid,
          "audience" to "everyone",
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun clearAppUpdate(): Result<Unit> {
    if (!isCurrentUserVerifiedAdmin()) {
      return Result.failure(IllegalStateException("Only the Royal Admin can remove update info."))
    }
    val docPath = "app_config/latest"
    return try {
      requireUserId()
      db.collection("app_config").document("latest").delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }
}
