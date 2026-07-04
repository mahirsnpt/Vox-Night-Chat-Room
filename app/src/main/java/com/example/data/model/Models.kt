package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String, // e.g. "@vox_legend" or standard email/id
    val username: String,
    val displayName: String,
    val avatarUrl: String,
    val bio: String,
    val coins: Int = 2450,
    val level: Int = 1,
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val onboardingCompleted: Boolean = false,
    val interests: String = "" // Comma-separated interests
)

@Entity(tableName = "rooms")
data class RoomEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String, // e.g., "Trending", "New", "Following", "Games"
    val hostId: String,
    val hostName: String,
    val hostAvatar: String,
    val listenerCount: Int = 0,
    val isPrivate: Boolean = false,
    val isLive: Boolean = true
)

@Entity(tableName = "participants")
data class ParticipantEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val roomId: Int,
    val userId: String,
    val userName: String,
    val userAvatar: String,
    val role: String, // "host", "speaker", "listener"
    val isMuted: Boolean = false,
    val isSpeaking: Boolean = false,
    val seatIndex: Int = -1 // -1 for listeners, 0 to 11 for speakers
)

@Entity(tableName = "follows")
data class FollowEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val followerId: String,
    val followingId: String
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String,
    val amount: Int, // e.g. -1000, +500
    val type: String, // "purchase", "gift"
    val description: String, // e.g. "Sent Diamond to @host_vox"
    val timestamp: Long = System.currentTimeMillis()
)
