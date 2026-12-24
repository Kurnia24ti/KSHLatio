@file:Suppress("PackageName")

package com.example.KSHLatio.util

import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.example.ksh_latio.R

/** [P5] Toolbar hijau + tombol back, dipakai halaman-halaman detail. */
fun AppCompatActivity.pasangToolbar(toolbar: Toolbar, judul: String, subjudul: String? = null) {
    setSupportActionBar(toolbar)
    supportActionBar?.apply {
        title = judul
        subtitle = subjudul
        setDisplayHomeAsUpEnabled(true)
        setDisplayShowHomeEnabled(true)
        setHomeAsUpIndicator(R.drawable.ic_arrow_back)
    }
    toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
}
