@file:Suppress("PackageName")

package com.example.KSHLatio.home.pertemuan_13

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.ksh_latio.databinding.ActivityNoteFormBinding
import com.example.KSHLatio.data.local.AppDatabase
import com.example.KSHLatio.data.local.entity.NoteEntity
import com.example.KSHLatio.util.ToastHelper

class NoteFormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNoteFormBinding
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNoteFormBinding.inflate(layoutInflater)
        setContentView(binding.root)
        Log.e("onCreate", "NoteFormActivity dibuat pertama kali")

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        db = AppDatabase.getInstance(this)

        binding.btnSaveNote.setOnClickListener {
            val title = binding.etTitle.text?.toString().orEmpty().trim()
            val content = binding.etContent.text?.toString().orEmpty().trim()

            if (title.isNotBlank() && content.isNotBlank()) {
                val note = NoteEntity(
                    title = title,
                    content = content,
                    createdAt = System.currentTimeMillis()
                )
                db.noteDao().insert(note)
                ToastHelper.showSuccess(this, "Catatan Room berhasil disimpan! 📝")
                finish()
            } else {
                ToastHelper.showError(this, "Isi semua kolom catatan!")
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    override fun onStart() {
        super.onStart()
        Log.e("onStart", "onStart: NoteFormActivity terlihat di layar")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.e("onDestroy", "NoteFormActivity dihapus dari stack")
    }
}