package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ScanHistory
import com.example.utils.ToolsHelper
import com.example.utils.UrlSafetyResult

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolsScreen(
    historyList: List<ScanHistory>,
    onDeleteScanById: (Int) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var activeTool by remember { mutableStateOf("Main") } // "Main", "Validator", "UrlSafety", "Duplicate", "BatchGen", "Analytics"

    // Back handler for sub-tools
    val handleBack: () -> Unit = {
        if (activeTool == "Main") onBack() else activeTool = "Main"
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(if (activeTool == "Main") "Tools & Security Audit" else activeTool, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = handleBack) {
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
                .padding(horizontal = 16.dp)
        ) {
            when (activeTool) {
                "Main" -> {
                    MainToolsDashboard(onSelectTool = { activeTool = it })
                }
                "Validator" -> {
                    ValidatorTool()
                }
                "UrlSafety" -> {
                    UrlSafetyTool()
                }
                "Duplicate" -> {
                    DuplicateFinderTool(historyList = historyList, onDeleteDup = onDeleteScanById)
                }
                "BatchGen" -> {
                    BatchGeneratorTool()
                }
                "Analytics" -> {
                    AnalyticsTool(historyList = historyList)
                }
            }
        }
    }
}

@Composable
fun MainToolsDashboard(onSelectTool: (String) -> Unit) {
    val tools = remember {
        listOf(
            ToolItem("Validator", "Barcode Checksum & QR Schema", "Validate EAN/UPC digits & parse Wi-Fi/vCards schema strings.", Icons.Outlined.CheckCircle, "Validator"),
            ToolItem("UrlSafety", "URL Safety Sandbox", "Audit suspicious web links, check for unencrypted http & phishing risk metrics.", Icons.Outlined.Security, "UrlSafety"),
            ToolItem("Duplicate", "Database Duplicate Cleaner", "Scan scan history logs, find redundant contents, & clean up database storage.", Icons.Outlined.ContentCopy, "Duplicate"),
            ToolItem("BatchGen", "Batch QR Code Generator", "Input multiple lines of text to bulk compile multiple codes rapidly.", Icons.Outlined.DynamicFeed, "BatchGen"),
            ToolItem("Analytics", "Scan Analytics & Statistics", "Visualize category distribution of scanned codes via graphical indicators.", Icons.Outlined.QueryStats, "Analytics")
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        tools.forEach { item ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onSelectTool(item.actionKey) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(10.dp)
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                        Text(item.subtitle, fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(top = 2.dp))
                    }
                    Icon(Icons.Default.ChevronRight, null, tint = Color.Gray)
                }
            }
        }
    }
}

@Composable
fun ValidatorTool() {
    var rawInput by remember { mutableStateOf("") }
    var selectedFormat by remember { mutableStateOf("EAN_13") }
    var validationLog by remember { mutableStateOf("") }
    var isPassed by remember { mutableStateOf<Boolean?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Barcode Checksum Audit", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text("Verify if retail numbers (EAN-13, EAN-8, UPC-A) contain valid math check digits.", fontSize = 12.sp, color = Color.Gray)

        OutlinedTextField(
            value = rawInput,
            onValueChange = { rawInput = it },
            label = { Text("Enter Numeric Code digits") },
            placeholder = { Text("e.g. 4006381333931") },
            modifier = Modifier.fillMaxWidth()
        )

        // Select Format Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("EAN_13", "EAN_8", "UPC_A").forEach { fmt ->
                ElevatedFilterChip(
                    selected = selectedFormat == fmt,
                    onClick = { selectedFormat = fmt },
                    label = { Text(fmt) }
                )
            }
        }

        Button(
            onClick = {
                val ok = ToolsHelper.validateBarcodeChecksum(rawInput, selectedFormat)
                isPassed = ok
                validationLog = if (ok) {
                    "VALID: Checksum digit math matched with $selectedFormat standard guidelines. The barcode has perfect integrity!"
                } else {
                    "FAILED: Mathematical check digit mismatch! Verify that you entered all digits correctly."
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Verify Checksum Digit")
        }

        isPassed?.let { pass ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (pass) Color(0xFFD4EDDA) else Color(0xFFF8D7DA)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (pass) Icons.Default.CheckCircle else Icons.Default.Error,
                        contentDescription = null,
                        tint = if (pass) Color(0xFF155724) else Color(0xFF721C24)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = validationLog,
                        color = if (pass) Color(0xFF155724) else Color(0xFF721C24),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun UrlSafetyTool() {
    var urlInput by remember { mutableStateOf("") }
    var auditResult by remember { mutableStateOf<UrlSafetyResult?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("URL Sandboxed Safety Checker", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text("Enter a suspicious link decoded from scanned codes to analyze spoofing and unencrypted threats.", fontSize = 12.sp, color = Color.Gray)

        OutlinedTextField(
            value = urlInput,
            onValueChange = { urlInput = it },
            label = { Text("Web link URL") },
            placeholder = { Text("e.g. http://secure-login-phish.net") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                auditResult = ToolsHelper.checkUrlSafety(urlInput)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Audit Link Safety")
        }

        auditResult?.let { res ->
            val color = when (res.status) {
                "SAFE" -> Color(0xFF155724)
                "SUSPICIOUS" -> Color(0xFF856404)
                else -> Color(0xFF721C24)
            }
            val containerColor = when (res.status) {
                "SAFE" -> Color(0xFFD4EDDA)
                "SUSPICIOUS" -> Color(0xFFFFF3CD)
                else -> Color(0xFFF8D7DA)
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = containerColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = when (res.status) {
                                "SAFE" -> Icons.Default.VerifiedUser
                                "SUSPICIOUS" -> Icons.Default.Warning
                                else -> Icons.Default.GppBad
                            },
                            contentDescription = null,
                            tint = color
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Threat Level: ${res.status} (Safety Score: ${res.score}/100)",
                            color = color,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    LinearProgressIndicator(
                        progress = res.score / 100f,
                        color = color,
                        trackColor = color.copy(alpha = 0.2f),
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                    )

                    Text(
                        text = res.description,
                        color = color,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun DuplicateFinderTool(
    historyList: List<ScanHistory>,
    onDeleteDup: (Int) -> Unit
) {
    val context = LocalContext.current
    val duplicates = remember(historyList) {
        ToolsHelper.findDuplicates(historyList)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text("Duplicate Scan Logs Cleaner", fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(vertical = 8.dp))
        Text("Clean duplicates in scan databases to improve retrieval speed and optimize size.", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 12.dp))

        if (duplicates.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Outlined.AddTask, null, modifier = Modifier.size(54.dp), tint = Color.LightGray)
                Spacer(modifier = Modifier.height(10.dp))
                Text("Clean Database: No duplicates found!", fontWeight = FontWeight.SemiBold, color = Color.Gray)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(duplicates) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CopyAll, null, tint = Color.Gray)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.content, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, fontWeight = FontWeight.Bold)
                                Text("Format: ${item.format} • Duplicate of previous log", fontSize = 11.sp, color = Color.Gray)
                            }
                            IconButton(onClick = { onDeleteDup(item.id) }) {
                                Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BatchGeneratorTool() {
    var rawLines by remember { mutableStateOf("") }
    var batchCodes by remember { mutableStateOf<List<String>>(emptyList()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Bulk Batch Code Compiler", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text("Enter multiple values, text or URL links (one per line) to rapidly batch generate raw lists.", fontSize = 12.sp, color = Color.Gray)

        OutlinedTextField(
            value = rawLines,
            onValueChange = { rawLines = it },
            label = { Text("Values separated by Newline") },
            placeholder = { Text("Line 1\nLine 2\nLine 3") },
            modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
            minLines = 4
        )

        Button(
            onClick = {
                batchCodes = rawLines.split("\n").filter { it.isNotBlank() }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Bolt, null, modifier = Modifier.padding(end = 4.dp))
            Text("Compile Batch (${rawLines.split("\n").filter { it.isNotBlank() }.size} items)")
        }

        if (batchCodes.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Compiled Results List:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    batchCodes.forEachIndexed { idx, code ->
                        Text("${idx + 1}. $code", fontSize = 12.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                    }
                }
            }
        }
    }
}

@Composable
fun AnalyticsTool(historyList: List<ScanHistory>) {
    val analytics = remember(historyList) {
        ToolsHelper.computeAnalytics(historyList)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Scan Statistics & Metrics", fontWeight = FontWeight.Bold, fontSize = 16.sp)

        if (historyList.isEmpty()) {
            Text("Empty log database. Scanned codes to generate metrics.", color = Color.Gray, fontSize = 13.sp)
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Overall Volume Breakdown", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Database Records", fontSize = 13.sp)
                        Text(analytics.totalScans.toString(), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("QR Codes Scanned", fontSize = 13.sp)
                        Text("${analytics.qrCount} (${(analytics.qrCount * 100 / analytics.totalScans)}%)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Retail Barcodes", fontSize = 13.sp)
                        Text("${analytics.barcodeCount} (${(analytics.barcodeCount * 100 / analytics.totalScans)}%)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Decoded Category Distribution", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    analytics.categoryDistribution.forEach { (cat, count) ->
                        val percent = (count * 100 / analytics.totalScans)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(cat, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text("$count ($percent%)", fontSize = 12.sp)
                            }
                            LinearProgressIndicator(
                                progress = percent / 100f,
                                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

data class ToolItem(
    val title: String,
    val subtitle: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val actionKey: String
)
