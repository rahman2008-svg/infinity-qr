package com.example.utils

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix
import java.util.EnumMap

object BarcodeGenerator {

    fun mapStringToFormat(formatStr: String): BarcodeFormat {
        return when (formatStr.uppercase()) {
            "QR_CODE", "QR" -> BarcodeFormat.QR_CODE
            "EAN_8", "EAN8" -> BarcodeFormat.EAN_8
            "EAN_13", "EAN13" -> BarcodeFormat.EAN_13
            "UPC_A", "UPCA" -> BarcodeFormat.UPC_A
            "UPC_E", "UPCE" -> BarcodeFormat.UPC_E
            "CODE_39", "CODE39" -> BarcodeFormat.CODE_39
            "CODE_93", "CODE93" -> BarcodeFormat.CODE_93
            "CODE_128", "CODE128" -> BarcodeFormat.CODE_128
            "ITF" -> BarcodeFormat.ITF
            "CODABAR" -> BarcodeFormat.CODABAR
            "PDF_417", "PDF417" -> BarcodeFormat.PDF_417
            "AZTEC" -> BarcodeFormat.AZTEC
            "DATA_MATRIX", "DATAMATRIX" -> BarcodeFormat.DATA_MATRIX
            else -> BarcodeFormat.QR_CODE
        }
    }

    fun generate(content: String, formatStr: String, width: Int, height: Int): Bitmap? {
        return try {
            val format = mapStringToFormat(formatStr)
            val hints: MutableMap<EncodeHintType, Any> = EnumMap(EncodeHintType::class.java)
            hints[EncodeHintType.CHARACTER_SET] = "UTF-8"
            hints[EncodeHintType.MARGIN] = 1 // Small margin to maximize code area

            val bitMatrix: BitMatrix = MultiFormatWriter().encode(content, format, width, height, hints)
            val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            for (x in 0 until width) {
                for (y in 0 until height) {
                    bmp.setPixel(x, y, if (bitMatrix.get(x, y)) Color.BLACK else Color.WHITE)
                }
            }
            bmp
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
