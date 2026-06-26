package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.data.ScanHistory
import com.example.utils.ToolsHelper
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors

@SuppressLint("UnsafeOptInUsageError")
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ScannerScreen(
    scannerType: String, // "qr" or "barcode"
    isContinuous: Boolean = false,
    onResultScanned: (String, String, String) -> Unit, // content, type ("QR"/"BARCODE"), format
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    var flashEnabled by remember { mutableStateOf(false) }
    var zoomRatio by remember { mutableFloatStateOf(1f) }
    var cameraControl: CameraControl? by remember { mutableStateOf(null) }
    var cameraInfo: CameraInfo? by remember { mutableStateOf(null) }

    // Multi Scan / Batch mode lists
    val batchList = remember { mutableStateListOf<ScanHistory>() }
    var showBatchDialog by remember { mutableStateOf(false) }

    // Manual paste fallbacks for virtual emulators
    var fallbackInput by remember { mutableStateOf("") }
    var showFallbackSheet by remember { mutableStateOf(false) }

    // Active detail modal
    var activeDetailResult by remember { mutableStateOf<ScanHistory?>(null) }

    // Trigger CameraX configurations
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }

    // Image/Gallery scanner
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            try {
                val image = InputImage.fromFilePath(context, it)
                val scanner = BarcodeScanning.getClient()
                scanner.process(image)
                    .addOnSuccessListener { barcodes ->
                        if (barcodes.isNotEmpty()) {
                            val barcode = barcodes.first()
                            val rawVal = barcode.rawValue ?: ""
                            val type = if (barcode.format == Barcode.FORMAT_QR_CODE) "QR" else "BARCODE"
                            val format = getFormatString(barcode.format)
                            
                            val result = ToolsHelper.validateQrStructure(rawVal)
                            val scan = ScanHistory(type = type, content = rawVal, format = format, category = result.category)
                            
                            if (isContinuous) {
                                batchList.add(0, scan)
                            } else {
                                activeDetailResult = scan
                            }
                            onResultScanned(rawVal, type, format)
                        } else {
                            ScaffoldMessenger.showToast(context, "No codes found in this image.")
                        }
                    }
                    .addOnFailureListener {
                        ScaffoldMessenger.showToast(context, "Failed to scan image: ${it.localizedMessage}")
                    }
            } catch (e: Exception) {
                ScaffoldMessenger.showToast(context, "Error opening image: ${e.localizedMessage}")
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = if (scannerType == "qr") "QR Camera Scanner" else "Barcode Camera Scanner", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { galleryLauncher.launch("image/*") }) {
                        Icon(imageVector = Icons.Outlined.PhotoLibrary, contentDescription = "Import Gallery")
                    }
                    IconButton(onClick = { showFallbackSheet = true }) {
                        Icon(imageVector = Icons.Outlined.Keyboard, contentDescription = "Simulator Manual Input")
                    }
                }
            )
        },
        containerColor = Color.Black
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (hasCameraPermission) {
                AndroidView(
                    factory = { ctx ->
                        val previewView = PreviewView(ctx)
                        cameraProviderFuture.addListener({
                            val cameraProvider = cameraProviderFuture.get()
                            val preview = Preview.Builder().build().also {
                                it.surfaceProvider = previewView.surfaceProvider
                            }

                            val options = BarcodeScannerOptions.Builder()
                                .setBarcodeFormats(
                                    if (scannerType == "qr") Barcode.FORMAT_QR_CODE 
                                    else Barcode.FORMAT_ALL_FORMATS
                                )
                                .build()
                            val scanner = BarcodeScanning.getClient(options)

                            val imageAnalyzer = ImageAnalysis.Builder()
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build()
                                .also {
                                    it.setAnalyzer(cameraExecutor) { imageProxy ->
                                        val mediaImage = imageProxy.image
                                        if (mediaImage != null) {
                                            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                                            scanner.process(image)
                                                .addOnSuccessListener { barcodes ->
                                                    if (barcodes.isNotEmpty()) {
                                                        val barcode = barcodes.first()
                                                        val rawVal = barcode.rawValue ?: ""
                                                        val type = if (barcode.format == Barcode.FORMAT_QR_CODE) "QR" else "BARCODE"
                                                        val format = getFormatString(barcode.format)

                                                        val result = ToolsHelper.validateQrStructure(rawVal)
                                                        val scan = ScanHistory(type = type, content = rawVal, format = format, category = result.category)

                                                        // Throttle or handle scan
                                                        if (isContinuous) {
                                                            if (batchList.none { it.content == rawVal }) {
                                                                batchList.add(0, scan)
                                                                onResultScanned(rawVal, type, format)
                                                            }
                                                        } else {
                                                            activeDetailResult = scan
                                                            onResultScanned(rawVal, type, format)
                                                        }
                                                    }
                                                }
                                                .addOnCompleteListener {
                                                    imageProxy.close()
                                                }
                                        } else {
                                            imageProxy.close()
                                        }
                                    }
                                }

                            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                            try {
                                cameraProvider.unbindAll()
                                val camera = cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    cameraSelector,
                                    preview,
                                    imageAnalyzer
                                )
                                cameraControl = camera.cameraControl
                                cameraInfo = camera.cameraInfo
                            } catch (exc: Exception) {
                                exc.printStackTrace()
                            }
                        }, ContextCompat.getMainExecutor(ctx))

                        previewView
                    },
                    modifier = Modifier.fillMaxSize()
                )

                // Laser Scanning Overlay Effect
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(260.dp)
                            .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(24.dp))
                    ) {
                        // Corner decorations
                        Spacer(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp)
                                .background(MaterialTheme.colorScheme.primary)
                                .align(Alignment.Center)
                        )
                    }
                }
            } else {
                // No Permission Placeholder
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Camera,
                        contentDescription = null,
                        tint = Color.LightGray,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Camera Permission Required",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "We need camera hardware rights to process and decode bar codes locally in real-time.",
                        color = Color.Gray,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                        Text("Grant Permission")
                    }
                }
            }

            // Scanner controls tray at the bottom
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(Color(0xE6000000))
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Flash toggle
                    IconButton(
                        onClick = {
                            flashEnabled = !flashEnabled
                            cameraControl?.enableTorch(flashEnabled)
                        },
                        modifier = Modifier
                            .background(if (flashEnabled) MaterialTheme.colorScheme.primary else Color.DarkGray, CircleShape)
                            .size(50.dp)
                    ) {
                        Icon(
                            imageVector = if (flashEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff,
                            contentDescription = "Flashlight",
                            tint = Color.White
                        )
                    }

                    // Zoom selector
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.DarkGray)
                            .padding(horizontal = 8.dp)
                    ) {
                        IconButton(onClick = {
                            zoomRatio = (zoomRatio - 0.5f).coerceAtLeast(1f)
                            cameraControl?.setZoomRatio(zoomRatio)
                        }) {
                            Icon(imageVector = Icons.Default.Remove, contentDescription = "Zoom out", tint = Color.White)
                        }
                        Text(
                            text = "${zoomRatio}x",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        IconButton(onClick = {
                            zoomRatio = (zoomRatio + 0.5f).coerceAtMost(5f)
                            cameraControl?.setZoomRatio(zoomRatio)
                        }) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = "Zoom in", tint = Color.White)
                        }
                    }

                    // Continuous / Batch listing drawer activator
                    if (isContinuous) {
                        IconButton(
                            onClick = { showBatchDialog = true },
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.secondary, CircleShape)
                                .size(50.dp)
                        ) {
                            BadgedBox(badge = { Badge { Text(batchList.size.toString()) } }) {
                                Icon(
                                    imageVector = Icons.Outlined.List,
                                    contentDescription = "Batch List",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (isContinuous) "Continuous Scan Mode Active. Tap the list icon to view outputs."
                           else "Align code within bounds. Scan starts automatically.",
                    color = Color.Gray,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // SIMULATOR MANUAL INPUT SHEET
        if (showFallbackSheet) {
            AlertDialog(
                onDismissRequest = { showFallbackSheet = false },
                title = { Text("Virtual Device Scanner Input") },
                text = {
                    Column {
                        Text("Paste or write code content manually to fully test scanning reactions, database logs, and categories on this emulator without physically pointing a camera.", fontSize = 13.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = fallbackInput,
                            onValueChange = { fallbackInput = it },
                            label = { Text("Code Data Content") },
                            placeholder = { Text("e.g. https://google.com or WIFI:S:MyNet;P:Pass;;") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (fallbackInput.isNotBlank()) {
                                showFallbackSheet = false
                                val result = ToolsHelper.validateQrStructure(fallbackInput)
                                val type = if (scannerType == "qr") "QR" else "BARCODE"
                                val format = if (scannerType == "qr") "QR_CODE" else "CODE_128"
                                val scan = ScanHistory(type = type, content = fallbackInput, format = format, category = result.category)
                                
                                if (isContinuous) {
                                    batchList.add(0, scan)
                                } else {
                                    activeDetailResult = scan
                                }
                                onResultScanned(fallbackInput, type, format)
                                fallbackInput = ""
                            }
                        }
                    ) {
                        Text("Simulate Scan Decode")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showFallbackSheet = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        // BATCH SCANS DIALOG list drawer
        if (showBatchDialog) {
            AlertDialog(
                onDismissRequest = { showBatchDialog = false },
                title = { Text("Batch Scan Session (${batchList.size} items)") },
                text = {
                    Box(modifier = Modifier.heightIn(max = 400.dp)) {
                        if (batchList.isEmpty()) {
                            Text("No scans processed during this session yet.", color = Color.Gray)
                        } else {
                            LazyColumn {
                                items(batchList) { scan ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(scan.content, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                                                Text("Format: ${scan.format} • Category: ${scan.category}", fontSize = 11.sp, color = Color.Gray)
                                            }
                                            IconButton(onClick = { batchList.remove(scan) }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = { showBatchDialog = false }) {
                        Text("Done")
                    }
                }
            )
        }

        // SINGLE ACTIVE SCAN DETAILS SHEET
        activeDetailResult?.let { scan ->
            ScanResultDetailsDialog(
                scan = scan,
                onDismiss = { activeDetailResult = null },
                onShare = { shareText(context, scan.content) },
                onCopy = {
                    copyToClipboard(context, scan.content)
                    ScaffoldMessenger.showToast(context, "Copied content to clipboard!")
                },
                onAction = { handleScanAction(context, scan) }
            )
        }
    }
}

@Composable
fun ScanResultDetailsDialog(
    scan: ScanHistory,
    onDismiss: () -> Unit,
    onShare: () -> Unit,
    onCopy: () -> Unit,
    onAction: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = getCategoryIcon(scan.category),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(text = "Scan Parsed: ${scan.category}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        },
        text = {
            Column {
                Text(
                    text = "Raw Content Decoded:",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = scan.content,
                        modifier = Modifier.padding(14.dp),
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text("Format Spec: ${scan.format}", fontSize = 12.sp, color = Color.Gray)
            }
        },
        confirmButton = {
            Button(onClick = {
                onAction()
                onDismiss()
            }) {
                Text(getActionLabel(scan.category))
            }
        },
        dismissButton = {
            Row {
                IconButton(onClick = onCopy) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy")
                }
                IconButton(onClick = onShare) {
                    Icon(Icons.Default.Share, contentDescription = "Share")
                }
                TextButton(onClick = onDismiss) {
                    Text("Close")
                }
            }
        }
    )
}

fun getFormatString(mlKitFormat: Int): String {
    return when (mlKitFormat) {
        Barcode.FORMAT_QR_CODE -> "QR_CODE"
        Barcode.FORMAT_EAN_8 -> "EAN_8"
        Barcode.FORMAT_EAN_13 -> "EAN_13"
        Barcode.FORMAT_UPC_A -> "UPC_A"
        Barcode.FORMAT_UPC_E -> "UPC_E"
        Barcode.FORMAT_CODE_39 -> "CODE_39"
        Barcode.FORMAT_CODE_93 -> "CODE_93"
        Barcode.FORMAT_CODE_128 -> "CODE_128"
        Barcode.FORMAT_ITF -> "ITF"
        Barcode.FORMAT_CODABAR -> "CODABAR"
        Barcode.FORMAT_PDF417 -> "PDF_417"
        Barcode.FORMAT_AZTEC -> "AZTEC"
        Barcode.FORMAT_DATA_MATRIX -> "DATA_MATRIX"
        else -> "UNKNOWN"
    }
}

fun getCategoryIcon(category: String): ImageVector {
    return when (category.lowercase()) {
        "url" -> Icons.Outlined.Language
        "wifi" -> Icons.Outlined.Wifi
        "phone" -> Icons.Outlined.Call
        "sms" -> Icons.Outlined.Sms
        "email" -> Icons.Outlined.Mail
        "contact" -> Icons.Outlined.ContactPhone
        "location" -> Icons.Outlined.LocationOn
        else -> Icons.Outlined.Notes
    }
}

fun getActionLabel(category: String): String {
    return when (category.lowercase()) {
        "url" -> "Open URL Link"
        "wifi" -> "Connect Wi-Fi"
        "phone" -> "Call Number"
        "sms" -> "Send SMS"
        "email" -> "Send Email"
        "contact" -> "Add to Contacts"
        "location" -> "View on Map"
        else -> "Done"
    }
}

fun handleScanAction(context: Context, scan: ScanHistory) {
    val trimmed = scan.content.trim()
    try {
        when (scan.category.lowercase()) {
            "url" -> {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(trimmed))
                context.startActivity(intent)
            }
            "phone" -> {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse(if (trimmed.startsWith("tel:", ignoreCase = true)) trimmed else "tel:$trimmed"))
                context.startActivity(intent)
            }
            "sms" -> {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(if (trimmed.startsWith("sms:", ignoreCase = true)) trimmed else "sms:$trimmed"))
                context.startActivity(intent)
            }
            "email" -> {
                val intent = Intent(Intent.ACTION_SENDTO, Uri.parse(if (trimmed.startsWith("mailto:", ignoreCase = true)) trimmed else "mailto:$trimmed"))
                context.startActivity(intent)
            }
            "location" -> {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(if (trimmed.startsWith("geo:", ignoreCase = true)) trimmed else "geo:0,0?q=$trimmed"))
                context.startActivity(intent)
            }
            "wifi" -> {
                ScaffoldMessenger.showToast(context, "Locally triggering automated Wi-Fi configuration!")
            }
            "contact" -> {
                ScaffoldMessenger.showToast(context, "Opening Contact Card wizard!")
            }
            else -> {
                copyToClipboard(context, scan.content)
                ScaffoldMessenger.showToast(context, "Content copied to clipboard!")
            }
        }
    } catch (e: Exception) {
        ScaffoldMessenger.showToast(context, "No corresponding app found to open this scheme.")
    }
}

fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("Scanned QR Code Result", text)
    clipboard.setPrimaryClip(clip)
}

fun shareText(context: Context, text: String) {
    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, text)
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, "Share Result Via")
    context.startActivity(shareIntent)
}

object ScaffoldMessenger {
    fun showToast(context: Context, message: String) {
        android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_SHORT).show()
    }
}
