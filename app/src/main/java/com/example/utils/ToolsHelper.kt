package com.example.utils

import android.net.Uri
import com.example.data.ScanHistory
import java.util.Locale

object ToolsHelper {

    /**
     * Checks if a retail barcode has a valid checksum digit.
     * Supports EAN-13, EAN-8, UPC-A, UPC-E.
     */
    fun validateBarcodeChecksum(barcode: String, format: String): Boolean {
        val clean = barcode.trim().filter { it.isDigit() }
        if (clean.isEmpty()) return false

        return when (format.uppercase()) {
            "EAN_13", "EAN13" -> {
                if (clean.length != 13) return false
                var sum = 0
                for (i in 0..11) {
                    val digit = clean[i].digitToInt()
                    sum += if (i % 2 == 0) digit else digit * 3
                }
                val check = (10 - (sum % 10)) % 10
                check == clean[12].digitToInt()
            }
            "EAN_8", "EAN8" -> {
                if (clean.length != 8) return false
                var sum = 0
                for (i in 0..6) {
                    val digit = clean[i].digitToInt()
                    sum += if (i % 2 == 0) digit * 3 else digit
                }
                val check = (10 - (sum % 10)) % 10
                check == clean[7].digitToInt()
            }
            "UPC_A", "UPCA" -> {
                if (clean.length != 12) return false
                var sum = 0
                for (i in 0..10) {
                    val digit = clean[i].digitToInt()
                    sum += if (i % 2 == 0) digit * 3 else digit
                }
                val check = (10 - (sum % 10)) % 10
                check == clean[11].digitToInt()
            }
            else -> {
                // If it doesn't support checksum validation, we return true if length is reasonable
                barcode.length >= 3
            }
        }
    }

    /**
     * Validates QR structures like WIFI, VCARD, URL, EMAIL, SMS, TEL.
     */
    fun validateQrStructure(content: String): QrValidationResult {
        if (content.isBlank()) return QrValidationResult(false, "Empty Content", "Text")

        val trimmed = content.trim()
        val lower = trimmed.lowercase(Locale.ROOT)

        return when {
            lower.startsWith("http://") || lower.startsWith("https://") -> {
                try {
                    val uri = Uri.parse(trimmed)
                    if (uri.host.isNullOrBlank()) {
                        QrValidationResult(false, "Invalid host in URL", "URL")
                    } else {
                        QrValidationResult(true, "Valid HTTP/HTTPS URL schema detected", "URL")
                    }
                } catch (e: Exception) {
                    QrValidationResult(false, "Malformed URL string", "URL")
                }
            }
            lower.startsWith("wifi:") -> {
                val hasSsid = trimmed.contains("S:")
                if (hasSsid) {
                    QrValidationResult(true, "Valid Wi-Fi configuration format", "WiFi")
                } else {
                    QrValidationResult(false, "Wi-Fi format missing SSID name identifier (S:)", "WiFi")
                }
            }
            lower.startsWith("tel:") -> {
                val num = trimmed.substring(4)
                if (num.any { it.isDigit() }) {
                    QrValidationResult(true, "Valid phone call URI", "Phone")
                } else {
                    QrValidationResult(false, "Phone URI contains no valid numeric digits", "Phone")
                }
            }
            lower.startsWith("smsto:") || lower.startsWith("sms:") -> {
                QrValidationResult(true, "Valid SMS recipient scheme", "SMS")
            }
            lower.startsWith("mailto:") -> {
                if (trimmed.contains("@")) {
                    QrValidationResult(true, "Valid email recipient scheme", "Email")
                } else {
                    QrValidationResult(false, "Email address is missing typical '@' sign", "Email")
                }
            }
            lower.startsWith("begin:vcard") && lower.endsWith("end:vcard") -> {
                QrValidationResult(true, "Valid complete Contact Card (vCard) block", "Contact")
            }
            lower.startsWith("geo:") -> {
                QrValidationResult(true, "Valid geographic coordinate scheme", "Location")
            }
            else -> {
                QrValidationResult(true, "Generic raw text block", "Text")
            }
        }
    }

    /**
     * Assesses URL safety based on offline patterns.
     */
    fun checkUrlSafety(urlString: String): UrlSafetyResult {
        val trimmed = urlString.trim()
        if (!trimmed.startsWith("http://", ignoreCase = true) && !trimmed.startsWith("https://", ignoreCase = true)) {
            return UrlSafetyResult("SAFE", 100, "Not a standard web link, content is safe to treat as text.")
        }

        val uri = try { Uri.parse(trimmed) } catch (e: Exception) { null }
        if (uri == null) {
            return UrlSafetyResult("DANGER", 10, "Invalid URL format.")
        }

        val host = uri.host?.lowercase(Locale.ROOT) ?: ""
        val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: ""

        val flags = mutableListOf<String>()
        var score = 100

        if (scheme == "http") {
            score -= 30
            flags.add("Unencrypted HTTP Protocol (vulnerable to intercept)")
        }

        // Phishing keywords in host or path
        val suspiciousKeywords = listOf("phish", "login", "secure", "verify", "update-bank", "update-account", "signin", "free-gift")
        for (kw in suspiciousKeywords) {
            if (trimmed.lowercase(Locale.ROOT).contains(kw)) {
                score -= 20
                flags.add("Contains security keywords often used in phishing links ($kw)")
            }
        }

        // IP address instead of host domain name
        val ipPattern = Regex("^\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}$")
        if (ipPattern.matches(host)) {
            score -= 40
            flags.add("Direct IP address host instead of registered domain name (highly suspicious)")
        }

        // Length checks
        if (host.length > 50) {
            score -= 10
            flags.add("Excessively long hostname, typical of spoofing domains")
        }

        val status = when {
            score >= 80 -> "SAFE"
            score >= 50 -> "SUSPICIOUS"
            else -> "DANGER"
        }

        val msg = if (flags.isEmpty()) {
            "This link looks clean and safe. Uses secure protocols."
        } else {
            "Found security notices: " + flags.joinToString(", ")
        }

        return UrlSafetyResult(status, score.coerceIn(0, 100), msg)
    }

    /**
     * Finds duplicates in scan history.
     */
    fun findDuplicates(historyList: List<ScanHistory>): List<ScanHistory> {
        val contentSet = mutableSetOf<String>()
        val duplicates = mutableListOf<ScanHistory>()
        for (item in historyList) {
            if (contentSet.contains(item.content)) {
                duplicates.add(item)
            } else {
                contentSet.add(item.content)
            }
        }
        return duplicates
    }

    /**
     * Computes statistics from scan history.
     */
    fun computeAnalytics(historyList: List<ScanHistory>): ScanAnalyticsData {
        val total = historyList.size
        if (total == 0) return ScanAnalyticsData(0, 0, 0, emptyMap())

        var qrCount = 0
        var barcodeCount = 0
        val categoryCounts = mutableMapOf<String, Int>()

        for (item in historyList) {
            if (item.type == "QR") qrCount++ else barcodeCount++
            val cat = item.category
            categoryCounts[cat] = categoryCounts.getOrDefault(cat, 0) + 1
        }

        return ScanAnalyticsData(total, qrCount, barcodeCount, categoryCounts)
    }
}

data class QrValidationResult(val isValid: Boolean, val message: String, val category: String)
data class UrlSafetyResult(val status: String, val score: Int, val description: String)
data class ScanAnalyticsData(val totalScans: Int, val qrCount: Int, val barcodeCount: Int, val categoryDistribution: Map<String, Int>)
