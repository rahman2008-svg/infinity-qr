package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.isSystemInDarkTheme

@Composable
fun HomeScreen(
    historyCount: Int,
    favoritesCount: Int,
    myQrCount: Int,
    onNavigate: (String) -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        visible = true
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(500)) + slideInVertically(
                animationSpec = tween(500),
                initialOffsetY = { 100 }
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp)
            ) {
                // Beautiful Custom Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Styled logo placeholder matching Design HTML
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = RoundedCornerShape(16.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.QrCode,
                                contentDescription = "App Logo",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "Infinity QR",
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "SCANNER & GENERATOR",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.sp
                            )
                        }
                    }

                    // Rounded Bell Indicator on the Right
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Notifications",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Quick Statistics Banner / Hero Main Card (Gradient layout)
                StatsBanner(historyCount, favoritesCount, myQrCount, onNavigate)

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Core Features",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Grid of Actions
                val dashboardItems = remember {
                    listOf(
                        DashboardItem("Scan QR", Icons.Outlined.QrCodeScanner, "scanner/qr", "scan_qr_card"),
                        DashboardItem("Scan Barcode", Icons.Outlined.ViewWeek, "scanner/barcode", "scan_barcode_card"),
                        DashboardItem("Create QR", Icons.Outlined.QrCode, "generator/qr", "create_qr_card"),
                        DashboardItem("Create Barcode", Icons.Outlined.LinearScale, "generator/barcode", "create_barcode_card"),
                        DashboardItem("My QR Folder", Icons.Outlined.FolderSpecial, "my_qr", "my_qr_card"),
                        DashboardItem("History", Icons.Outlined.History, "history", "history_card"),
                        DashboardItem("Favorites", Icons.Outlined.FavoriteBorder, "favorites", "favorites_card"),
                        DashboardItem("Doc Scanner", Icons.Outlined.DocumentScanner, "doc_scanner", "doc_scanner_card"),
                        DashboardItem("Tools & Audit", Icons.Outlined.Handyman, "tools", "tools_card"),
                        DashboardItem("Settings", Icons.Outlined.Settings, "settings", "settings_card")
                    )
                }

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 145.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(dashboardItems) { item ->
                        DashboardCard(item = item, onClick = { onNavigate(item.route) })
                    }
                }
            }
        }
    }
}

@Composable
fun StatsBanner(
    historyCount: Int,
    favoritesCount: Int,
    myQrCount: Int,
    onNavigate: (String) -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val gradientColors = if (isDark) {
        listOf(Color(0xFF312E81), Color(0xFF4C1D95))
    } else {
        listOf(Color(0xFF4F46E5), Color(0xFF6D28D9))
    }

    Card(
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
    ) {
        Column(
            modifier = Modifier
                .background(Brush.linearGradient(colors = gradientColors))
                .padding(24.dp)
                .fillMaxWidth()
        ) {
            // Hero Title & Subtitle matching Web Design HTML Hero Card
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Scan Anything",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "QR, Barcodes, & Documents",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        fontWeight = FontWeight.Medium
                    )
                }

                // Scan Action Icon Box
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.White.copy(alpha = 0.15f), shape = RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.QrCodeScanner,
                        contentDescription = "Scan",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.18f), thickness = 1.dp)
            Spacer(modifier = Modifier.height(18.dp))

            // Embedded statistics row inside the beautiful hero card
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeroStatItem(label = "Scanned", count = historyCount, onClick = { onNavigate("history") })
                Box(modifier = Modifier.width(1.dp).height(32.dp).background(Color.White.copy(alpha = 0.2f)))
                HeroStatItem(label = "Favorites", count = favoritesCount, onClick = { onNavigate("favorites") })
                Box(modifier = Modifier.width(1.dp).height(32.dp).background(Color.White.copy(alpha = 0.2f)))
                HeroStatItem(label = "My Codes", count = myQrCount, onClick = { onNavigate("my_qr") })
            }
        }
    }
}

@Composable
fun HeroStatItem(label: String, count: Int, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 4.dp, horizontal = 12.dp)
    ) {
        Text(
            text = count.toString(),
            fontSize = 22.sp,
            fontWeight = FontWeight.Black,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label.uppercase(),
            fontSize = 9.sp,
            color = Color.White.copy(alpha = 0.75f),
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.sp
        )
    }
}

class CardColors(
    val containerColor: Color,
    val borderColor: Color,
    val contentColor: Color,
    val iconColor: Color
)

@Composable
fun getCardColors(title: String, isDark: Boolean): CardColors {
    return if (isDark) {
        when (title) {
            "Scan QR" -> CardColors(
                containerColor = Color(0xFF1E1B4B),
                borderColor = Color(0xFF312E81),
                contentColor = Color(0xFFEEF2FF),
                iconColor = Color(0xFF818CF8)
            )
            "Scan Barcode" -> CardColors(
                containerColor = Color(0xFF1E1B4B),
                borderColor = Color(0xFF312E81),
                contentColor = Color(0xFFEEF2FF),
                iconColor = Color(0xFF818CF8)
            )
            "Create QR", "Create Barcode" -> CardColors(
                containerColor = Color(0xFF064E3B),
                borderColor = Color(0xFF065F46),
                contentColor = Color(0xFFECFDF5),
                iconColor = Color(0xFF34D399)
            )
            "My QR Folder" -> CardColors(
                containerColor = Color(0xFF7C2D12),
                borderColor = Color(0xFF9A3412),
                contentColor = Color(0xFFFFF7ED),
                iconColor = Color(0xFFFB923C)
            )
            "History" -> CardColors(
                containerColor = Color(0xFF1E3A8A),
                borderColor = Color(0xFF1E40AF),
                contentColor = Color(0xFFEFF6FF),
                iconColor = Color(0xFF60A5FA)
            )
            "Favorites" -> CardColors(
                containerColor = Color(0xFF881337),
                borderColor = Color(0xFF9F1239),
                contentColor = Color(0xFFFFF1F2),
                iconColor = Color(0xFFFB7185)
            )
            "Doc Scanner" -> CardColors(
                containerColor = Color(0xFF581C87),
                borderColor = Color(0xFF6B21A8),
                contentColor = Color(0xFFFAF5FF),
                iconColor = Color(0xFFC084FC)
            )
            "Tools & Audit" -> CardColors(
                containerColor = Color(0xFF1E1B4B),
                borderColor = Color(0xFF312E81),
                contentColor = Color(0xFFEEF2FF),
                iconColor = Color(0xFF818CF8)
            )
            else -> CardColors( // Settings etc.
                containerColor = Color(0xFF1E293B),
                borderColor = Color(0xFF334155),
                contentColor = Color(0xFFE2E8F0),
                iconColor = Color(0xFF94A3B8)
            )
        }
    } else {
        when (title) {
            "Scan QR" -> CardColors(
                containerColor = Color(0xFFEFF6FF),
                borderColor = Color(0xFFDBEAFE),
                contentColor = Color(0xFF1E3A8A),
                iconColor = Color(0xFF3B82F6)
            )
            "Scan Barcode" -> CardColors(
                containerColor = Color(0xFFEFF6FF),
                borderColor = Color(0xFFDBEAFE),
                contentColor = Color(0xFF1E3A8A),
                iconColor = Color(0xFF3B82F6)
            )
            "Create QR", "Create Barcode" -> CardColors(
                containerColor = Color(0xFFECFDF5),
                borderColor = Color(0xFFD1FAE5),
                contentColor = Color(0xFF064E3B),
                iconColor = Color(0xFF10B981)
            )
            "My QR Folder" -> CardColors(
                containerColor = Color(0xFFFFF7ED),
                borderColor = Color(0xFFFFEDD5),
                contentColor = Color(0xFF7C2D12),
                iconColor = Color(0xFFF97316)
            )
            "History" -> CardColors(
                containerColor = Color(0xFFEFF6FF),
                borderColor = Color(0xFFDBEAFE),
                contentColor = Color(0xFF1E3A8A),
                iconColor = Color(0xFF3B82F6)
            )
            "Favorites" -> CardColors(
                containerColor = Color(0xFFFFF1F2),
                borderColor = Color(0xFFFFE4E6),
                contentColor = Color(0xFF881337),
                iconColor = Color(0xFFF43F5E)
            )
            "Doc Scanner" -> CardColors(
                containerColor = Color(0xFFFAF5FF),
                borderColor = Color(0xFFF3E8FF),
                contentColor = Color(0xFF581C87),
                iconColor = Color(0xFFA855F7)
            )
            "Tools & Audit" -> CardColors(
                containerColor = Color(0xFFEEF2FF),
                borderColor = Color(0xFFC7D2FE),
                contentColor = Color(0xFF1E1B4B),
                iconColor = Color(0xFF4F46E5)
            )
            else -> CardColors( // Settings etc.
                containerColor = Color(0xFFF8FAFC),
                borderColor = Color(0xFFE2E8F0),
                contentColor = Color(0xFF0F172A),
                iconColor = Color(0xFF64748B)
            )
        }
    }
}

@Composable
fun DashboardCard(item: DashboardItem, onClick: () -> Unit) {
    val isDark = isSystemInDarkTheme()
    val cardColors = getCardColors(item.title, isDark)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(118.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .testTag(item.testTag),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = cardColors.containerColor
        ),
        border = BorderStroke(1.dp, cardColors.borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(cardColors.iconColor.copy(alpha = 0.12f), shape = RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.title,
                    tint = cardColors.iconColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = item.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = cardColors.contentColor,
                textAlign = TextAlign.Center
            )
        }
    }
}

data class DashboardItem(
    val title: String,
    val icon: ImageVector,
    val route: String,
    val testTag: String
)
