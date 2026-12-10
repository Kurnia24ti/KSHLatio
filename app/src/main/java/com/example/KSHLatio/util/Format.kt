@file:Suppress("PackageName")

package com.example.KSHLatio.util

import java.text.NumberFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

/** Format angka & tanggal gaya Indonesia. */
object Format {
    val ID: Locale = Locale.forLanguageTag("id-ID")

    private val angka = NumberFormat.getNumberInstance(ID).apply { maximumFractionDigits = 1 }

    fun angka(v: Double): String = angka.format(v)
    fun kg(v: Double): String = "${angka.format(v)} Kg"
    fun ha(v: Double): String = "${angka.format(v)} Ha"

    fun todayIso(): String = LocalDate.now().toString()

    fun parse(iso: String): LocalDate? = runCatching { LocalDate.parse(iso.take(10)) }.getOrNull()

    /** "Kam, 10 Des 2026" */
    fun tanggalHeader(date: LocalDate = LocalDate.now()): String =
        date.format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", ID))

    /** "10 Des 2026" */
    fun tanggal(iso: String): String =
        parse(iso)?.format(DateTimeFormatter.ofPattern("dd MMM yyyy", ID)) ?: iso

    /** "Hari ini" / "Kemarin" / "3 hari lalu" / "10 Des 2026" */
    fun relatif(iso: String): String {
        val d = parse(iso) ?: return iso
        return when (val selisih = ChronoUnit.DAYS.between(d, LocalDate.now())) {
            0L -> "Hari ini"
            1L -> "Kemarin"
            in 2..6 -> "$selisih hari lalu"
            else -> tanggal(iso)
        }
    }

    fun bulanPendek(ym: YearMonth): String = ym.month.getDisplayName(TextStyle.SHORT, ID)
    fun bulanPanjang(ym: YearMonth): String = "${ym.month.getDisplayName(TextStyle.FULL, ID)} ${ym.year}"
}

fun String.toDisplayName(): String =
    substringBefore("@").ifBlank { "Pengguna" }.replaceFirstChar { it.uppercase() }

fun String.initials(): String =
    trim().split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.take(1) }
        .uppercase().ifBlank { "SM" }
