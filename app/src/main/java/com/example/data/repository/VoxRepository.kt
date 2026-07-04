package com.example.data.repository

import com.example.data.local.VoxDao
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class VoxRepository(private val voxDao: VoxDao) {

    // Current logged-in user state ID
    var currentUserId: String = "@vox_legend"

    // Exposed Flows
    val activeUser: Flow<UserEntity?> = voxDao.getUser(currentUserId)
    val activeRooms: Flow<List<RoomEntity>> = voxDao.getActiveRooms()
    val allUsers: Flow<List<UserEntity>> = voxDao.getAllUsers()

    fun getRoom(roomId: Int): Flow<RoomEntity?> = voxDao.getRoom(roomId)
    fun getParticipants(roomId: Int): Flow<List<ParticipantEntity>> = voxDao.getParticipants(roomId)
    fun getTransactions(userId: String): Flow<List<TransactionEntity>> = voxDao.getTransactions(userId)

    suspend fun getUserSync(userId: String): UserEntity? = voxDao.getUserSync(userId)
    suspend fun getRoomSync(roomId: Int): RoomEntity? = voxDao.getRoomSync(roomId)
    suspend fun getParticipantsSync(roomId: Int): List<ParticipantEntity> = voxDao.getParticipantsSync(roomId)
    suspend fun isFollowing(followerId: String, followingId: String): Boolean = voxDao.isFollowing(followerId, followingId)

    // Mutations
    suspend fun insertUser(user: UserEntity) = voxDao.insertUser(user)
    suspend fun updateUser(user: UserEntity) = voxDao.updateUser(user)
    suspend fun getAllUsersSync(): List<UserEntity> = voxDao.getAllUsersSync()

    suspend fun createRoom(title: String, category: String, isPrivate: Boolean, creator: UserEntity): Int {
        val room = RoomEntity(
            title = title,
            category = category,
            hostId = creator.id,
            hostName = creator.displayName,
            hostAvatar = creator.avatarUrl,
            listenerCount = 1,
            isPrivate = isPrivate,
            isLive = true
        )
        val roomId = voxDao.insertRoom(room).toInt()
        
        // Add host as first participant
        val hostParticipant = ParticipantEntity(
            roomId = roomId,
            userId = creator.id,
            userName = creator.displayName,
            userAvatar = creator.avatarUrl,
            role = "host",
            isMuted = false,
            isSpeaking = false,
            seatIndex = 0
        )
        voxDao.insertParticipant(hostParticipant)
        return roomId
    }

    suspend fun updateRoom(room: RoomEntity) = voxDao.updateRoom(room)
    suspend fun deleteRoomById(roomId: Int) = voxDao.deleteRoomById(roomId)

    suspend fun addParticipant(roomId: Int, userId: String, name: String, avatar: String, role: String, seatIndex: Int) {
        val participant = ParticipantEntity(
            roomId = roomId,
            userId = userId,
            userName = name,
            userAvatar = avatar,
            role = role,
            isMuted = false,
            isSpeaking = false,
            seatIndex = seatIndex
        )
        voxDao.insertParticipant(participant)
    }

    suspend fun deleteParticipant(roomId: Int, userId: String) = voxDao.deleteParticipant(roomId, userId)
    suspend fun updateParticipant(participant: ParticipantEntity) = voxDao.updateParticipant(participant)

    suspend fun toggleFollow(followerId: String, followingId: String) {
        val following = voxDao.isFollowing(followerId, followingId)
        if (following) {
            voxDao.deleteFollow(followerId, followingId)
            // Adjust follower/following count in background
            val f = voxDao.getUserSync(followerId)
            val t = voxDao.getUserSync(followingId)
            if (f != null) voxDao.updateUser(f.copy(followingCount = (f.followingCount - 1).coerceAtLeast(0)))
            if (t != null) voxDao.updateUser(t.copy(followersCount = (t.followersCount - 1).coerceAtLeast(0)))
        } else {
            voxDao.insertFollow(FollowEntity(followerId = followerId, followingId = followingId))
            val f = voxDao.getUserSync(followerId)
            val t = voxDao.getUserSync(followingId)
            if (f != null) voxDao.updateUser(f.copy(followingCount = f.followingCount + 1))
            if (t != null) voxDao.updateUser(t.copy(followersCount = t.followersCount + 1))
        }
    }

    suspend fun sendGift(senderId: String, recipientId: String, giftName: String, coinCost: Int): Boolean {
        val sender = voxDao.getUserSync(senderId) ?: return false
        if (sender.coins < coinCost) return false

        // Deduct coins from sender
        voxDao.updateUser(sender.copy(coins = sender.coins - coinCost))

        // Record transaction
        val tx = TransactionEntity(
            userId = senderId,
            amount = -coinCost,
            type = "gift",
            description = "Sent $giftName to $recipientId"
        )
        voxDao.insertTransaction(tx)

        // Increment recipient coins if it is a real user in DB
        val recipient = voxDao.getUserSync(recipientId)
        if (recipient != null) {
            voxDao.updateUser(recipient.copy(coins = recipient.coins + coinCost))
        }
        return true
    }

    suspend fun buyCoins(userId: String, coinsToAdd: Int, costDollars: Double): Boolean {
        val user = voxDao.getUserSync(userId) ?: return false
        voxDao.updateUser(user.copy(coins = user.coins + coinsToAdd))

        // Record transaction
        val tx = TransactionEntity(
            userId = userId,
            amount = coinsToAdd,
            type = "purchase",
            description = "Purchased Coins Package (+$coinsToAdd)"
        )
        voxDao.insertTransaction(tx)
        return true
    }

    // Prepopulate DB with gorgeous mock data
    suspend fun prepopulateSampleData() {
        val existingUser = voxDao.getUserSync(currentUserId)
        if (existingUser != null) {
            return // Database already populated
        }

        // 1. Create Main User
        val mainUser = UserEntity(
            id = "@vox_legend",
            username = "vox_legend",
            displayName = "Vox Legend",
            avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=300&q=80",
            bio = "Socializing at the speed of sound. 🎙️",
            coins = 2450,
            level = 45,
            followersCount = 1200,
            followingCount = 850,
            onboardingCompleted = true,
            interests = "Music,Gaming,Tech"
        )
        voxDao.insertUser(mainUser)

        // 2. Create other popular users
        val users = listOf(
            UserEntity("@host_vox", "alex_rivers", "Alex Rivers", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=300&q=80", "Tech podcaster & tech lounge host.", 1500000, 52, 18200, 290, true, "Tech,Sci-Fi,Crypto"),
            UserEntity("@jordan_dev", "jordan_dev", "Jordan_Dev", "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=300&q=80", "System Architect. Lofi coding listener.", 43000, 38, 5400, 420, true, "Tech,Gaming,Music"),
            UserEntity("@sarah_ai", "sarah_ai", "Sarah AI", "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=300&q=80", "Building the artificial voice frontier.", 92000, 42, 8300, 680, true, "Tech,Art,Comedy"),
            UserEntity("@lia_vox", "lia_vox", "Lia_Vox", "https://images.unsplash.com/photo-1524504388940-b1c1722653e1?auto=format&fit=crop&w=300&q=80", "Vinyl collector & acoustic stream master.", 1800000, 31, 23500, 1100, true, "Music,Art,Wellness"),
            UserEntity("@king_xeno", "king_xeno", "KingXeno", "https://images.unsplash.com/photo-1501196354995-cbb51c65aaea?auto=format&fit=crop&w=300&q=80", "Retro synthesizers are my love language.", 2500000, 61, 95000, 310, true, "Music,Crypto,Comedy"),
            UserEntity("@cyber_gems", "cyber_gems", "CyberGems", "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=300&q=80", "Gaming all night. Streaming all day.", 1200000, 24, 1500, 95, true, "Gaming,Crypto,Movies"),
            UserEntity("@neon_dreamer", "neon_dreamer", "NeonDreamer", "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=300&q=80", "Living in a neon glow.", 850000, 42, 12500, 430, true, "Music,Dating,Wellness"),
            UserEntity("@bass_drop", "bass_drop", "BassDrop", "https://images.unsplash.com/photo-1489980508314-941910ded1f4?auto=format&fit=crop&w=300&q=80", "Deeper bass, higher hopes.", 720000, 38, 11400, 350, true, "Music,Gaming,Sports"),
            UserEntity("@vibe_check", "vibe_check", "VibeCheck", "https://images.unsplash.com/photo-1544005313-94ddf0286df2?auto=format&fit=crop&w=300&q=80", "Casual chats only.", 690000, 31, 8900, 780, true, "Comedy,Dating,Movies")
        )
        for (u in users) {
            voxDao.insertUser(u)
        }

        // 3. Create active rooms
        val techRoom = RoomEntity(
            id = 1,
            title = "Late Night Tech Talk",
            category = "Tech",
            hostId = "@host_vox",
            hostName = "Alex Rivers",
            hostAvatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=300&q=80",
            listenerCount = 1248,
            isPrivate = false,
            isLive = true
        )
        val gamingRoom = RoomEntity(
            id = 2,
            title = "Gaming Vibes Only",
            category = "Games",
            hostId = "@bass_drop",
            hostName = "BassDrop",
            hostAvatar = "https://images.unsplash.com/photo-1489980508314-941910ded1f4?auto=format&fit=crop&w=300&q=80",
            listenerCount = 450,
            isPrivate = false,
            isLive = true
        )
        val chillRoom = RoomEntity(
            id = 3,
            title = "Rainy Day Beats",
            category = "Trending",
            hostId = "@neon_dreamer",
            hostName = "NeonDreamer",
            hostAvatar = "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=300&q=80",
            listenerCount = 2800,
            isPrivate = false,
            isLive = true
        )
        val technoRoom = RoomEntity(
            id = 4,
            title = "Underground Techno Set",
            category = "Music",
            hostId = "@lia_vox",
            hostName = "Lia_Vox",
            hostAvatar = "https://images.unsplash.com/photo-1524504388940-b1c1722653e1?auto=format&fit=crop&w=300&q=80",
            listenerCount = 9100,
            isPrivate = false,
            isLive = true
        )
        
        voxDao.insertRoom(techRoom)
        voxDao.insertRoom(gamingRoom)
        voxDao.insertRoom(chillRoom)
        voxDao.insertRoom(technoRoom)

        // 4. Create initial speakers for tech room (Room ID 1)
        val techSpeakers = listOf(
            ParticipantEntity(roomId = 1, userId = "@host_vox", userName = "Alex Rivers", userAvatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=300&q=80", role = "host", isMuted = false, isSpeaking = false, seatIndex = 0),
            ParticipantEntity(roomId = 1, userId = "@jordan_dev", userName = "Jordan_Dev", userAvatar = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=300&q=80", role = "speaker", isMuted = false, isSpeaking = true, seatIndex = 1),
            ParticipantEntity(roomId = 1, userId = "@sarah_ai", userName = "Sarah AI", userAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=300&q=80", role = "speaker", isMuted = true, isSpeaking = false, seatIndex = 2),
            ParticipantEntity(roomId = 1, userId = "@pixel_pioneer", userName = "PixelPioneer", userAvatar = "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=300&q=80", role = "speaker", isMuted = false, isSpeaking = false, seatIndex = 3),
            ParticipantEntity(roomId = 1, userId = "@neural_nate", userName = "Neural_Nate", userAvatar = "https://images.unsplash.com/photo-1501196354995-cbb51c65aaea?auto=format&fit=crop&w=300&q=80", role = "speaker", isMuted = false, isSpeaking = false, seatIndex = 4),
            ParticipantEntity(roomId = 1, userId = "@v_synth", userName = "V_Synth", userAvatar = "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=300&q=80", role = "speaker", isMuted = false, isSpeaking = false, seatIndex = 5)
        )
        for (p in techSpeakers) {
            voxDao.insertParticipant(p)
        }

        // 5. Create initial transactions
        val txs = listOf(
            TransactionEntity(userId = "@vox_legend", amount = -1000, type = "gift", description = "Sent Diamond to @host_vox", timestamp = System.currentTimeMillis() - 7200000), // 2h ago
            TransactionEntity(userId = "@vox_legend", amount = 500, type = "purchase", description = "Purchased Coins Package (+500)", timestamp = System.currentTimeMillis() - 86400000), // Yesterday
            TransactionEntity(userId = "@vox_legend", amount = -50, type = "gift", description = "Sent Heart to @neon_dj", timestamp = System.currentTimeMillis() - 86400000 * 3)
        )
        for (tx in txs) {
            voxDao.insertTransaction(tx)
        }

        // 6. Prepopulate some followers and follow relations
        voxDao.insertFollow(FollowEntity(followerId = "@vox_legend", followingId = "@host_vox"))
        voxDao.insertFollow(FollowEntity(followerId = "@vox_legend", followingId = "@lia_vox"))
        voxDao.insertFollow(FollowEntity(followerId = "@host_vox", followingId = "@vox_legend"))
        voxDao.insertFollow(FollowEntity(followerId = "@sarah_ai", followingId = "@vox_legend"))
    }
}
