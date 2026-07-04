package com.example.data.local

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface VoxDao {
    // --- USER QUERIES ---
    @Query("SELECT * FROM users WHERE id = :id")
    fun getUser(id: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getUserSync(id: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("SELECT * FROM users ORDER BY level DESC")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users ORDER BY level DESC")
    suspend fun getAllUsersSync(): List<UserEntity>

    // --- ROOM QUERIES ---
    @Query("SELECT * FROM rooms WHERE isLive = 1")
    fun getActiveRooms(): Flow<List<RoomEntity>>

    @Query("SELECT * FROM rooms WHERE id = :roomId")
    fun getRoom(roomId: Int): Flow<RoomEntity?>

    @Query("SELECT * FROM rooms WHERE id = :roomId")
    suspend fun getRoomSync(roomId: Int): RoomEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoom(room: RoomEntity): Long

    @Update
    suspend fun updateRoom(room: RoomEntity)

    @Delete
    suspend fun deleteRoom(room: RoomEntity)

    @Query("DELETE FROM rooms WHERE id = :roomId")
    suspend fun deleteRoomById(roomId: Int)

    // --- PARTICIPANT QUERIES ---
    @Query("SELECT * FROM participants WHERE roomId = :roomId ORDER BY seatIndex ASC, id ASC")
    fun getParticipants(roomId: Int): Flow<List<ParticipantEntity>>

    @Query("SELECT * FROM participants WHERE roomId = :roomId")
    suspend fun getParticipantsSync(roomId: Int): List<ParticipantEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParticipant(participant: ParticipantEntity)

    @Update
    suspend fun updateParticipant(participant: ParticipantEntity)

    @Query("DELETE FROM participants WHERE roomId = :roomId AND userId = :userId")
    suspend fun deleteParticipant(roomId: Int, userId: String)

    @Query("DELETE FROM participants WHERE roomId = :roomId")
    suspend fun clearParticipants(roomId: Int)

    // --- FOLLOW QUERIES ---
    @Query("SELECT * FROM follows WHERE followerId = :userId")
    fun getFollowing(userId: String): Flow<List<FollowEntity>>

    @Query("SELECT * FROM follows WHERE followingId = :userId")
    fun getFollowers(userId: String): Flow<List<FollowEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM follows WHERE followerId = :followerId AND followingId = :followingId)")
    suspend fun isFollowing(followerId: String, followingId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFollow(follow: FollowEntity)

    @Query("DELETE FROM follows WHERE followerId = :followerId AND followingId = :followingId")
    suspend fun deleteFollow(followerId: String, followingId: String)

    // --- TRANSACTION QUERIES ---
    @Query("SELECT * FROM transactions WHERE userId = :userId ORDER BY timestamp DESC")
    fun getTransactions(userId: String): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)
}
