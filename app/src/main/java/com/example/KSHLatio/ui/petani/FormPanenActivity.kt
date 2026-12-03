@file:Suppress("PackageName")

package com.example.KSHLatio.ui.petani

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.ksh_latio.databinding.ActivityFormPanenBinding
import com.example.KSHLatio.data.local.DatabaseHelper
import com.example.KSHLatio.util.DateHelper
import com.example.KSHLatio.util.ToastHelper

class FormPanenActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormPanenBinding
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormPanenBinding.inflate(layoutInflater)
        setContentView(binding.root)
        Log.e("onCreate", "FormPanenActivity dibuat pertama kali")

        dbHelper = DatabaseHelper(this)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        binding.etTanggal.setText(DateHelper.getCurrentDate())

        binding.btnSimpanPanen.setOnClickListener {
            val hasil = binding.etHasilPanen.text?.toString().orEmpty().trim()
            val blok = binding.etBlokKebun.text?.toString().orEmpty().trim()

            var isValid = true
            if (hasil.isEmpty()) {
                binding.tilHasilPanen.error = "Jumlah panen wajib diisi!"
                isValid = false
            } else binding.tilHasilPanen.error = null

            if (blok.isEmpty()) {
                binding.tilBlok.error = "Blok kebun wajib diisi!"
                isValid = false
            } else binding.tilBlok.error = null

            if (isValid) {
                val title = "Panen Kelapa Sawit"
                val desc = "$blok · Panen $hasil Kg"
                val success = dbHelper.insertAktivitas(title, desc, "Diajukan", DateHelper.getCurrentTime())

                if (success) {
                    ToastHelper.showSuccess(this, "Hasil panen $hasil Kg berhasil dicatat! 🌴")
                    finish()
                } else {
                    ToastHelper.showError(this, "Gagal menyimpan data ke database.")
                }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    override fun onStart() {
        super.onStart()
        Log.e("onStart", "FormPanenActivity terlihat di layar")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.e("onDestroy", "FormPanenActivity dihapus dari stack")
    }
}