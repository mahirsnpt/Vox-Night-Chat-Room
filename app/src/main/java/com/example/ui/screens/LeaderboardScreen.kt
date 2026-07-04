package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserEntity
import com.example.ui.VoxViewModel
import com.example.ui.theme.*

@Composable
fun LeaderboardTabContent(viewModel: VoxViewModel) {
    var selectedTab by remember { mutableStateOf("gifters") } // "gifters" or "hosts"
    val allUsers by viewModel.leaderboardUsers.collectAsState()

    val podiumUsers = remember(allUsers) {
        // Pre-sorted users by level/coins in prepopulated list
        // Lia_Vox (Silver), KingXeno (Gold), CyberGems (Bronze)
        allUsers.filter { it.id == "@lia_vox" || it.id == "@king_xeno" || it.id == "@cyber_gems" }
    }

    val goldWinner = podiumUsers.find { it.id == "@king_xeno" }
    val silverWinner = podiumUsers.find { it.id == "@lia_vox" }
    val bronzeWinner = podiumUsers.find { it.id == "@cyber_gems" }

    val rankedList = remember(allUsers) {
        allUsers.filter { it.id != "@lia_vox" && it.id != "@king_xeno" && it.id != "@cyber_gems" }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        // --- TITLE HEADER ---
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            Text(
                text = "WEEKLY STARS",
                style = MaterialTheme.typography.displayMedium,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = OnSurface,
                letterSpacing = 2.sp
            )
            Text(
                text = "Ends in 2d 14h 22m",
                style = MaterialTheme.typography.labelMedium,
                color = GrayText
            )
        }

        // --- SUB TABS ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .background(SurfaceContainer, RoundedCornerShape(27.dp))
                .border(1.dp, OutlineColor.copy(alpha = 0.3f), RoundedCornerShape(27.dp))
                .padding(4.dp)
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(23.dp))
                        .background(if (selectedTab == "gifters") PrimaryNeonPink.copy(alpha = 0.15f) else Color.Transparent)
                        .border(
                            if (selectedTab == "gifters") 1.dp else 0.dp,
                            if (selectedTab == "gifters") PrimaryNeonPink else Color.Transparent,
                            RoundedCornerShape(23.dp)
                        )
                        .clickable { selectedTab = "gifters" },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Top Gifters",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selectedTab == "gifters") PrimaryNeonPink else OnSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(23.dp))
                        .background(if (selectedTab == "hosts") PrimaryNeonPink.copy(alpha = 0.15f) else Color.Transparent)
                        .border(
                            if (selectedTab == "hosts") 1.dp else 0.dp,
                            if (selectedTab == "hosts") PrimaryNeonPink else Color.Transparent,
                            RoundedCornerShape(23.dp)
                        )
                        .clickable { selectedTab = "hosts" },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Top Hosts",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selectedTab == "hosts") PrimaryNeonPink else OnSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- PODIUM (TOP 3 STARS) ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.Bottom
        ) {
            // SILVER (2ND PLACE)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Box(contentAlignment = Alignment.BottomCenter) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .border(2.dp, Color(0xFFC0C0C0), CircleShape)
                            .background(SurfaceContainer)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(Color(0xFFE2E2E2), Color(0xFF8E8E82))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("S", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                        }
                    }
                    // Medal
                    Icon(
                        imageVector = Icons.Default.Stars,
                        contentDescription = "2nd Place",
                        tint = Color(0xFFC0C0C0),
                        modifier = Modifier
                            .size(32.dp)
                            .offset(y = 12.dp)
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = silverWinner?.displayName ?: "Lia_Vox",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = OnSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (selectedTab == "gifters") "1.8M Coins" else "45.2h Live",
                    style = MaterialTheme.typography.labelMedium,
                    color = SecondaryAccent,
                    fontWeight = FontWeight.Bold
                )
            }

            // GOLD (1ST PLACE - CENTER & SCALED)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1.2f)
                    .offset(y = (-16).dp)
            ) {
                Box(contentAlignment = Alignment.BottomCenter) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .border(3.dp, Color(0xFFFFD700), CircleShape)
                            .background(SurfaceContainer)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(Color(0xFFFFEA79), Color(0xFFD4AF37))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("G", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 32.sp)
                        }
                    }
                    // Crown
                    Icon(
                        imageVector = Icons.Default.WorkspacePremium,
                        contentDescription = "1st Place",
                        tint = Color(0xFFFFD700),
                        modifier = Modifier
                            .size(42.dp)
                            .offset(y = 16.dp)
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = goldWinner?.displayName ?: "KingXeno",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = OnSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (selectedTab == "gifters") "2.5M Coins" else "78.4h Live",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PrimaryNeonPink,
                    fontWeight = FontWeight.Bold
                )
            }

            // BRONZE (3RD PLACE)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Box(contentAlignment = Alignment.BottomCenter) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .border(2.dp, Color(0xFFCD7F32), CircleShape)
                            .background(SurfaceContainer)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(Color(0xFFE5A96E), Color(0xFF905E32))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("B", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                        }
                    }
                    // Medal
                    Icon(
                        imageVector = Icons.Default.Stars,
                        contentDescription = "3rd Place",
                        tint = Color(0xFFCD7F32),
                        modifier = Modifier
                            .size(32.dp)
                            .offset(y = 12.dp)
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = bronzeWinner?.displayName ?: "CyberGems",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = OnSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (selectedTab == "gifters") "1.2M Coins" else "28.1h Live",
                    style = MaterialTheme.typography.labelMedium,
                    color = TertiaryCyan,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- ROW OF HEADERS ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("RANK & USER", style = MaterialTheme.typography.labelMedium, color = GrayText)
            Text("CONTRIBUTION", style = MaterialTheme.typography.labelMedium, color = GrayText)
        }

        // --- LIST 4 - 10 ---
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(rankedList.take(6)) { user ->
                val index = rankedList.indexOf(user) + 4
                val contributionVal = when (index) {
                    4 -> "850k"
                    5 -> "720k"
                    6 -> "690k"
                    7 -> "540k"
                    8 -> "320k"
                    else -> "180k"
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainer.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "0$index",
                                style = MaterialTheme.typography.labelLarge,
                                color = GrayText,
                                modifier = Modifier.width(32.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(SecondaryNeonPurple),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = user.displayName.take(1).uppercase(),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = user.displayName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OnSurface
                                )
                                Text(
                                    text = "LEVEL ${user.level}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SecondaryAccent
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = if (selectedTab == "gifters") "$contributionVal" else "${(50 - index * 4)}h",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryNeonPink
                            )
                            Text(
                                text = if (selectedTab == "gifters") "COINS" else "HOURS",
                                style = MaterialTheme.typography.labelMedium,
                                color = GrayText
                            )
                        }
                    }
                }
            }
        }
    }
}
