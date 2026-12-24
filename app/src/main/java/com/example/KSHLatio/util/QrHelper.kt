@file:Suppress("PackageName")

package com.example.KSHLatio.util

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter

/** [P14] Membuat dan membaca isi QR Code blok kebun. */
object QrHelper {

    private const val PREFIX = "SAWITMON-BLOK:"

    fun isiQrBlok(namaBlok: String): String = PREFIX + namaBlok

    /** Nama blok dari hasil scan, atau null jika QR bukan milik SawitMON. */
    fun namaBlok(isi: String): String? =
        if (isi.startsWith(PREFIX)) isi.removePrefix(PREFIX).trim().ifBlank { null } else null

    fun buatQr(teks: String, ukuran: Int = 600): Bitmap {
        val matrix = QRCodeWriter().encode(
            teks, BarcodeFormat.QR_CODE, ukuran, ukuran, mapOf(EncodeHintType.CHARACTER_SET to "UTF-8")
        )
        val pixels = IntArray(ukuran * ukuran) { i ->
            if (matrix.get(i % ukuran, i / ukuran)) Color.BLACK else Color.WHITE
        }
        return Bitmap.createBitmap(pixels, ukuran, ukuran, Bitmap.Config.ARGB_8888)
    }
}
