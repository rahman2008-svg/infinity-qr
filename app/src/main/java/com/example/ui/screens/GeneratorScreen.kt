package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.utils.BarcodeGenerator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeneratorScreen(
    mode: String, // "qr" or "barcode"
    onSaveCode: (String, String, String, String, String) -> Unit, // title, content, type, format, folder
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Subtype selections
    val qrSubtypes = remember {
        listOf("Website", "WiFi", "Contact", "Phone", "SMS", "Email", "WhatsApp", "Social Media", "Location", "PayPal / UPI", "Crypto Wallet")
    }
    val barcodeSubtypes = remember {
        listOf("EAN_13", "EAN_8", "CODE_128", "CODE_39", "UPC_A", "CODABAR", "ITF", "PDF_417", "DATA_MATRIX")
    }

    var selectedSubtype by remember { mutableStateOf(if (mode == "qr") "Website" else "CODE_128") }

    // Form states
    var textInput1 by remember { mutableStateOf("") }
    var textInput2 by remember { mutableStateOf("") }
    var textInput3 by remember { mutableStateOf("") }
    var securityType by remember { mutableStateOf("WPA") } // For WiFi

    // Rendered output states
    var generatedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var finalContentString by remember { mutableStateOf("") }
    var codeTitle by remember { mutableStateOf("") }
    var codeFolder by remember { mutableStateOf("General") }
    var showSaveDialog by remember { mutableStateOf(false) }

    // Reset fields on subtype switch
    LaunchedEffect(selectedSubtype) {
        textInput1 = ""
        textInput2 = ""
        textInput3 = ""
        generatedBitmap = null
        finalContentString = ""
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = if (mode == "qr") "Create QR Code" else "Create Barcode", fontWeight = FontWeight.Bold) },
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
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Horizontal Type Selector Scroll
            Text(
                text = "Select Data Template",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start).padding(bottom = 8.dp)
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                items(if (mode == "qr") qrSubtypes else barcodeSubtypes) { type ->
                    val isSelected = type == selectedSubtype
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedSubtype = type },
                        label = { Text(type) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }

            // Input Form Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "$selectedSubtype Details",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    // Render Fields dynamically based on templates
                    when (selectedSubtype) {
                        "Website" -> {
                            OutlinedTextField(
                                value = textInput1,
                                onValueChange = { textInput1 = it },
                                label = { Text("URL Link Website") },
                                placeholder = { Text("e.g. https://nexvora.com") },
                                leadingIcon = { Icon(Icons.Default.Language, null) },
                                modifier = Modifier.fillMaxWidth().testTag("url_input_field")
                            )
                        }
                        "WiFi" -> {
                            OutlinedTextField(
                                value = textInput1,
                                onValueChange = { textInput1 = it },
                                label = { Text("SSID / Wi-Fi Name") },
                                placeholder = { Text("Home Network Name") },
                                leadingIcon = { Icon(Icons.Default.Wifi, null) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = textInput2,
                                onValueChange = { textInput2 = it },
                                label = { Text("Security Password") },
                                placeholder = { Text("Secret WiFi Passphrase") },
                                leadingIcon = { Icon(Icons.Default.Lock, null) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            // Security Selectors
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("WPA", "WEP", "nopass").forEach { type ->
                                    ElevatedFilterChip(
                                        selected = securityType == type,
                                        onClick = { securityType = type },
                                        label = { Text(type) }
                                    )
                                }
                            }
                        }
                        "Contact" -> {
                            OutlinedTextField(
                                value = textInput1,
                                onValueChange = { textInput1 = it },
                                label = { Text("Full Name") },
                                leadingIcon = { Icon(Icons.Default.Person, null) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = textInput2,
                                onValueChange = { textInput2 = it },
                                label = { Text("Phone Number") },
                                leadingIcon = { Icon(Icons.Default.Phone, null) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = textInput3,
                                onValueChange = { textInput3 = it },
                                label = { Text("Email Address") },
                                leadingIcon = { Icon(Icons.Default.Email, null) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        "Phone" -> {
                            OutlinedTextField(
                                value = textInput1,
                                onValueChange = { textInput1 = it },
                                label = { Text("Phone Number") },
                                placeholder = { Text("e.g. 01707424006") },
                                leadingIcon = { Icon(Icons.Default.Phone, null) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        "SMS" -> {
                            OutlinedTextField(
                                value = textInput1,
                                onValueChange = { textInput1 = it },
                                label = { Text("Recipient Number") },
                                leadingIcon = { Icon(Icons.Default.Phone, null) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = textInput2,
                                onValueChange = { textInput2 = it },
                                label = { Text("Pre-filled Message text") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        "Email" -> {
                            OutlinedTextField(
                                value = textInput1,
                                onValueChange = { textInput1 = it },
                                label = { Text("Email To Address") },
                                leadingIcon = { Icon(Icons.Default.Email, null) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = textInput2,
                                onValueChange = { textInput2 = it },
                                label = { Text("Subject Heading") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = textInput3,
                                onValueChange = { textInput3 = it },
                                label = { Text("Message Body Text") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        "WhatsApp" -> {
                            OutlinedTextField(
                                value = textInput1,
                                onValueChange = { textInput1 = it },
                                label = { Text("WhatsApp Number (with country code)") },
                                placeholder = { Text("e.g. +8801707424006") },
                                leadingIcon = { Icon(Icons.Default.Phone, null) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = textInput2,
                                onValueChange = { textInput2 = it },
                                label = { Text("Message details") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        "Social Media" -> {
                            OutlinedTextField(
                                value = textInput1,
                                onValueChange = { textInput1 = it },
                                label = { Text("Social Username or Link") },
                                leadingIcon = { Icon(Icons.Default.Share, null) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        "Location" -> {
                            OutlinedTextField(
                                value = textInput1,
                                onValueChange = { textInput1 = it },
                                label = { Text("Latitude Coordinate") },
                                placeholder = { Text("e.g. 23.8103") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = textInput2,
                                onValueChange = { textInput2 = it },
                                label = { Text("Longitude Coordinate") },
                                placeholder = { Text("e.g. 90.4125") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        "PayPal / UPI" -> {
                            OutlinedTextField(
                                value = textInput1,
                                onValueChange = { textInput1 = it },
                                label = { Text("Merchant UPI ID / PayPal email") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = textInput2,
                                onValueChange = { textInput2 = it },
                                label = { Text("Amount (Optional)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        "Crypto Wallet" -> {
                            OutlinedTextField(
                                value = textInput1,
                                onValueChange = { textInput1 = it },
                                label = { Text("Wallet Public Address Key") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        else -> {
                            // Barcode format inputs
                            OutlinedTextField(
                                value = textInput1,
                                onValueChange = { textInput1 = it },
                                label = { Text("Barcode Number/Content Value") },
                                placeholder = { Text(if (selectedSubtype.startsWith("EAN")) "Numeric code" else "Alphanumeric string") },
                                leadingIcon = { Icon(Icons.Default.LinearScale, null) },
                                modifier = Modifier.fillMaxWidth().testTag("barcode_input_field")
                            )
                        }
                    }

                    // Generate trigger button
                    Button(
                        onClick = {
                            val computed = compileInputs(selectedSubtype, textInput1, textInput2, textInput3, securityType)
                            finalContentString = computed
                            if (computed.isNotBlank()) {
                                generatedBitmap = BarcodeGenerator.generate(
                                    content = computed,
                                    formatStr = if (mode == "qr") "QR_CODE" else selectedSubtype,
                                    width = if (mode == "qr") 512 else 512,
                                    height = if (mode == "qr") 512 else 220
                                )
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp).testTag("generate_button")
                    ) {
                        Icon(Icons.Outlined.BuildCircle, null, modifier = Modifier.padding(end = 8.dp))
                        Text("Render QR / Barcode Card")
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Output Rendering Preview Card
            AnimatedVisibility(
                visible = generatedBitmap != null,
                enter = fadeIn() + expandVertically()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Card(
                        modifier = Modifier
                            .width(if (mode == "qr") 280.dp else 320.dp)
                            .padding(8.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(24.dp)
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            generatedBitmap?.let { bitmap ->
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = "Rendered Preview",
                                    modifier = Modifier
                                        .size(if (mode == "qr") 200.dp else 140.dp)
                                        .padding(bottom = 12.dp)
                                )
                            }
                            Text(
                                text = "Preview Card",
                                fontWeight = FontWeight.Bold,
                                color = Color.Black,
                                fontSize = 14.sp
                            )
                            Text(
                                text = finalContentString,
                                color = Color.Gray,
                                fontSize = 11.sp,
                                maxLines = 1,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Card Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Button(
                            onClick = { showSaveDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            modifier = Modifier.testTag("save_my_qr_button")
                        ) {
                            Icon(Icons.Default.Save, null, modifier = Modifier.padding(end = 4.dp))
                            Text("Save to My QR")
                        }
                    }
                }
            }
        }

        // SAVE CODE POPUP DIALOG
        if (showSaveDialog) {
            AlertDialog(
                onDismissRequest = { showSaveDialog = false },
                title = { Text("Save Generated Card", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Add descriptive tags and folders to find this generated code easily in your workspace.", fontSize = 13.sp, color = Color.Gray)
                        OutlinedTextField(
                            value = codeTitle,
                            onValueChange = { codeTitle = it },
                            label = { Text("Label Title") },
                            placeholder = { Text("e.g. My Portfolio Website") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = codeFolder,
                            onValueChange = { codeFolder = it },
                            label = { Text("Folder Name") },
                            placeholder = { Text("e.g. Work, Personal, Social") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (codeTitle.isNotBlank()) {
                                showSaveDialog = false
                                onSaveCode(
                                    codeTitle.trim(),
                                    finalContentString,
                                    if (mode == "qr") "QR" else "BARCODE",
                                    if (mode == "qr") "QR_CODE" else selectedSubtype,
                                    codeFolder.trim()
                                )
                                codeTitle = ""
                                generatedBitmap = null
                                finalContentString = ""
                            }
                        }
                    ) {
                        Text("Confirm Save")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showSaveDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

private fun compileInputs(
    subtype: String,
    inp1: String,
    inp2: String,
    inp3: String,
    security: String
): String {
    if (inp1.isBlank()) return ""
    return when (subtype) {
        "Website" -> {
            val link = inp1.trim()
            if (link.startsWith("http://", true) || link.startsWith("https://", true)) link else "https://$link"
        }
        "WiFi" -> {
            "WIFI:S:${inp1.trim()};T:$security;P:${inp2.trim()};;"
        }
        "Contact" -> {
            "BEGIN:VCARD\nVERSION:3.0\nN:${inp1.trim()}\nTEL:${inp2.trim()}\nEMAIL:${inp3.trim()}\nEND:VCARD"
        }
        "Phone" -> {
            "tel:${inp1.trim()}"
        }
        "SMS" -> {
            "smsto:${inp1.trim()}:${inp2.trim()}"
        }
        "Email" -> {
            "mailto:${inp1.trim()}?subject=${UriEncode(inp2.trim())}&body=${UriEncode(inp3.trim())}"
        }
        "WhatsApp" -> {
            "https://wa.me/${inp1.trim().replace("+", "").replace(" ", "")}?text=${UriEncode(inp2.trim())}"
        }
        "Social Media" -> {
            inp1.trim()
        }
        "Location" -> {
            "geo:${inp1.trim()},${inp2.trim()}"
        }
        "PayPal / UPI" -> {
            if (inp2.isNotBlank()) "upi://pay?pa=${inp1.trim()}&am=${inp2.trim()}" else "upi://pay?pa=${inp1.trim()}"
        }
        "Crypto Wallet" -> {
            inp1.trim()
        }
        else -> {
            inp1.trim()
        }
    }
}

private fun UriEncode(value: String): String {
    return android.net.Uri.encode(value)
}
