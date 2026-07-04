package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.repository.VoxRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class VoxViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val repository = VoxRepository(db.voxDao())

    // UI Navigation State & Current Flow States
    private val _activeRoomId = MutableStateFlow<Int?>(null)
    val activeRoomId: StateFlow<Int?> = _activeRoomId.asStateFlow()

    // Authentication States
    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    // Current User State Flow
    val currentUser: StateFlow<User?> = repository.activeUser
        .map { entity ->
            entity?.let {
                User(
                    id = it.id,
                    username = it.username,
                    displayName = it.displayName,
                    avatarUrl = it.avatarUrl,
                    bio = it.bio,
                    coins = 2450, // default placeholder or persistent balance mapping
                    level = it.level,
                    followersCount = it.followersCount,
                    followingCount = it.followingCount,
                    onboardingCompleted = it.onboardingCompleted,
                    interests = if (it.interests.isEmpty()) emptyList() else it.interests.split(",")
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Current joined room Flow
    @OptIn(ExperimentalCoroutinesApi::class)
    val currentRoom: StateFlow<RoomEntity?> = _activeRoomId
        .flatMapLatest { id ->
            if (id == null) flowOf(null) else repository.getRoom(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Current room participants Flow
    @OptIn(ExperimentalCoroutinesApi::class)
    val currentRoomParticipants: StateFlow<List<ParticipantEntity>> = _activeRoomId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.getParticipants(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All active discovery rooms Flow
    val activeRooms: StateFlow<List<RoomEntity>> = repository.activeRooms
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Leaderboards
    val leaderboardUsers: StateFlow<List<UserEntity>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Transaction histories
    val transactions: StateFlow<List<TransactionEntity>> = repository.getTransactions("@vox_legend")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Temporary Interaction States
    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private val _isHandRaised = MutableStateFlow(false)
    val isHandRaised: StateFlow<Boolean> = _isHandRaised.asStateFlow()

    init {
        viewModelScope.launch {
            repository.prepopulateSampleData()
        }
    }

    // AUTH ACTIONS
    fun handleEmailAuth(email: String, displayName: String, isSignUp: Boolean) {
        viewModelScope.launch {
            val defaultId = "@" + email.substringBefore("@")
            val existing = repository.getUserSync(defaultId)
            if (existing == null) {
                val newUser = UserEntity(
                    id = defaultId,
                    username = email.substringBefore("@"),
                    displayName = displayName.ifEmpty { email.substringBefore("@").replaceFirstChar { it.uppercase() } },
                    avatarUrl = "preset_avatar_1",
                    bio = "Vibe enthusiast. 🎧",
                    coins = 100,
                    level = 1,
                    onboardingCompleted = false
                )
                repository.insertUser(newUser)
                repository.currentUserId = defaultId
            } else {
                repository.currentUserId = defaultId
            }
            _isAuthenticated.value = true
        }
    }

    fun loginWithGoogle() {
        viewModelScope.launch {
            // Google simulation
            val googleId = "@google_user"
            val existing = repository.getUserSync(googleId)
            if (existing == null) {
                repository.insertUser(
                    UserEntity(
                        id = googleId,
                        username = "google_user",
                        displayName = "Google explorer",
                        avatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=300&q=80",
                        bio = "Signed in with Google. Let's talk!",
                        coins = 500,
                        level = 1,
                        onboardingCompleted = false
                    )
                )
            }
            repository.currentUserId = googleId
            _isAuthenticated.value = true
        }
    }

    fun loginWithApple() {
        viewModelScope.launch {
            // Apple simulation
            val appleId = "@apple_user"
            val existing = repository.getUserSync(appleId)
            if (existing == null) {
                repository.insertUser(
                    UserEntity(
                        id = appleId,
                        username = "apple_user",
                        displayName = "Apple listener",
                        avatarUrl = "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?auto=format&fit=crop&w=300&q=80",
                        bio = "Signed in with Apple. High fidelity audio only.",
                        coins = 1000,
                        level = 1,
                        onboardingCompleted = false
                    )
                )
            }
            repository.currentUserId = appleId
            _isAuthenticated.value = true
        }
    }

    // ONBOARDING ACTIONS
    fun saveUsernameAndAvatar(username: String, avatarUrl: String) {
        viewModelScope.launch {
            val user = repository.getUserSync(repository.currentUserId)
            if (user != null) {
                repository.updateUser(user.copy(username = username, displayName = username.replaceFirstChar { it.uppercase() }, avatarUrl = avatarUrl))
            }
        }
    }

    fun saveInterests(interests: List<String>) {
        viewModelScope.launch {
            val user = repository.getUserSync(repository.currentUserId)
            if (user != null) {
                repository.updateUser(user.copy(interests = interests.joinToString(",")))
            }
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            val user = repository.getUserSync(repository.currentUserId)
            if (user != null) {
                repository.updateUser(user.copy(onboardingCompleted = true))
            }
        }
    }

    // ROOM ACTIONS
    fun createRoom(title: String, category: String, isPrivate: Boolean) {
        viewModelScope.launch {
            val user = repository.getUserSync(repository.currentUserId) ?: return@launch
            val roomId = repository.createRoom(title, category, isPrivate, user)
            _activeRoomId.value = roomId
        }
    }

    fun joinRoom(roomId: Int) {
        viewModelScope.launch {
            val user = repository.getUserSync(repository.currentUserId) ?: return@launch
            
            // Add current user as listener
            repository.addParticipant(
                roomId = roomId,
                userId = user.id,
                name = user.displayName,
                avatar = user.avatarUrl,
                role = "listener",
                seatIndex = -1
            )
            
            // Update active room ID
            _activeRoomId.value = roomId
            
            // Fluctuating listener counts simulation
            val room = repository.getRoomSync(roomId)
            if (room != null) {
                repository.updateRoom(room.copy(listenerCount = room.listenerCount + 1))
            }
        }
    }

    fun leaveRoom() {
        viewModelScope.launch {
            val roomId = _activeRoomId.value ?: return@launch
            val userId = repository.currentUserId
            
            // Clear current user participation
            repository.deleteParticipant(roomId, userId)
            
            // Reset active room ID
            _activeRoomId.value = null
            _isMuted.value = false
            _isHandRaised.value = false
        }
    }

    fun toggleMute() {
        viewModelScope.launch {
            val roomId = _activeRoomId.value ?: return@launch
            val userId = repository.currentUserId
            val currentMute = _isMuted.value
            _isMuted.value = !currentMute
            
            // Find participant and update database state
            val participants = repository.getParticipantsSync(roomId)
            val self = participants.find { it.userId == userId }
            if (self != null) {
                repository.updateParticipant(self.copy(isMuted = !currentMute))
            }
        }
    }

    fun raiseHand() {
        val hand = _isHandRaised.value
        _isHandRaised.value = !hand
    }

    fun acceptSpeakerInvite(seatIndex: Int) {
        viewModelScope.launch {
            val roomId = _activeRoomId.value ?: return@launch
            val user = repository.getUserSync(repository.currentUserId) ?: return@launch
            
            // Change role to speaker and assign seat Index
            repository.addParticipant(
                roomId = roomId,
                userId = user.id,
                name = user.displayName,
                avatar = user.avatarUrl,
                role = "speaker",
                seatIndex = seatIndex
            )
            _isHandRaised.value = false
        }
    }

    fun removeSpeakerToListeners() {
        viewModelScope.launch {
            val roomId = _activeRoomId.value ?: return@launch
            val user = repository.getUserSync(repository.currentUserId) ?: return@launch
            
            // Move back to listener pool
            repository.addParticipant(
                roomId = roomId,
                userId = user.id,
                name = user.displayName,
                avatar = user.avatarUrl,
                role = "listener",
                seatIndex = -1
            )
        }
    }

    // GIFTING & WALLET ACTIONS
    fun sendGift(recipientId: String, giftName: String, cost: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val success = repository.sendGift(repository.currentUserId, recipientId, giftName, cost)
            if (success) {
                onSuccess()
            }
        }
    }

    fun buyCoins(coins: Int, cost: Double) {
        viewModelScope.launch {
            repository.buyCoins(repository.currentUserId, coins, cost)
        }
    }

    fun toggleFollowUser(targetUserId: String) {
        viewModelScope.launch {
            repository.toggleFollow(repository.currentUserId, targetUserId)
        }
    }

    fun updateProfile(bio: String) {
        viewModelScope.launch {
            val user = repository.getUserSync(repository.currentUserId)
            if (user != null) {
                repository.updateUser(user.copy(bio = bio))
            }
        }
    }
}

// User UI Model helper mapping to avoid Room Entity collisions in view code
data class User(
    val id: String,
    val username: String,
    val displayName: String,
    val avatarUrl: String,
    val bio: String,
    val coins: Int,
    val level: Int,
    val followersCount: Int,
    val followingCount: Int,
    val onboardingCompleted: Boolean,
    val interests: List<String>
)
