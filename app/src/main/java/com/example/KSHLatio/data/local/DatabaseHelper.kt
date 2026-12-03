@file:Suppress("PackageName")

package com.example.KSHLatio.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.KSHLatio.data.model.PanenModel

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        val createTablePanen = """
            CREATE TABLE $TABLE_PANEN (
                $KEY_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $KEY_TITLE TEXT,
                $KEY_DESC TEXT,
                $KEY_STATUS TEXT,
                $KEY_DATE TEXT,
                $KEY_IMAGE TEXT
            )
        """.trimIndent()
        db.execSQL(createTablePanen)

        // Insert initial dummy data
        db.execSQL("INSERT INTO $TABLE_PANEN ($KEY_TITLE, $KEY_DESC, $KEY_STATUS, $KEY_DATE, $KEY_IMAGE) VALUES ('Pengajuan B.A. 4', 'Blok C · Panen selesai', 'Diajukan', '08.42 WIB', '')")
        db.execSQL("INSERT INTO $TABLE_PANEN ($KEY_TITLE, $KEY_DESC, $KEY_STATUS, $KEY_DATE, $KEY_IMAGE) VALUES ('Pengajuan B.A. 6', 'Blok A · Menunggu verifikasi', 'Diajukan', '08.16 WIB', '')")
        db.execSQL("INSERT INTO $TABLE_PANEN ($KEY_TITLE, $KEY_DESC, $KEY_STATUS, $KEY_DATE, $KEY_IMAGE) VALUES ('Pemupukan NPK', 'Blok B · 50 Kg NPK Subur', 'Selesai', 'Kemarin', '')")
        db.execSQL("INSERT INTO $TABLE_PANEN ($KEY_TITLE, $KEY_DESC, $KEY_STATUS, $KEY_DATE, $KEY_IMAGE) VALUES ('Penyiraman Lahan', 'Blok D · Kondisi Tanah Baik', 'Selesai', '2 hari lalu', '')")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PANEN")
        onCreate(db)
    }

    fun insertAktivitas(title: String, desc: String, status: String, date: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_TITLE, title)
            put(KEY_DESC, desc)
            put(KEY_STATUS, status)
            put(KEY_DATE, date)
            put(KEY_IMAGE, "")
        }
        val result = db.insert(TABLE_PANEN, null, values)
        db.close()
        return result != -1L
    }

    fun getAllAktivitas(): List<PanenModel> {
        val list = mutableListOf<PanenModel>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_PANEN ORDER BY $KEY_ID DESC", null)

        if (cursor.moveToFirst()) {
            do {
                val title = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TITLE))
                val desc = cursor.getString(cursor.getColumnIndexOrThrow(KEY_DESC))
                val status = cursor.getString(cursor.getColumnIndexOrThrow(KEY_STATUS))
                val date = cursor.getString(cursor.getColumnIndexOrThrow(KEY_DATE))
                val image = cursor.getString(cursor.getColumnIndexOrThrow(KEY_IMAGE))
                list.add(PanenModel(title, desc, status, date, image))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }

    companion object {
        private const val DATABASE_NAME = "sawitmon.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_PANEN = "tb_aktivitas"
        private const val KEY_ID = "id"
        private const val KEY_TITLE = "title"
        private const val KEY_DESC = "description"
        private const val KEY_STATUS = "status"
        private const val KEY_DATE = "date"
        private const val KEY_IMAGE = "image"
    }
}