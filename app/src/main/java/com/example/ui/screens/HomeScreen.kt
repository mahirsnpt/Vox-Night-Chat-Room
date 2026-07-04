package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.RoomEntity
import com.example.ui.VoxViewModel
import com.example.ui.theme.*

@Composable
fun HomeScreen(
    viewModel: VoxViewModel,
    onNavigateToRoom: (Int) -> Unit,
    onNavigateToLogin: () -> Unit
) {
    var selectedTab by remember { mutableStateOf("explore") } // "explore", "leaderboard", "wallet", "profile"
    var showCreateRoomDialog by remember { mutableStateOf(false) }

    val currentUser by viewModel.currentUser.collectAsState()

    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it }
            )
        },
        floatingActionButton = {
            if (selectedTab == "explore") {
                FloatingActionButton(
                    onClick = { showCreateRoomDialog = true },
                    containerColor = PrimaryNeonPink,
                    contentColor = OnBackground,
                    shape = CircleShape,
                    modifier = Modifier
                        .testTag("create_room_fab")
                        .padding(bottom = 16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Create Room",
                        tint = OnBackground,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        },
        containerColor = DarkBackground,
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                "explore" -> ExploreTabContent(
                    viewModel = viewModel,
                    onJoinRoom = onNavigateToRoom
                )
                "leaderboard" -> LeaderboardTabContent(viewModel = viewModel)
                "wallet" -> WalletTabContent(viewModel = viewModel)
                "profile" -> ProfileTabContent(viewModel = viewModel, onLogout = {
                    onNavigateToLogin()
                })
            }

            if (showCreateRoomDialog) {
                CreateRoomDialog(
                    onDismiss = { showCreateRoomDialog = false },
                    onCreateRoom = { title, category, isPrivate ->
                        viewModel.createRoom(title, category, isPrivate)
                        showCreateRoomDialog = false
                    }
                )
            }
        }
    }
}

@Composable
fun ExploreTabContent(
    viewModel: VoxViewModel,
    onJoinRoom: (Int) -> Unit
) {
    var selectedCategory by remember { mutableStateOf("Trending") }
    val activeRooms by viewModel.activeRooms.collectAsState()
    val categories = listOf("Trending", "New", "Following", "Games", "Music")

    val filteredRooms = remember(activeRooms, selectedCategory) {
        if (selectedCategory == "Trending") activeRooms 
        else activeRooms.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // --- TOP APP BAR ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "VOX NIGHTS",
                style = MaterialTheme.typography.displayMedium,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = PrimaryNeonPink,
                modifier = Modifier.testTag("home_header_title")
            )
            IconButton(
                onClick = {},
                modifier = Modifier
                    .background(SurfaceContainer, CircleShape)
                    .border(1.dp, OutlineColor.copy(alpha = 0.3f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = OnBackground
                )
            }
        }

        // --- FILTER CATEGORY ROW ---
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(categories) { category ->
                val isSelected = selectedCategory == category
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isSelected) PrimaryNeonPink else SurfaceContainer)
                        .border(
                            1.dp,
                            if (isSelected) TertiaryCyan else OutlineColor.copy(alpha = 0.3f),
                            RoundedCornerShape(20.dp)
                        )
                        .clickable { selectedCategory = category }
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = category,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) OnBackground else OnSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- LIVE FEED CARDS ---
        if (filteredRooms.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.MicExternalOff,
                        contentDescription = "No Live Rooms",
                        tint = GrayText.copy(alpha = 0.5f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No live stages under this category.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = OnSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Click '+' below to start the first one!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = GrayText
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(filteredRooms) { room ->
                    LiveRoomCard(room = room, onJoin = { onJoinRoom(room.id) })
                }
            }
        }
    }
}

@Composable
fun LiveRoomCard(
    room: RoomEntity,
    onJoin: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceContainer),
        border = BorderStroke(1.dp, OutlineColor.copy(alpha = 0.2f)),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onJoin() }
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Live Badge + Category Tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .border(1.dp, PrimaryNeonPink.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                        .background(PrimaryNeonPink.copy(alpha = 0.1f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = room.category.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = PrimaryNeonPink,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(Color.Red, CircleShape)
                    )
                    Text(
                        text = "LIVE",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.Red,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Room Title
            Text(
                text = room.title,
                style = MaterialTheme.typography.titleLarge,
                color = OnSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Host & Listeners Meta
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Host Avatar + DisplayName
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(SecondaryNeonPurple),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = room.hostName.take(1).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = room.hostName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Listeners Count
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Headset,
                        contentDescription = "Listeners",
                        tint = TertiaryCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (room.listenerCount >= 1000) "${(room.listenerCount / 1000.0).toString().take(3)}k" else "${room.listenerCount}",
                        style = MaterialTheme.typography.labelLarge,
                        color = TertiaryCyan,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun CreateRoomDialog(
    onDismiss: () -> Unit,
    onCreateRoom: (String, String, Boolean) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Music") }
    var isPrivate by remember { mutableStateOf(false) }

    val categories = listOf("Music", "Tech", "Gaming", "Chill", "Comedy")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Launch Live Stage",
                color = OnSurface,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Room Title input
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "ROOM TITLE",
                        style = MaterialTheme.typography.labelMedium,
                        color = SecondaryAccent,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        placeholder = { Text("What are we talking about?", color = GrayText.copy(alpha = 0.5f)) },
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

                // Category Selection
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "CATEGORY",
                        style = MaterialTheme.typography.labelMedium,
                        color = SecondaryAccent,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(categories) { cat ->
                            val isSelected = category == cat
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) PrimaryNeonPink else SurfaceContainer)
                                    .clickable { category = cat }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = cat,
                                    color = if (isSelected) OnBackground else OnSurfaceVariant,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }

                // Private room toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Private Room",
                            style = MaterialTheme.typography.titleMedium,
                            color = OnSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Only invitees can speak or listen.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isPrivate,
                        onCheckedChange = { isPrivate = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = PrimaryNeonPink,
                            checkedTrackColor = PrimaryNeonPink.copy(alpha = 0.4f)
                        )
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotEmpty()) {
                        onCreateRoom(title, category, isPrivate)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeonPink),
                enabled = title.isNotEmpty(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("LAUNCH", fontWeight = FontWeight.Bold, color = OnBackground)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = GrayText)
            }
        },
        containerColor = DarkSurface,
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
fun BottomNavigationBar(
    selectedTab: String,
    onTabSelected: (String) -> Unit
) {
    NavigationBar(
        containerColor = DarkSurface.copy(alpha = 0.95f),
        tonalElevation = 8.dp,
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        NavigationBarItem(
            selected = selectedTab == "explore",
            onClick = { onTabSelected("explore") },
            icon = { Icon(imageVector = Icons.Default.Explore, contentDescription = "Explore") },
            label = { Text("Explore", style = MaterialTheme.typography.labelMedium) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PrimaryNeonPink,
                selectedTextColor = PrimaryNeonPink,
                indicatorColor = PrimaryNeonPink.copy(alpha = 0.15f),
                unselectedIconColor = OnSurfaceVariant,
                unselectedTextColor = OnSurfaceVariant
            )
        )
        NavigationBarItem(
            selected = selectedTab == "leaderboard",
            onClick = { onTabSelected("leaderboard") },
            icon = { Icon(imageVector = Icons.Default.Leaderboard, contentDescription = "Leaderboard") },
            label = { Text("Stars", style = MaterialTheme.typography.labelMedium) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PrimaryNeonPink,
                selectedTextColor = PrimaryNeonPink,
                indicatorColor = PrimaryNeonPink.copy(alpha = 0.15f),
                unselectedIconColor = OnSurfaceVariant,
                unselectedTextColor = OnSurfaceVariant
            )
        )
        NavigationBarItem(
            selected = selectedTab == "wallet",
            onClick = { onTabSelected("wallet") },
            icon = { Icon(imageVector = Icons.Default.AccountBalanceWallet, contentDescription = "Wallet") },
            label = { Text("Wallet", style = MaterialTheme.typography.labelMedium) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PrimaryNeonPink,
                selectedTextColor = PrimaryNeonPink,
                indicatorColor = PrimaryNeonPink.copy(alpha = 0.15f),
                unselectedIconColor = OnSurfaceVariant,
                unselectedTextColor = OnSurfaceVariant
            )
        )
        NavigationBarItem(
            selected = selectedTab == "profile",
            onClick = { onTabSelected("profile") },
            icon = { Icon(imageVector = Icons.Default.Person, contentDescription = "Profile") },
            label = { Text("Profile", style = MaterialTheme.typography.labelMedium) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PrimaryNeonPink,
                selectedTextColor = PrimaryNeonPink,
                indicatorColor = PrimaryNeonPink.copy(alpha = 0.15f),
                unselectedIconColor = OnSurfaceVariant,
                unselectedTextColor = OnSurfaceVariant
            )
        )
    }
}
