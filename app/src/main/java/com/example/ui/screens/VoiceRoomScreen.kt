package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MicOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ParticipantEntity
import com.example.ui.VoxViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceRoomScreen(
    viewModel: VoxViewModel,
    onNavigateBack: () -> Unit
) {
    val activeRoom by viewModel.currentRoom.collectAsState()
    val participants by viewModel.currentRoomParticipants.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val isMuted by viewModel.isMuted.collectAsState()
    val isHandRaised by viewModel.isHandRaised.collectAsState()

    var showGiftSheet by remember { mutableStateOf(false) }
    var activeGiftAlert by remember { mutableStateOf<String?>(null) }
    var showChatDialog by remember { mutableStateOf(false) }
    val roomMessages = remember { mutableStateListOf<String>() }

    val coroutineScope = rememberCoroutineScope()

    // Mock initial message
    LaunchedEffect(Unit) {
        if (roomMessages.isEmpty()) {
            roomMessages.add("🎧 Welcome to the stage! Keep it friendly and clean.")
            roomMessages.add("Alex Rivers: Hello everyone, welcome to the Late Night Tech Lounge!")
            roomMessages.add("Sarah AI: Excited to talk about voice synthesizer AI developments today.")
        }
    }

    // Auto dismiss gift alert toast after 3 seconds
    LaunchedEffect(activeGiftAlert) {
        activeGiftAlert?.let {
            delay(3500)
            activeGiftAlert = null
        }
    }

    val speakers = remember(participants) {
        participants.filter { it.role == "host" || it.role == "speaker" }
    }
    val listeners = remember(participants) {
        participants.filter { it.role == "listener" }
    }

    // 12 Seats Map
    val seats = remember(speakers) {
        val list = MutableList<ParticipantEntity?>(12) { null }
        for (speaker in speakers) {
            if (speaker.seatIndex in 0..11) {
                list[speaker.seatIndex] = speaker
            }
        }
        list
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // --- TOP BAR ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = {
                            viewModel.leaveRoom()
                            onNavigateBack()
                        },
                        modifier = Modifier
                            .background(SurfaceContainer, CircleShape)
                            .border(1.dp, OutlineColor.copy(alpha = 0.3f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Exit Room",
                            tint = OnBackground
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = activeRoom?.title ?: "Late Night Tech Lounge",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(TertiaryCyan, CircleShape)
                            )
                            Text(
                                text = "Category: ${activeRoom?.category ?: "Tech"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = GrayText
                            )
                        }
                    }
                }

                // Leave Button
                Button(
                    onClick = {
                        viewModel.leaveRoom()
                        onNavigateBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorContainerColor),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "LEAVE",
                        style = MaterialTheme.typography.labelLarge,
                        color = OnBackground,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // --- SPEAKERS GRID (12 SLOTS) ---
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .weight(1.3f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                itemsIndexed(seats) { index, speaker ->
                    SpeakerSeatCard(
                        seatIndex = index,
                        speaker = speaker,
                        currentUserId = currentUser?.id ?: "",
                        onSeatClicked = {
                            if (speaker == null) {
                                // Join seat
                                viewModel.acceptSpeakerInvite(index)
                            } else if (speaker.userId == currentUser?.id) {
                                // Move back to listener
                                viewModel.removeSpeakerToListeners()
                            }
                        }
                    )
                }
            }

            // --- LISTENERS BAR ---
            Column(
                modifier = Modifier
                    .weight(0.5f)
                    .fillMaxWidth()
                    .background(DarkSurface.copy(alpha = 0.5f))
                    .border(BorderStroke(1.dp, OutlineColor.copy(alpha = 0.1f)))
                    .padding(vertical = 16.dp, horizontal = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "AUDIENCE (${listeners.size + (activeRoom?.listenerCount ?: 45)})",
                        style = MaterialTheme.typography.labelMedium,
                        color = SecondaryAccent,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(listeners) { listener ->
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(SurfaceBright),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = listener.userName.take(1).uppercase(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                    // Additional mock listeners
                    items(listOf("Lia", "Alex", "Zane", "Cody", "Mia", "Zoe", "Rex")) { name ->
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(SurfaceContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = name.take(1).uppercase(),
                                color = GrayText,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            // --- BOTTOM AUDIO CONTROL ACTION TOOLBAR ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Mute mic button
                IconButton(
                    onClick = { viewModel.toggleMute() },
                    modifier = Modifier
                        .size(56.dp)
                        .background(if (isMuted) Color.Red.copy(alpha = 0.2f) else SurfaceContainer, CircleShape)
                        .border(1.dp, if (isMuted) Color.Red else OutlineColor.copy(alpha = 0.3f), CircleShape)
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.Outlined.MicOff else Icons.Outlined.Mic,
                        contentDescription = "Mute Microphone",
                        tint = if (isMuted) Color.Red else OnBackground,
                        modifier = Modifier.size(26.dp)
                    )
                }

                // Chat panel button
                IconButton(
                    onClick = { showChatDialog = true },
                    modifier = Modifier
                        .size(56.dp)
                        .background(SurfaceContainer, CircleShape)
                        .border(1.dp, OutlineColor.copy(alpha = 0.3f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = "Open Chat Drawer",
                        tint = OnBackground,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Raise hand request
                IconButton(
                    onClick = { viewModel.raiseHand() },
                    modifier = Modifier
                        .size(56.dp)
                        .background(if (isHandRaised) PrimaryNeonPink else SurfaceContainer, CircleShape)
                        .border(1.dp, if (isHandRaised) TertiaryCyan else OutlineColor.copy(alpha = 0.3f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.PanTool,
                        contentDescription = "Raise Hand Request",
                        tint = if (isHandRaised) OnBackground else SecondaryAccent,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // SEND GIFT ICON
                Button(
                    onClick = { showGiftSheet = true },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeonPink),
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .height(56.dp)
                        .padding(start = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CardGiftcard,
                            contentDescription = "Send Gift",
                            tint = OnBackground,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SEND GIFT",
                            style = MaterialTheme.typography.labelLarge,
                            color = OnBackground,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // --- FLOATING CELEBRATION TOAST ALERT ---
        AnimatedVisibility(
            visible = activeGiftAlert != null,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 24.dp).padding(top = 16.dp)
        ) {
            activeGiftAlert?.let { alertText ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = SecondaryNeonPurple),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, TertiaryCyan.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = TertiaryCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = alertText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnBackground,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // --- GIFT-SENDER OVERLAY SHEET ---
        if (showGiftSheet) {
            GiftSendingSheet(
                viewModel = viewModel,
                onDismiss = { showGiftSheet = false },
                onGiftSent = { alert ->
                    activeGiftAlert = alert
                    showGiftSheet = false
                }
            )
        }

        // --- CHAT DIALOG OVERLAY ---
        if (showChatDialog) {
            ChatDrawerDialog(
                messages = roomMessages,
                onSendMessage = { text ->
                    roomMessages.add("${currentUser?.displayName ?: "vox_legend"}: $text")
                },
                onDismiss = { showChatDialog = false }
            )
        }
    }
}

@Composable
fun SpeakerSeatCard(
    seatIndex: Int,
    speaker: ParticipantEntity?,
    currentUserId: String,
    onSeatClicked: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onSeatClicked() }
            .testTag("speaker_seat_$seatIndex")
    ) {
        Box(contentAlignment = Alignment.Center) {
            // Circle Avatar
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .border(
                        width = if (speaker != null && speaker.isSpeaking) 3.dp else 1.dp,
                        color = if (speaker != null && speaker.isSpeaking) TertiaryCyan else OutlineColor.copy(alpha = 0.3f),
                        shape = CircleShape
                    )
                    .background(if (speaker == null) SurfaceContainer else SecondaryNeonPurple),
                contentAlignment = Alignment.Center
            ) {
                if (speaker == null) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Join Speaker Seat",
                        tint = GrayText.copy(alpha = 0.6f),
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Text(
                        text = speaker.userName.take(1).uppercase(),
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Crown for Host
            if (speaker != null && speaker.role == "host") {
                Icon(
                    imageVector = Icons.Default.WorkspacePremium,
                    contentDescription = "Host",
                    tint = Color(0xFFFFD700),
                    modifier = Modifier
                        .size(24.dp)
                        .offset(y = (-36).dp)
                )
            }

            // Mute Icon Overlay
            if (speaker != null && speaker.isMuted) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color.Red)
                        .align(Alignment.BottomEnd)
                        .border(1.5.dp, DarkBackground, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MicOff,
                        contentDescription = "Muted",
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = speaker?.userName ?: "Empty Seat",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = if (speaker == null) GrayText else OnSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun GiftSendingSheet(
    viewModel: VoxViewModel,
    onDismiss: () -> Unit,
    onGiftSent: (String) -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val participants by viewModel.currentRoomParticipants.collectAsState()

    val speakers = remember(participants) {
        participants.filter { it.role == "host" || it.role == "speaker" }
    }

    var selectedRecipientId by remember { mutableStateOf(speakers.firstOrNull()?.userId ?: "@host_vox") }
    var selectedGiftName by remember { mutableStateOf("Diamond") }
    var selectedGiftCost by remember { mutableStateOf(1000) }

    val gifts = listOf(
        GiftPack("Rose", 5, Icons.Default.Favorite, PrimaryNeonPink),
        GiftPack("Cake", 50, Icons.Default.Cake, SecondaryAccent),
        GiftPack("Car", 500, Icons.Default.DirectionsCar, TertiaryCyan),
        GiftPack("Diamond", 1000, Icons.Default.Diamond, PrimaryAccent, isHot = true),
        GiftPack("Crown", 5000, Icons.Default.WorkspacePremium, Color(0xFFFFD700))
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable { onDismiss() }
            .background(Color.Black.copy(alpha = 0.6f)),
        contentAlignment = Alignment.BottomCenter
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            border = BorderStroke(1.dp, OutlineColor.copy(alpha = 0.2f)),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false) {} // block click propagation
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Send Animated Gift",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = OnSurface
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = OnSurfaceVariant)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Recipient Selector
                Text(
                    text = "SELECT RECIPIENT",
                    style = MaterialTheme.typography.labelMedium,
                    color = SecondaryAccent,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(speakers) { speaker ->
                        val isSelected = selectedRecipientId == speaker.userId
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isSelected) PrimaryNeonPink.copy(alpha = 0.15f) else SurfaceContainer)
                                .border(
                                    1.dp,
                                    if (isSelected) PrimaryNeonPink else OutlineColor.copy(alpha = 0.3f),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable { selectedRecipientId = speaker.userId }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = speaker.userName,
                                color = if (isSelected) OnSurface else OnSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Gifts Grid
                Text(
                    text = "SELECT GIFT",
                    style = MaterialTheme.typography.labelMedium,
                    color = SecondaryAccent,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    gifts.forEach { gift ->
                        val isSelected = selectedGiftName == gift.name
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isSelected) PrimaryNeonPink.copy(alpha = 0.12f) else SurfaceContainer)
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) PrimaryNeonPink else OutlineColor.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    selectedGiftName = gift.name
                                    selectedGiftCost = gift.cost
                                }
                                .padding(vertical = 12.dp, horizontal = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = gift.icon,
                                    contentDescription = gift.name,
                                    tint = gift.tint,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = gift.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OnSurface
                                )
                                Text(
                                    text = "${gift.cost}c",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PrimaryNeonPink,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Bottom Action + wallet balance
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "YOUR BALANCE",
                            style = MaterialTheme.typography.labelMedium,
                            color = GrayText
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.MonetizationOn,
                                contentDescription = null,
                                tint = PrimaryNeonPink,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${currentUser?.coins ?: 2450} coins",
                                style = MaterialTheme.typography.titleMedium,
                                color = OnSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Button(
                        onClick = {
                            viewModel.sendGift(
                                recipientId = selectedRecipientId,
                                giftName = selectedGiftName,
                                cost = selectedGiftCost,
                                onSuccess = {
                                    onGiftSent("@vox_legend sent a $selectedGiftName to $selectedRecipientId! 🎉")
                                }
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeonPink),
                        enabled = (currentUser?.coins ?: 2450) >= selectedGiftCost,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("SEND GIFT", fontWeight = FontWeight.Bold, color = OnBackground)
                    }
                }
            }
        }
    }
}

@Composable
fun ChatDrawerDialog(
    messages: List<String>,
    onSendMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Live Stage Chat",
                color = OnSurface,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    // Quick representation using a simple column inside row to simulate a simple scroll area
                    item {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.width(260.dp)
                        ) {
                            messages.forEach { msg ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = SurfaceContainer),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = msg,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = OnSurfaceVariant,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Input field
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text("Send a wave to speakers...", color = GrayText.copy(alpha = 0.5f)) },
                    trailingIcon = {
                        IconButton(onClick = {
                            if (text.isNotEmpty()) {
                                onSendMessage(text)
                                text = ""
                            }
                        }) {
                            Icon(imageVector = Icons.Default.Send, contentDescription = "Send", tint = PrimaryNeonPink)
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = OnSurface,
                        unfocusedTextColor = OnSurface,
                        focusedBorderColor = TertiaryCyan,
                        unfocusedBorderColor = OutlineColor.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("CLOSE", color = PrimaryNeonPink)
            }
        },
        containerColor = DarkSurface,
        shape = RoundedCornerShape(24.dp)
    )
}

data class GiftPack(
    val name: String,
    val cost: Int,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val tint: Color,
    val isHot: Boolean = false
)
