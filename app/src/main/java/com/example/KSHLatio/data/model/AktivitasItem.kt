@file:Suppress("PackageName")

package com.example.KSHLatio.data.model

import com.example.ksh_latio.R

/** Tiga jenis aktivitas perawatan kebun sesuai SKPL. */
enum class JenisAktivitas(val label: String, val iconRes: Int, val colorRes: Int, val softColorRes: Int) {
    PEMUPUKAN("Pemupukan", R.drawable.ic_eco, R.color.primary, R.color.mint),
    PENYIRAMAN("Penyiraman", R.drawable.ic_water_drop, R.color.blue, R.color.blue_soft),
    PANEN("Panen", R.drawable.ic_inventory, R.color.amber, R.color.amber_soft)
}

/** Satu baris riwayat perawatan (gabungan pemupukan, penyiraman, panen). */
data class AktivitasItem(
    val id: Long,
    val jenis: JenisAktivitas,
    val judul: String,
    val detail: String,
    /** yyyy-MM-dd */
    val tanggal: String,
    val blok: String,
    val petani: String,
    val userId: String,
    val createdAt: Long,
    /** kg pupuk / kg panen; 0 untuk penyiraman */
    val nilaiKg: Double
)

/** Kumpulan seluruh data kebun yang dipakai dashboard, grafik, dan riwayat. */
data class KebunData(
    val blok: List<com.example.KSHLatio.data.entity.BlokKebunEntity>,
    val pemupukan: List<com.example.KSHLatio.data.entity.PemupukanEntity>,
    val penyiraman: List<com.example.KSHLatio.data.entity.PenyiramanEntity>,
    val panen: List<com.example.KSHLatio.data.entity.PanenEntity>
)
