@file:Suppress("PackageName")

package com.example.KSHLatio.ui.petani

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.ksh_latio.databinding.ActivityFormPenyiramanBinding
import com.example.KSHLatio.data.local.DatabaseHelper
import com.example.KSHLatio.util.DateHelper
import com.example.KSHLatio.util.ToastHelper

class FormPenyiramanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormPenyiramanBinding
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormPenyiramanBinding.inflate(layoutInflater)
        setContentView(binding.root)
        Log.e("onCreate", "FormPenyiramanActivity dibuat pertama kali")

        dbHelper = DatabaseHelper(this)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        binding.etTanggal.setText(DateHelper.getCurrentDate())

        binding.btnSimpanPenyiraman.setOnClickListener {
            val kondisi = binding.etKondisiKebun.text?.toString().orEmpty().trim()

            if (kondisi.isEmpty()) {
                binding.tilKondisi.error = "Kondisi kebun wajib diisi!"
            } else {
                binding.tilKondisi.error = null
                val title = "Penyiraman Lahan"
                val desc = "Kondisi Lahan: $kondisi"
                val success = dbHelper.insertAktivitas(title, desc, "Selesai", DateHelper.getCurrentTime())

                if (success) {
                    ToastHelper.showSuccess(this, "Data penyiraman berhasil disimpan! 💧")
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
        Log.e("onStart", "FormPenyiramanActivity terlihat di layar")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.e("onDestroy", "FormPenyiramanActivity dihapus dari stack")
    }
}