@file:Suppress("PackageName")

package com.example.KSHLatio.ui.petani

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.ksh_latio.databinding.ActivityFormPemupukanBinding
import com.example.KSHLatio.data.local.DatabaseHelper
import com.example.KSHLatio.util.DateHelper
import com.example.KSHLatio.util.ToastHelper

class FormPemupukanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormPemupukanBinding
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormPemupukanBinding.inflate(layoutInflater)
        setContentView(binding.root)
        Log.e("onCreate", "FormPemupukanActivity dibuat pertama kali")

        dbHelper = DatabaseHelper(this)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        binding.etTanggal.setText(DateHelper.getCurrentDate())

        binding.btnSimpanPemupukan.setOnClickListener {
            val jenis = binding.etJenisPupuk.text?.toString().orEmpty().trim()
            val jumlah = binding.etJumlahPupuk.text?.toString().orEmpty().trim()
            val tanggal = binding.etTanggal.text?.toString().orEmpty().trim()
            val blok = binding.etBlokKebun.text?.toString().orEmpty().trim()

            var isValid = true
            if (jenis.isEmpty()) {
                binding.tilJenisPupuk.error = "Jenis pupuk wajib diisi!"
                isValid = false
            } else binding.tilJenisPupuk.error = null

            if (jumlah.isEmpty()) {
                binding.tilJumlah.error = "Jumlah pupuk wajib diisi!"
                isValid = false
            } else binding.tilJumlah.error = null

            if (blok.isEmpty()) {
                binding.tilBlok.error = "Blok kebun wajib diisi!"
                isValid = false
            } else binding.tilBlok.error = null

            if (isValid) {
                val title = "Pemupukan $jenis"
                val desc = "$blok · $jumlah Kg $jenis"
                val success = dbHelper.insertAktivitas(title, desc, "Selesai", DateHelper.getCurrentTime())

                if (success) {
                    ToastHelper.showSuccess(this, "Data pemupukan $jenis berhasil disimpan! 🌿")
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
        Log.e("onStart", "FormPemupukanActivity terlihat di layar")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.e("onDestroy", "FormPemupukanActivity dihapus dari stack")
    }
}