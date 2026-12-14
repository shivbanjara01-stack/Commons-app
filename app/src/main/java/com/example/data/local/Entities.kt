package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "users",
  indices = [
    Index(value = ["username"], unique = true),
    Index(value = ["email"], unique = true),
  ],
)
data class UserEntity(
  @PrimaryKey val id: String,
  val username: String,
  val displayName: String,
  val email: String,
  val passwordHash: String,
  val bio: String,
  val tagline: String,
  val interestsCsv: String,
  val avatarPath: String?,
  val avatarPresetIndex: Int,
  val avatarAccentIndex: Int,
  val createdAt: Long,
  val updatedAt: Long,
)

@Entity(
  tableName = "posts",
  foreignKeys = [
    ForeignKey(
      entity = UserEntity::class,
      parentColumns = ["id"],
      childColumns = ["authorId"],
      onDelete = ForeignKey.CASCADE,
    )
  ],
  indices = [Index(value = ["authorId"]), Index(value = ["createdAt"])],
)
data class PostEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val authorId: String,
  val content: String,
  val topic: String,
  val createdAt: Long,
)

@Entity(
  tableName = "post_likes",
  primaryKeys = ["postId", "userId"],
  foreignKeys = [
    ForeignKey(
      entity = PostEntity::class,
      parentColumns = ["id"],
      childColumns = ["postId"],
      onDelete = ForeignKey.CASCADE,
    ),
    ForeignKey(
      entity = UserEntity::class,
      parentColumns = ["id"],
      childColumns = ["userId"],
      onDelete = ForeignKey.CASCADE,
    ),
  ],
  indices = [Index(value = ["userId"])],
)
data class PostLikeEntity(
  val postId: Long,
  val userId: String,
  val createdAt: Long,
)

data class FeedPostRow(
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
  val isLikedByMe: Int,
)

data class MemberRow(
  val id: String,
  val username: String,
  val displayName: String,
  val bio: String,
  val tagline: String,
  val interestsCsv: String,
  val avatarPath: String?,
  val avatarPresetIndex: Int,
  val avatarAccentIndex: Int,
  val createdAt: Long,
  val postCount: Int,
  val totalLikesReceived: Int,
)
