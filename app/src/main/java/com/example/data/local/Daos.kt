package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
  @Query("SELECT * FROM users ORDER BY createdAt DESC")
  fun observeAllUsers(): Flow<List<UserEntity>>

  @Query(
    """
    SELECT 
      u.id,
      u.username,
      u.displayName,
      u.bio,
      u.tagline,
      u.interestsCsv,
      u.avatarPath,
      u.avatarPresetIndex,
      u.avatarAccentIndex,
      u.createdAt,
      COUNT(DISTINCT p.id) AS postCount,
      COUNT(pl.userId) AS totalLikesReceived
    FROM users u
    LEFT JOIN posts p ON p.authorId = u.id
    LEFT JOIN post_likes pl ON pl.postId = p.id
    GROUP BY u.id
    ORDER BY u.createdAt DESC
    """
  )
  fun observeMemberSummaries(): Flow<List<MemberRow>>

  @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
  fun observeUserById(userId: String): Flow<UserEntity?>

  @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
  suspend fun getUserById(userId: String): UserEntity?

  @Query("SELECT * FROM users WHERE username = :identifier OR email = :identifier LIMIT 1")
  suspend fun getUserByUsernameOrEmail(identifier: String): UserEntity?

  @Query("SELECT EXISTS(SELECT 1 FROM users WHERE username = :username)")
  suspend fun existsByUsername(username: String): Boolean

  @Query("SELECT EXISTS(SELECT 1 FROM users WHERE email = :email)")
  suspend fun existsByEmail(email: String): Boolean

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertUser(user: UserEntity)

  @Update
  suspend fun updateUser(user: UserEntity)
}

@Dao
interface PostDao {
  @Query(
    """
    SELECT
      p.id,
      p.authorId,
      u.displayName AS authorDisplayName,
      u.username AS authorUsername,
      u.avatarPath AS authorAvatarPath,
      u.avatarPresetIndex AS authorAvatarPresetIndex,
      u.avatarAccentIndex AS authorAvatarAccentIndex,
      p.content,
      p.topic,
      p.createdAt,
      COUNT(pl.userId) AS likeCount,
      MAX(CASE WHEN pl.userId = :currentUserId THEN 1 ELSE 0 END) AS isLikedByMe
    FROM posts p
    INNER JOIN users u ON u.id = p.authorId
    LEFT JOIN post_likes pl ON pl.postId = p.id
    GROUP BY p.id
    ORDER BY p.createdAt DESC
    """
  )
  fun observeFeed(currentUserId: String): Flow<List<FeedPostRow>>

  @Query(
    """
    SELECT
      p.id,
      p.authorId,
      u.displayName AS authorDisplayName,
      u.username AS authorUsername,
      u.avatarPath AS authorAvatarPath,
      u.avatarPresetIndex AS authorAvatarPresetIndex,
      u.avatarAccentIndex AS authorAvatarAccentIndex,
      p.content,
      p.topic,
      p.createdAt,
      COUNT(pl.userId) AS likeCount,
      MAX(CASE WHEN pl.userId = :currentUserId THEN 1 ELSE 0 END) AS isLikedByMe
    FROM posts p
    INNER JOIN users u ON u.id = p.authorId
    LEFT JOIN post_likes pl ON pl.postId = p.id
    WHERE p.authorId = :authorId
    GROUP BY p.id
    ORDER BY p.createdAt DESC
    """
  )
  fun observePostsByAuthor(authorId: String, currentUserId: String): Flow<List<FeedPostRow>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPost(post: PostEntity)

  @Query("DELETE FROM posts WHERE id = :postId AND authorId = :authorId")
  suspend fun deletePost(postId: Long, authorId: String)

  @Query("SELECT EXISTS(SELECT 1 FROM post_likes WHERE postId = :postId AND userId = :userId)")
  suspend fun isLikedByUser(postId: Long, userId: String): Boolean

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertLike(like: PostLikeEntity)

  @Query("DELETE FROM post_likes WHERE postId = :postId AND userId = :userId")
  suspend fun deleteLike(postId: Long, userId: String)
}
