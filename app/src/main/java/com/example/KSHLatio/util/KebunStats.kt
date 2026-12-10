@file:Suppress("PackageName")

package com.example.KSHLatio.util

import com.example.KSHLatio.data.model.AktivitasItem
import com.example.KSHLatio.data.model.JenisAktivitas
import com.example.KSHLatio.data.model.KebunData
import java.time.LocalDate
import java.time.YearMonth

/** Perhitungan ringkasan dashboard & data grafik (KF107 - KF109). */
class KebunStats(val data: KebunData, val aktivitas: List<AktivitasItem>) {

    private val today = LocalDate.now()
    private val bulanIni = YearMonth.from(today)

    private fun ym(iso: String): YearMonth? = Format.parse(iso)?.let { YearMonth.from(it) }

    val isEmpty: Boolean get() = aktivitas.isEmpty()

    fun panenBulan(month: YearMonth): Double =
        data.panen.filter { ym(it.tanggal) == month }.sumOf { it.jumlahKg }

    val totalPanenBulanIni: Double get() = panenBulan(bulanIni)

    /** Persentase perubahan panen bulan ini dibanding bulan lalu; null jika bulan lalu 0. */
    val trenPanenPersen: Double?
        get() {
            val lalu = panenBulan(bulanIni.minusMonths(1))
            return if (lalu <= 0.0) null else (totalPanenBulanIni - lalu) / lalu * 100.0
        }

    val totalLuasHa: Double get() = data.blok.sumOf { it.luasHa }
    val totalPohon: Int get() = data.blok.sumOf { it.jumlahPohon }

    /** Ton per hektar selama 12 bulan terakhir. */
    val produktivitasTonHa: Double
        get() {
            val batas = bulanIni.minusMonths(11)
            val kg = data.panen.filter { ym(it.tanggal)?.let { m -> !m.isBefore(batas) } == true }.sumOf { it.jumlahKg }
            return if (totalLuasHa <= 0) 0.0 else kg / 1000.0 / totalLuasHa
        }

    val aktivitasHariIni: Int get() = aktivitas.count { Format.parse(it.tanggal) == today }

    fun jumlahBulanIni(jenis: JenisAktivitas): Int =
        aktivitas.count { it.jenis == jenis && ym(it.tanggal) == bulanIni }

    /** Blok yang mendapat aktivitas dalam 30 hari terakhir. */
    val blokAktif: Int
        get() {
            val batas = today.minusDays(30)
            return aktivitas.filter { Format.parse(it.tanggal)?.isAfter(batas) == true }
                .map { it.blok }.distinct().size
        }

    val terakhir: AktivitasItem? get() = aktivitas.maxByOrNull { it.createdAt }

    /** KF108: total panen per bulan untuk [n] bulan terakhir. */
    fun panenPerBulan(n: Int): List<Pair<String, Float>> =
        (n - 1 downTo 0).map { i ->
            val m = bulanIni.minusMonths(i.toLong())
            Format.bulanPendek(m) to panenBulan(m).toFloat()
        }

    /** Persentase perubahan panen pada periode grafik (bulan terakhir vs bulan pertama). */
    fun trenPeriode(n: Int): Double? {
        val seri = panenPerBulan(n).map { it.second }
        val awal = seri.firstOrNull { it > 0f } ?: return null
        return (seri.last() - awal) / awal * 100.0
    }

    /** KF109: frekuensi tiap jenis aktivitas per bulan, [n] bulan terakhir. */
    fun frekuensiPerBulan(n: Int): List<Pair<String, Map<JenisAktivitas, Int>>> =
        (n - 1 downTo 0).map { i ->
            val m = bulanIni.minusMonths(i.toLong())
            Format.bulanPendek(m) to JenisAktivitas.entries.associateWith { j ->
                aktivitas.count { it.jenis == j && ym(it.tanggal) == m }
            }
        }
}
