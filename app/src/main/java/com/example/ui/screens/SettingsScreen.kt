package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    themeMode: String,
    dynamicColor: Boolean,
    sound: Boolean,
    vibration: Boolean,
    autoCopy: Boolean,
    autoOpenLink: Boolean,
    autoSave: Boolean,
    onThemeChange: (String) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onSoundChange: (Boolean) -> Unit,
    onVibrationChange: (Boolean) -> Unit,
    onAutoCopyChange: (Boolean) -> Unit,
    onAutoOpenLinkChange: (Boolean) -> Unit,
    onAutoSaveChange: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var showDeveloperInfo by remember { mutableStateOf(false) }
    var showCompanyInfo by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("App Settings", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // General Theme Section
            SettingsSectionHeader("Theme & Personalization")
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column {
                    SettingsDropdownRow(
                        title = "App Visual Theme",
                        subtitle = "Current: $themeMode",
                        icon = Icons.Outlined.Palette,
                        options = listOf("SYSTEM", "LIGHT", "DARK"),
                        selectedOption = themeMode,
                        onOptionSelected = onThemeChange,
                        testTag = "theme_dropdown"
                    )
                    Divider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f), modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsSwitchRow(
                        title = "Material You Dynamic Color",
                        subtitle = "Sync interface colors with wallpaper (OS 12+)",
                        icon = Icons.Outlined.ColorLens,
                        checked = dynamicColor,
                        onCheckedChange = onDynamicColorChange,
                        testTag = "dynamic_color_switch"
                    )
                }
            }

            // Scanner Toggles Section
            SettingsSectionHeader("Scanning Preferences")
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column {
                    SettingsSwitchRow(
                        title = "Audio Feedback Beep",
                        subtitle = "Play short chirp beep on decode captures",
                        icon = Icons.Outlined.VolumeUp,
                        checked = sound,
                        onCheckedChange = onSoundChange
                    )
                    Divider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f), modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsSwitchRow(
                        title = "Haptic Vibration Pulse",
                        subtitle = "Vibrate device momentarily on scans",
                        icon = Icons.Outlined.Vibration,
                        checked = vibration,
                        onCheckedChange = onVibrationChange
                    )
                }
            }

            // Automations Section
            SettingsSectionHeader("Scan Workflow Automations")
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column {
                    SettingsSwitchRow(
                        title = "Auto Copy Scans",
                        subtitle = "Copy parsed content directly to clipboard",
                        icon = Icons.Outlined.ContentCopy,
                        checked = autoCopy,
                        onCheckedChange = onAutoCopyChange
                    )
                    Divider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f), modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsSwitchRow(
                        title = "Auto Open Links",
                        subtitle = "Launch browser automatically for safe URL links",
                        icon = Icons.Outlined.OpenInNew,
                        checked = autoOpenLink,
                        onCheckedChange = onAutoOpenLinkChange
                    )
                    Divider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f), modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsSwitchRow(
                        title = "Auto Save History",
                        subtitle = "Persist scans into database without manual prompts",
                        icon = Icons.Outlined.CloudUpload,
                        checked = autoSave,
                        onCheckedChange = onAutoSaveChange
                    )
                }
            }

            // Developer and Credits Section
            SettingsSectionHeader("Credits & Compliance")
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column {
                    SettingsClickableRow(
                        title = "Independent App Developer",
                        subtitle = "Prince AR Abdur Rahman Profile & Bio",
                        icon = Icons.Outlined.Person,
                        onClick = { showDeveloperInfo = !showDeveloperInfo },
                        testTag = "about_developer_row"
                    )
                    AnimatedVisibility(visible = showDeveloperInfo) {
                        DeveloperProfileBlock(context)
                    }

                    Divider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f), modifier = Modifier.padding(horizontal = 16.dp))

                    SettingsClickableRow(
                        title = "NexVora Lab's Ofc",
                        subtitle = "Company Mission & Software Vision",
                        icon = Icons.Outlined.Business,
                        onClick = { showCompanyInfo = !showCompanyInfo },
                        testTag = "about_company_row"
                    )
                    AnimatedVisibility(visible = showCompanyInfo) {
                        CompanyMissionBlock()
                    }
                }
            }

            // Privacy Declaration info footer
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Outlined.Shield, null, tint = Color.Gray, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "100% Secure Offline Scanning Sandbox",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = "All scan decodes and generator codes are calculated, checked, and stored purely locally on your device. Zero telemetry, zero web servers tracking, and zero account registration required.",
                        fontSize = 11.sp,
                        color = Color.LightGray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 8.dp)
    )
}

@Composable
fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String = ""
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(subtitle, fontSize = 11.sp, color = Color.Gray)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun SettingsDropdownRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
    testTag: String = ""
) {
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clickable { expanded = true }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(subtitle, fontSize = 11.sp, color = Color.Gray)
        }
        Box {
            Text(
                text = selectedOption,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { opt ->
                    DropdownMenuItem(
                        text = { Text(opt) },
                        onClick = {
                            onOptionSelected(opt)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsClickableRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String = ""
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(subtitle, fontSize = 11.sp, color = Color.Gray)
        }
        Icon(Icons.Default.ChevronRight, null, tint = Color.Gray)
    }
}

@Composable
fun DeveloperProfileBlock(context: Context) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Prince AR Abdur Rahman", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
        Text(
            text = "Independent App Developer passionate about building modern Android applications, productivity tools, AI-powered experiences, media players, educational apps, and next-generation digital products.",
            fontSize = 12.sp,
            color = Color.LightGray
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        Text("Contact Developer directly via social networks:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.Gray)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { launchUrl(context, "https://www.facebook.com/share/1BNn32qoJo/") },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text("Facebook Profile", fontSize = 11.sp)
            }
            Button(
                onClick = { launchUrl(context, "https://www.instagram.com/ur___abdur____rahman__2008") },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text("Instagram", fontSize = 11.sp)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { launchUrl(context, "https://wa.me/8801707424006") },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text("WhatsApp 1", fontSize = 11.sp)
            }
            Button(
                onClick = { launchUrl(context, "https://wa.me/8801796951709") },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text("WhatsApp 2", fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun CompanyMissionBlock() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text("NexVora Lab's Ofc", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
        Text(
            text = "NexVora Lab's Ofc focuses on creating innovative Android applications designed to improve productivity, entertainment, learning, and digital experiences.",
            fontSize = 12.sp,
            color = Color.LightGray
        )
        Text(
            text = "Mission Statement:\nBuild fast, beautiful, privacy-friendly, and user-focused applications accessible to everyone.",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.Gray,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

private fun launchUrl(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    } catch (e: Exception) {
        // No browser
    }
}
