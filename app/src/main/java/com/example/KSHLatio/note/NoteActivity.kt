@file:Suppress("PackageName")

package com.example.KSHLatio.note

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.KSHLatio.util.applySystemBarsPadding
import com.example.ksh_latio.databinding.ActivityNoteBinding

/** Wadah NoteFragment, dibuka dari kartu "Catatan Kebun" di halaman Kebun. */
class NoteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNoteBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityNoteBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.fragmentContainer.applySystemBarsPadding(includeBottom = true)
        Log.e("onCreate", "NoteActivity dibuat pertama kali")

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(binding.fragmentContainer.id, NoteFragment())
                .commit()
        }
    }

    override fun onStart() {
        super.onStart()
        Log.e("onStart", "onStart: NoteActivity terlihat di layar")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.e("onDestroy", "NoteActivity dihapus dari stack")
    }
}
