@file:Suppress("PackageName")

package com.example.KSHLatio.ui.petani

import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.KSHLatio.app
import com.example.KSHLatio.util.FormHelper
import com.example.KSHLatio.util.applySystemBarsPadding
import com.example.ksh_latio.R
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import com.example.ksh_latio.databinding.ActivityFormPemupukanBinding

/** KF103 / UC03 - Input data pemupukan: jenis pupuk, jumlah, tanggal, blok kebun. */
class FormPemupukanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormPemupukanBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityFormPemupukanBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.applySystemBarsPadding(includeBottom = true)
        Log.e("onCreate", "FormPemupukanActivity dibuat pertama kali")

        // [P5] Toolbar + tombol back
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = getString(R.string.title_form_pemupukan)
            subtitle = getString(R.string.petani_oleh, app.session.nama)
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        FormHelper.setupDropdown(binding.etJenisPupuk, resources.getStringArray(R.array.jenis_pupuk).toList())
        FormHelper.setupTanggal(this, binding.etTanggal)
        muatBlok()
        FormHelper.hapusErrorSaatDiisi(binding.tilJenisPupuk, binding.tilJumlah, binding.tilBlok)
        binding.btnSimpanPemupukan.setOnClickListener { simpan() }
    }

    private fun muatBlok() {
        lifecycleScope.launch {
            val blok = app.sawitRepository.getBlok().map { it.nama }
            FormHelper.setupDropdown(binding.etBlokKebun, blok)
            if (blok.isEmpty()) binding.tilBlok.helperText = getString(R.string.blok_kosong_helper)
        }
    }

    private fun simpan() {
        val jenis = binding.etJenisPupuk.text?.toString().orEmpty().trim()
        val jumlahRaw = binding.etJumlahPupuk.text?.toString().orEmpty().trim()
        val blok = binding.etBlokKebun.text?.toString().orEmpty().trim()

        val jenisOk = FormHelper.wajib(binding.tilJenisPupuk, jenis, getString(R.string.err_jenis_pupuk))
        val jumlah = FormHelper.angkaPositif(binding.tilJumlah, jumlahRaw, getString(R.string.label_jumlah_pupuk))
        val blokOk = FormHelper.wajib(binding.tilBlok, blok, getString(R.string.err_blok))
        if (!jenisOk || jumlah == null || !blokOk) return

        setLoading(true)
        lifecycleScope.launch {
            tampilkanHasil(
                app.sawitRepository.addPemupukan(jenis, jumlah, FormHelper.tanggalIso(binding.etTanggal), blok)
            )
        }
    }

    private fun tampilkanHasil(result: Result<Unit>) {
        setLoading(false)
        result.onSuccess {
            // US-06: konfirmasi jelas bahwa data tersimpan
            MaterialAlertDialogBuilder(this)
                .setIcon(R.drawable.ic_check)
                .setTitle(R.string.data_tersimpan)
                .setMessage(R.string.data_tersimpan_msg)
                .setCancelable(false)
                .setPositiveButton(R.string.ok) { _, _ -> finish() }
                .show()
        }.onFailure { e ->
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.gagal_menyimpan)
                .setMessage(e.message)
                .setPositiveButton(R.string.coba_lagi, null)
                .show()
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.btnSimpanPemupukan.isEnabled = !loading
        binding.progressSimpan.visibility = if (loading) View.VISIBLE else View.GONE
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onStart() {
        super.onStart()
        Log.e("onStart", "onStart: FormPemupukanActivity terlihat di layar")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.e("onDestroy", "FormPemupukanActivity dihapus dari stack")
    }
}
