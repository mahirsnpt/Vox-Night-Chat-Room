package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.VoxViewModel
import com.example.ui.theme.*

@Composable
fun OnboardingScreen(
    viewModel: VoxViewModel,
    onNavigateToHome: () -> Unit
) {
    var step by remember { mutableStateOf(1) } // 1, 2, or 3
    val currentUser by viewModel.currentUser.collectAsState()

    // Step 1 States
    var nickname by remember { mutableStateOf("") }
    var selectedAvatar by remember { mutableStateOf("https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=300&q=80") }
    var step1Error by remember { mutableStateOf("") }

    // Step 2 States
    val availableTopics = listOf(
        TopicItem("Music", Icons.Default.MusicNote, PrimaryNeonPink),
        TopicItem("Gaming", Icons.Default.SportsEsports, TertiaryCyan),
        TopicItem("Dating", Icons.Default.Favorite, Color.Red),
        TopicItem("Comedy", Icons.Default.SentimentVerySatisfied, SecondaryAccent),
        TopicItem("Sports", Icons.Default.FitnessCenter, OnBackground),
        TopicItem("Tech", Icons.Default.Memory, TertiaryCyan),
        TopicItem("Art", Icons.Default.Palette, PrimaryNeonPink),
        TopicItem("Wellness", Icons.Default.Spa, SecondaryAccent),
        TopicItem("Crypto", Icons.Default.MonetizationOn, PrimaryAccent),
        TopicItem("Movies", Icons.Default.Movie, TertiaryCyan)
    )
    val selectedTopics = remember { mutableStateListOf<String>() }

    // Preset avatars for step 1
    val presetAvatars = listOf(
        "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=300&q=80",
        "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=300&q=80",
        "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=300&q=80",
        "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=300&q=80"
    )

    // Load initial nickname if user entity loaded
    LaunchedEffect(currentUser) {
        currentUser?.let {
            if (nickname.isEmpty()) {
                nickname = it.username
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .drawBehind {
                drawCircle(
                    color = SecondaryNeonPurple.copy(alpha = 0.1f),
                    radius = 300.dp.toPx(),
                    center = Offset(size.width * 0.1f, size.height * 0.3f)
                )
                drawCircle(
                    color = PrimaryNeonPink.copy(alpha = 0.08f),
                    radius = 350.dp.toPx(),
                    center = Offset(size.width * 0.9f, size.height * 0.7f)
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .navigationBarsPadding()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // --- PROGRESS BAR ---
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "STEP $step OF 3",
                        style = MaterialTheme.typography.labelMedium,
                        color = PrimaryNeonPink,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = when (step) {
                            1 -> "33%"
                            2 -> "66%"
                            else -> "Completed"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = TertiaryCyan
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .background(SurfaceContainer, RoundedCornerShape(3.dp))
                ) {
                    val progressWidthFraction = when (step) {
                        1 -> 0.33f
                        2 -> 0.66f
                        else -> 1f
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressWidthFraction)
                            .fillMaxHeight()
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(PrimaryNeonPink, SecondaryNeonPurple)
                                ),
                                shape = RoundedCornerShape(3.dp)
                            )
                    )
                }
            }

            // --- MAIN SCREEN BODY ---
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = step,
                    transitionSpec = {
                        slideInHorizontally { width -> if (targetState > initialState) width else -width } + fadeIn() togetherWith
                                slideOutHorizontally { width -> if (targetState > initialState) -width else width } + fadeOut()
                    },
                    label = "step_nav"
                ) { currentStep ->
                    when (currentStep) {
                        1 -> Step1Content(
                            nickname = nickname,
                            onNicknameChange = { nickname = it },
                            selectedAvatar = selectedAvatar,
                            onSelectAvatar = { selectedAvatar = it },
                            presetAvatars = presetAvatars,
                            error = step1Error
                        )

                        2 -> Step2Content(
                            topics = availableTopics,
                            selectedTopics = selectedTopics,
                            onToggleTopic = { topic ->
                                if (selectedTopics.contains(topic)) {
                                    selectedTopics.remove(topic)
                                } else {
                                    selectedTopics.add(topic)
                                }
                            }
                        )

                        3 -> Step3Content(
                            nickname = nickname,
                            selectedAvatar = selectedAvatar
                        )
                    }
                }
            }

            // --- BOTTOM PRIMARY ACTIONS ---
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = {
                        when (step) {
                            1 -> {
                                if (nickname.length < 3) {
                                    step1Error = "Nickname must be at least 3 characters."
                                } else {
                                    step1Error = ""
                                    viewModel.saveUsernameAndAvatar(nickname, selectedAvatar)
                                    step = 2
                                }
                            }

                            2 -> {
                                if (selectedTopics.size < 3) {
                                    // Error feedback
                                } else {
                                    viewModel.saveInterests(selectedTopics)
                                    step = 3
                                }
                            }

                            3 -> {
                                viewModel.completeOnboarding()
                                onNavigateToHome()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (step == 2 && selectedTopics.size < 3) SurfaceContainer else PrimaryNeonPink
                    ),
                    shape = RoundedCornerShape(12.dp),
                    enabled = step != 2 || selectedTopics.size >= 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = when (step) {
                                1 -> "CONTINUE"
                                2 -> if (selectedTopics.size < 3) "SELECT ${3 - selectedTopics.size} MORE" else "CONTINUE"
                                else -> "START EXPLORING"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = if (step == 2 && selectedTopics.size < 3) GrayText else OnBackground,
                            fontWeight = FontWeight.Bold
                        )
                        if (step == 3) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = null,
                                tint = OnBackground
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Step1Content(
    nickname: String,
    onNicknameChange: (String) -> Unit,
    selectedAvatar: String,
    onSelectAvatar: (String) -> Unit,
    presetAvatars: List<String>,
    error: String
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Create Your Identity",
            style = MaterialTheme.typography.displayMedium,
            color = OnSurface,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Choose a nickname and pick your digital avatar.",
            style = MaterialTheme.typography.bodyMedium,
            color = OnSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Avatar select grid
        Box(contentAlignment = Alignment.Center) {
            // Main glowing avatar circle
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .clip(CircleShape)
                    .border(3.dp, PrimaryNeonPink, CircleShape)
                    .background(SurfaceContainer)
            ) {
                // Preset or default avatar representation
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            // Style draw placeholder
                            drawRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(SecondaryNeonPurple, PrimaryNeonPink)
                                )
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "CHOOSE A PRESET",
            style = MaterialTheme.typography.labelMedium,
            color = SecondaryAccent,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            presetAvatars.forEachIndexed { idx, url ->
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(if (selectedAvatar == url) PrimaryNeonPink else SurfaceContainer)
                        .border(
                            if (selectedAvatar == url) 2.dp else 1.dp,
                            if (selectedAvatar == url) TertiaryCyan else OutlineColor,
                            CircleShape
                        )
                        .clickable { onSelectAvatar(url) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "V${idx + 1}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Text input for nickname
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "USERNAME / ALIAS",
                style = MaterialTheme.typography.labelMedium,
                color = SecondaryAccent,
                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
            )
            OutlinedTextField(
                value = nickname,
                onValueChange = onNicknameChange,
                placeholder = { Text("@nightowl_99", color = GrayText.copy(alpha = 0.5f)) },
                leadingIcon = { Icon(imageVector = Icons.Default.AlternateEmail, contentDescription = null, tint = OnSurfaceVariant) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = OnSurface,
                    unfocusedTextColor = OnSurface,
                    focusedContainerColor = DarkSurface.copy(alpha = 0.8f),
                    unfocusedContainerColor = DarkSurface.copy(alpha = 0.6f),
                    focusedBorderColor = TertiaryCyan,
                    unfocusedBorderColor = OutlineColor.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            if (error.isNotEmpty()) {
                Text(
                    text = error,
                    color = Color.Red,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(start = 4.dp, top = 8.dp)
                )
            } else {
                Text(
                    text = "Must be at least 3 characters.",
                    style = MaterialTheme.typography.labelMedium,
                    color = GrayText,
                    modifier = Modifier.padding(start = 4.dp, top = 6.dp)
                )
            }
        }
    }
}

@Composable
fun Step2Content(
    topics: List<TopicItem>,
    selectedTopics: List<String>,
    onToggleTopic: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "What's Your Vibe?",
            style = MaterialTheme.typography.displayMedium,
            color = OnSurface,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Select at least 3 topics to personalize your rooms.",
            style = MaterialTheme.typography.bodyMedium,
            color = OnSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Grid of topics
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxHeight(0.85f)
        ) {
            items(topics) { topic ->
                val isSelected = selectedTopics.contains(topic.name)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) topic.tint.copy(alpha = 0.15f) else SurfaceContainer)
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) topic.tint else OutlineColor.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { onToggleTopic(topic.name) }
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = topic.icon,
                            contentDescription = topic.name,
                            tint = if (isSelected) topic.tint else OnSurfaceVariant,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = topic.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) OnSurface else OnSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Step3Content(
    nickname: String,
    selectedAvatar: String
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center) {
            // Animated pulse concentric rings
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .border(1.dp, PrimaryNeonPink.copy(alpha = 0.15f), CircleShape)
            )
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .border(1.dp, SecondaryNeonPurple.copy(alpha = 0.2f), CircleShape)
            )
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(PrimaryNeonPink.copy(alpha = 0.3f), SecondaryNeonPurple.copy(alpha = 0.3f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = PrimaryAccent,
                    modifier = Modifier.size(48.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "You're All Set!",
            style = MaterialTheme.typography.displayMedium,
            color = OnSurface,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Welcome to the Vox Nights ecosystem. The stage is yours.",
            style = MaterialTheme.typography.bodyLarge,
            color = OnSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Verification Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceContainer)
                .border(
                    BorderStroke(
                        1.dp,
                        Brush.linearGradient(colors = listOf(PrimaryNeonPink.copy(alpha = 0.6f), SecondaryNeonPurple.copy(alpha = 0.6f)))
                    ),
                    RoundedCornerShape(16.dp)
                )
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.linearGradient(colors = listOf(SecondaryNeonPurple, PrimaryNeonPink))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("V", color = Color.White, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ID VERIFIED",
                        style = MaterialTheme.typography.labelMedium,
                        color = PrimaryNeonPink,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "@$nickname",
                        style = MaterialTheme.typography.titleMedium,
                        color = OnSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Verified",
                    tint = TertiaryCyan,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

data class TopicItem(
    val name: String,
    val icon: ImageVector,
    val tint: Color
)
