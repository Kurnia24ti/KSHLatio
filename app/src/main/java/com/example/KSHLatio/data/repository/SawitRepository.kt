@file:Suppress("PackageName")

package com.example.KSHLatio.data.repository

import com.example.KSHLatio.data.AppDatabase
import com.example.KSHLatio.data.SessionManager
import com.example.KSHLatio.data.api.SupabaseApiClient
import com.example.KSHLatio.data.entity.BlokKebunEntity
import com.example.KSHLatio.data.entity.PanenEntity
import com.example.KSHLatio.data.entity.PemupukanEntity
import com.example.KSHLatio.data.entity.PenyiramanEntity
import com.example.KSHLatio.data.model.AktivitasItem
import com.example.KSHLatio.data.model.BlokKebunDto
import com.example.KSHLatio.data.model.JenisAktivitas
import com.example.KSHLatio.data.model.KebunData
import com.example.KSHLatio.data.model.PanenDto
import com.example.KSHLatio.data.model.PemupukanDto
import com.example.KSHLatio.data.model.PenyiramanDto
import com.example.KSHLatio.util.Format
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import retrofit2.HttpException
import java.time.OffsetDateTime

/**
 * Sumber data kebun SawitMON (KF103 - KF110).
 * - Mode Supabase: tulis ke server lewat Retrofit, lalu simpan juga ke Room (cache offline).
 * - Mode lokal   : Room adalah sumber data utama.
 */
class SawitRepository(
    private val db: AppDatabase,
    private val session: SessionManager
) {
    private val api get() = SupabaseApiClient.apiService
    private val online get() = SupabaseApiClient.isConfigured

    /** Ambil data terbaru dari Supabase ke cache Room. Di mode lokal tidak melakukan apa-apa. */
    suspend fun refresh(): Result<Unit> = runCatching {
        if (!online) return@runCatching
        coroutineScope {
            val blok = async { api.getBlok() }
            val pupuk = async { api.getPemupukan() }
            val siram = async { api.getPenyiraman() }
            val panen = async { api.getPanen() }
            db.blokKebunDao().replaceAll(blok.await().map { it.toEntity() })
            db.pemupukanDao().replaceAll(pupuk.await().map { it.toEntity() })
            db.penyiramanDao().replaceAll(siram.await().map { it.toEntity() })
            db.panenDao().replaceAll(panen.await().map { it.toEntity() })
        }
    }.mapError()

    suspend fun loadAll(): KebunData = KebunData(
        blok = db.blokKebunDao().getAll(),
        pemupukan = db.pemupukanDao().getAll(),
        penyiraman = db.penyiramanDao().getAll(),
        panen = db.panenDao().getAll()
    )

    suspend fun getBlok(): List<BlokKebunEntity> = db.blokKebunDao().getAll()

    // ---------------- Input data petani ----------------

    suspend fun addPemupukan(jenis: String, jumlahKg: Double, tanggal: String, blok: String): Result<Unit> =
        runCatching {
            val local = PemupukanEntity(
                jenisPupuk = jenis, jumlahKg = jumlahKg, tanggal = tanggal, blok = blok,
                petani = session.nama, userId = session.userId
            )
            if (online) {
                val saved = api.addPemupukan(
                    PemupukanDto(jenisPupuk = jenis, jumlahKg = jumlahKg, tanggal = tanggal, blok = blok, petani = session.nama)
                ).first()
                db.pemupukanDao().insert(saved.toEntity())
            } else db.pemupukanDao().insert(local)
            Unit
        }.mapError()

    suspend fun addPenyiraman(tanggal: String, kondisi: String, blok: String, catatan: String): Result<Unit> =
        runCatching {
            if (online) {
                val saved = api.addPenyiraman(
                    PenyiramanDto(tanggal = tanggal, kondisiKebun = kondisi, blok = blok, catatan = catatan, petani = session.nama)
                ).first()
                db.penyiramanDao().insert(saved.toEntity())
            } else db.penyiramanDao().insert(
                PenyiramanEntity(
                    tanggal = tanggal, kondisiKebun = kondisi, blok = blok, catatan = catatan,
                    petani = session.nama, userId = session.userId
                )
            )
            Unit
        }.mapError()

    suspend fun addPanen(jumlahKg: Double, tanggal: String, blok: String): Result<Unit> =
        runCatching {
            if (online) {
                val saved = api.addPanen(
                    PanenDto(jumlahKg = jumlahKg, tanggal = tanggal, blok = blok, petani = session.nama)
                ).first()
                db.panenDao().insert(saved.toEntity())
            } else db.panenDao().insert(
                PanenEntity(jumlahKg = jumlahKg, tanggal = tanggal, blok = blok, petani = session.nama, userId = session.userId)
            )
            Unit
        }.mapError()

    suspend fun updatePanen(id: Long, jumlahKg: Double, tanggal: String, blok: String): Result<Unit> =
        runCatching {
            if (online) {
                val saved = api.updatePanen("eq.$id", PanenDto(id = id, jumlahKg = jumlahKg, tanggal = tanggal, blok = blok, petani = session.nama)).first()
                db.panenDao().insert(saved.toEntity())
            } else {
                db.panenDao().insert(PanenEntity(id = id, jumlahKg = jumlahKg, tanggal = tanggal, blok = blok, petani = session.nama, userId = session.userId))
            }
            Unit
        }.mapError()

    suspend fun deletePanen(panen: PanenEntity): Result<Unit> = runCatching {
        if (online) {
            val res = api.deletePanen("eq.${panen.id}")
            if (!res.isSuccessful) throw HttpException(res)
        }
        db.panenDao().delete(panen)
    }.mapError()

    // ---------------- Blok kebun (dikelola pemilik) ----------------

    suspend fun saveBlok(id: Long?, nama: String, luasHa: Double, jumlahPohon: Int): Result<Unit> =
        runCatching {
            val dto = BlokKebunDto(nama = nama, luasHa = luasHa, jumlahPohon = jumlahPohon)
            if (online) {
                val saved = if (id == null) api.addBlok(dto).first() else api.updateBlok("eq.$id", dto).first()
                db.blokKebunDao().insert(saved.toEntity())
            } else {
                db.blokKebunDao().insert(
                    BlokKebunEntity(id = id ?: 0, nama = nama, luasHa = luasHa, jumlahPohon = jumlahPohon)
                )
            }
            Unit
        }.mapError()

    suspend fun deleteBlok(blok: BlokKebunEntity): Result<Unit> = runCatching {
        if (online) {
            val res = api.deleteBlok("eq.${blok.id}")
            if (!res.isSuccessful) throw HttpException(res)
        }
        db.blokKebunDao().delete(blok)
    }.mapError()

    companion object {
        /** Gabungkan tiga tabel menjadi satu daftar riwayat (KF106, KF110). */
        fun toAktivitas(data: KebunData): List<AktivitasItem> {
            val pupuk = data.pemupukan.map {
                AktivitasItem(
                    it.id, JenisAktivitas.PEMUPUKAN, "Pemupukan ${it.jenisPupuk}",
                    "${it.blok} · ${Format.kg(it.jumlahKg)} ${it.jenisPupuk}",
                    it.tanggal, it.blok, it.petani, it.userId, it.createdAt, it.jumlahKg
                )
            }
            val siram = data.penyiraman.map {
                val catatan = if (it.catatan.isBlank()) "" else " · ${it.catatan}"
                AktivitasItem(
                    it.id, JenisAktivitas.PENYIRAMAN, "Penyiraman ${it.blok}",
                    "Kondisi: ${it.kondisiKebun}$catatan",
                    it.tanggal, it.blok, it.petani, it.userId, it.createdAt, 0.0
                )
            }
            val panen = data.panen.map {
                AktivitasItem(
                    it.id, JenisAktivitas.PANEN, "Panen ${it.blok}",
                    "Hasil ${Format.kg(it.jumlahKg)}",
                    it.tanggal, it.blok, it.petani, it.userId, it.createdAt, it.jumlahKg
                )
            }
            return (pupuk + siram + panen).sortedWith(
                compareByDescending<AktivitasItem> { it.tanggal }.thenByDescending { it.createdAt }
            )
        }
    }
}

// ---------------- Konversi DTO (Supabase) -> Entity (Room) ----------------

private fun String?.toMillis(): Long =
    this?.let { runCatching { OffsetDateTime.parse(it).toInstant().toEpochMilli() }.getOrNull() }
        ?: System.currentTimeMillis()

private fun BlokKebunDto.toEntity() =
    BlokKebunEntity(id = id ?: 0, nama = nama, luasHa = luasHa, jumlahPohon = jumlahPohon, createdAt = createdAt.toMillis())

private fun PemupukanDto.toEntity() = PemupukanEntity(
    id = id ?: 0, jenisPupuk = jenisPupuk, jumlahKg = jumlahKg, tanggal = tanggal, blok = blok,
    petani = petani, userId = userId.orEmpty(), createdAt = createdAt.toMillis()
)

private fun PenyiramanDto.toEntity() = PenyiramanEntity(
    id = id ?: 0, tanggal = tanggal, kondisiKebun = kondisiKebun, blok = blok, catatan = catatan,
    petani = petani, userId = userId.orEmpty(), createdAt = createdAt.toMillis()
)

private fun PanenDto.toEntity() = PanenEntity(
    id = id ?: 0, jumlahKg = jumlahKg, tanggal = tanggal, blok = blok,
    petani = petani, userId = userId.orEmpty(), createdAt = createdAt.toMillis()
)