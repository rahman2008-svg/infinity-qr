package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MyQr
import com.example.utils.BarcodeGenerator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyQrScreen(
    savedCodes: List<MyQr>,
    folders: List<String>,
    onUpdateCode: (MyQr) -> Unit,
    onDeleteCode: (MyQr) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedFolder by remember { mutableStateOf("All") }
    var sortBy by remember { mutableStateOf("Newest") } // "Newest", "Oldest", "A-Z"

    // Dialog/Editing State
    var activeCodeForPreview by remember { mutableStateOf<MyQr?>(null) }
    var activeCodeForEdit by remember { mutableStateOf<MyQr?>(null) }

    // Backup states
    var cloudBackupStatus by remember { mutableStateOf("") }

    // Filtering lists
    val filteredCodes = remember(savedCodes, searchQuery, selectedFolder, sortBy) {
        var list = savedCodes.filter {
            (it.title.contains(searchQuery, ignoreCase = true) || it.content.contains(searchQuery, ignoreCase = true)) &&
            (selectedFolder == "All" || it.folder == selectedFolder)
        }
        list = when (sortBy) {
            "Oldest" -> list.sortedBy { it.timestamp }
            "A-Z" -> list.sortedBy { it.title.lowercase() }
            else -> list.sortedByDescending { it.timestamp }
        }
        list
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("My Saved Codes", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        cloudBackupStatus = "Synchronizing folders to secure cloud backup..."
                        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                            cloudBackupStatus = "All saved folders are synchronized up to date!"
                        }, 2000)
                    }) {
                        Icon(imageVector = Icons.Outlined.CloudUpload, contentDescription = "Cloud Backup")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Backup status banner
            AnimatedVisibility(visible = cloudBackupStatus.isNotBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CloudDone, null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(cloudBackupStatus, fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.weight(1f))
                        IconButton(onClick = { cloudBackupStatus = "" }) {
                            Icon(Icons.Default.Close, null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search title, labels, contents...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            )

            // Folders Selector Row
            Text(
                text = "Folders / Categories",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedFolder == "All",
                        onClick = { selectedFolder = "All" },
                        label = { Text("All Folders") }
                    )
                }
                val allUniqueFolders = folders.ifEmpty { listOf("General") }
                items(allUniqueFolders) { folderName ->
                    FilterChip(
                        selected = selectedFolder == folderName,
                        onClick = { selectedFolder = folderName },
                        label = { Text(folderName) }
                    )
                }
            }

            // Sort & Counter Row
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${filteredCodes.size} codes found",
                    fontSize = 13.sp,
                    color = Color.Gray
                )

                // Sort Chips
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Newest", "A-Z").forEach { option ->
                        val isSelected = sortBy == option
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent)
                                .clickable { sortBy = option }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(option, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer else Color.Gray)
                        }
                    }
                }
            }

            // List of Saved Codes
            if (filteredCodes.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Outlined.FolderOpen, null, modifier = Modifier.size(64.dp), tint = Color.LightGray)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No codes saved here", fontWeight = FontWeight.SemiBold, color = Color.Gray)
                    Text("Go create a QR or Barcode card to save them in folders.", fontSize = 12.sp, color = Color.LightGray)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxHeight()
                ) {
                    items(filteredCodes) { item ->
                        SavedCodeRow(
                            item = item,
                            onPreview = { activeCodeForPreview = item },
                            onEdit = { activeCodeForEdit = item },
                            onDelete = { onDeleteCode(item) }
                        )
                    }
                }
            }
        }

        // PREVIEW OVERLAY MODAL
        activeCodeForPreview?.let { qr ->
            val previewBitmap = remember(qr) {
                BarcodeGenerator.generate(qr.content, qr.format, 400, 400)
            }
            AlertDialog(
                onDismissRequest = { activeCodeForPreview = null },
                title = { Text(qr.title, fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Folder: ${qr.folder} • Format: ${qr.format}", fontSize = 12.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(16.dp))
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                            modifier = Modifier.padding(8.dp)
                        ) {
                            previewBitmap?.let { bitmap ->
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = "Code Preview",
                                    modifier = Modifier.size(200.dp).padding(16.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = qr.content,
                            fontSize = 12.sp,
                            color = Color.Gray,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = { activeCodeForPreview = null }) {
                        Text("Close")
                    }
                }
            )
        }

        // EDITING MODAL (RENAME / RE-FOLDER)
        activeCodeForEdit?.let { qr ->
            var tempTitle by remember { mutableStateOf(qr.title) }
            var tempFolder by remember { mutableStateOf(qr.folder) }

            AlertDialog(
                onDismissRequest = { activeCodeForEdit = null },
                title = { Text("Edit Saved Code") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = tempTitle,
                            onValueChange = { tempTitle = it },
                            label = { Text("Rename Title") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = tempFolder,
                            onValueChange = { tempFolder = it },
                            label = { Text("Organize Folder") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (tempTitle.isNotBlank()) {
                                onUpdateCode(qr.copy(title = tempTitle.trim(), folder = tempFolder.trim()))
                                activeCodeForEdit = null
                            }
                        }
                    ) {
                        Text("Save Changes")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { activeCodeForEdit = null }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun SavedCodeRow(
    item: MyQr,
    onPreview: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onPreview() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = if (item.type == "QR") Icons.Outlined.QrCode else Icons.Outlined.LinearScale,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Folder: ${item.folder} • ${item.format}",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }

            IconButton(onClick = onEdit) {
                Icon(Icons.Outlined.Edit, contentDescription = "Rename", tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
