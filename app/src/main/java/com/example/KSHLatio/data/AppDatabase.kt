@file:Suppress("PackageName")

package com.example.KSHLatio.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.KSHLatio.data.dao.BlokKebunDao
import com.example.KSHLatio.data.dao.NoteDao
import com.example.KSHLatio.data.dao.PanenDao
import com.example.KSHLatio.data.dao.PemupukanDao
import com.example.KSHLatio.data.dao.PenyiramanDao
import com.example.KSHLatio.data.dao.UserDao
import com.example.KSHLatio.data.entity.BlokKebunEntity
import com.example.KSHLatio.data.entity.NoteEntity
import com.example.KSHLatio.data.entity.PanenEntity
import com.example.KSHLatio.data.entity.PemupukanEntity
import com.example.KSHLatio.data.entity.PenyiramanEntity
import com.example.KSHLatio.data.entity.UserEntity
import com.example.KSHLatio.util.HashUtil
import com.example.ksh_latio.BuildConfig
import java.time.LocalDate

/**
 * [P13] Database Room SawitMON.
 * - Mode lokal: Room menjadi sumber data utama.
 * - Mode Supabase: Room dipakai sebagai cache offline dari data server.
 */
@Database(
    entities = [
        NoteEntity::class,
        BlokKebunEntity::class,
        PemupukanEntity::class,
        PenyiramanEntity::class,
        PanenEntity::class,
        UserEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun blokKebunDao(): BlokKebunDao
    abstract fun pemupukanDao(): PemupukanDao
    abstract fun penyiramanDao(): PenyiramanDao
    abstract fun panenDao(): PanenDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sawitmon_database"
                )
                    .addCallback(SeedCallback)
                    .build().also { INSTANCE = it }
            }
        }
    }

    /** Data awal untuk MODE LOKAL saja (akun demo, blok kebun, dan contoh catatan perawatan). */
    private object SeedCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            if (BuildConfig.SUPABASE_URL.isNotBlank()) return
            val now = System.currentTimeMillis()

            fun user(nama: String, email: String, pass: String, role: String) =
                db.execSQL(
                    "INSERT INTO users (nama, email, passwordHash, role, createdAt) VALUES (?, ?, ?, ?, ?)",
                    arrayOf<Any?>(nama, email, HashUtil.sha256(pass), role, now)
                )
            user("Ibu Santi", "pemilik@sawitmon.id", "pemilik123", "pemilik")
            user("Anto", "petani@sawitmon.id", "petani123", "petani")

            listOf(
                Triple("Blok A", 0.75, 40), Triple("Blok B", 0.6, 32),
                Triple("Blok C", 0.65, 30), Triple("Blok D", 0.5, 26)
            ).forEach { (nama, luas, pohon) ->
                db.execSQL(
                    "INSERT INTO blok_kebun (nama, luasHa, jumlahPohon, createdAt) VALUES (?, ?, ?, ?)",
                    arrayOf<Any?>(nama, luas, pohon, now)
                )
            }

            // Contoh riwayat 6 bulan terakhir supaya grafik langsung terisi
            val today = LocalDate.now()
            val blok = listOf("Blok A", "Blok B", "Blok C", "Blok D")
            val panenKg = listOf(820.0, 960.0, 1100.0, 1240.0, 1320.0, 1477.0)
            // Tanggal contoh tidak boleh melewati hari ini
            fun tanggal(bulan: LocalDate, hari: Int): String {
                val batas = if (bulan.month == today.month && bulan.year == today.year) today.dayOfMonth
                else bulan.lengthOfMonth()
                return bulan.withDayOfMonth(minOf(hari, batas)).toString()
            }
            for (m in 0 until 6) {
                val bulan = today.minusMonths((5 - m).toLong())
                val tgl = tanggal(bulan, 12)
                db.execSQL(
                    "INSERT INTO panen (jumlahKg, tanggal, blok, petani, userId, createdAt) VALUES (?, ?, ?, ?, ?, ?)",
                    arrayOf<Any?>(panenKg[m], tgl, blok[m % 4], "Anto", "2", now)
                )
                if (m % 2 == 0) {
                    db.execSQL(
                        "INSERT INTO pemupukan (jenisPupuk, jumlahKg, tanggal, blok, petani, userId, createdAt) VALUES (?, ?, ?, ?, ?, ?, ?)",
                        arrayOf<Any?>("NPK", 50.0, tanggal(bulan, 5), blok[(m + 1) % 4], "Anto", "2", now)
                    )
                }
                db.execSQL(
                    "INSERT INTO penyiraman (tanggal, kondisiKebun, blok, catatan, petani, userId, createdAt) VALUES (?, ?, ?, ?, ?, ?, ?)",
                    arrayOf<Any?>(tanggal(bulan, 8), "Tanah kering", blok[(m + 2) % 4], "", "Anto", "2", now)
                )
            }
        }
    }
}
