package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "scan_history")
data class ScanHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "QR" or "BARCODE"
    val content: String,
    val format: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false,
    val note: String = "",
    val category: String = "Text" // e.g. "WiFi", "URL", "Text", "Product", "Contact", "Geo", "Email", "SMS", "Phone"
) : Serializable

@Entity(tableName = "my_qr")
data class MyQr(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val type: String, // "QR" or "BARCODE"
    val content: String,
    val format: String,
    val timestamp: Long = System.currentTimeMillis(),
    val folder: String = "General"
) : Serializable
