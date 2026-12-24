@file:Suppress("PackageName")

package com.example.KSHLatio.galeri

import android.content.Context
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import java.io.File
import java.time.Instant
import java.time.ZoneId

/** Satu foto perawatan; nama blok dan waktu disimpan di nama file. */
data class FotoKebun(val file: File, val blok: String, val waktu: Long) {
    val tanggalIso: String
        get() = Instant.ofEpochMilli(waktu).atZone(ZoneId.systemDefault()).toLocalDate().toString()
}

/** Penyimpanan foto kebun di folder khusus aplikasi (tidak perlu izin storage). */
object FotoStorage {

    private fun folder(context: Context): File =
        File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "foto_kebun").apply { mkdirs() }

    fun fileBaru(context: Context, blok: String): File =
        File(folder(context), "${System.currentTimeMillis()}_${Uri.encode(blok)}.jpg")

    fun uri(context: Context, file: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

    fun baca(file: File): FotoKebun? {
        val nama = file.nameWithoutExtension
        val waktu = nama.substringBefore("_").toLongOrNull() ?: return null
        return FotoKebun(file, Uri.decode(nama.substringAfter("_", "")), waktu)
    }

    /** Foto terbaru lebih dulu; [blok] null berarti semua blok. */
    fun daftar(context: Context, blok: String?): List<FotoKebun> =
        folder(context).listFiles().orEmpty()
            .filter { it.length() > 0 }
            .mapNotNull { baca(it) }
            .filter { blok == null || it.blok == blok }
            .sortedByDescending { it.waktu }
}
