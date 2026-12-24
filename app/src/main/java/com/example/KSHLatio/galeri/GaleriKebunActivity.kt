@file:Suppress("PackageName")

package com.example.KSHLatio.galeri

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.KSHLatio.app
import com.example.KSHLatio.util.ToastHelper
import com.example.KSHLatio.util.applySystemBarsPadding
import com.example.KSHLatio.util.pasangToolbar
import com.example.ksh_latio.R
import com.example.ksh_latio.databinding.ActivityGaleriKebunBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.io.File

/** Galeri foto perawatan kebun: GridView + kamera [P14]. Bisa dibuka untuk semua blok atau satu blok. */
class GaleriKebunActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGaleriKebunBinding
    private val adapter = FotoGridAdapter()
    private val blokFilter by lazy { intent.getStringExtra(EXTRA_BLOK) }

    private var blokDipilih: String? = null
    private var fotoSementara: File? = null

    private val ambilFoto = registerForActivityResult(ActivityResultContracts.TakePicture()) { berhasil ->
        val file = fotoSementara
        fotoSementara = null
        if (berhasil && file != null && file.length() > 0) {
            ToastHelper.showSuccess(this, getString(R.string.foto_tersimpan))
        } else {
            file?.delete()
        }
        tampilkan()
    }

    private val izinKamera = registerForActivityResult(ActivityResultContracts.RequestPermission()) { diizinkan ->
        if (diizinkan) bukaKamera()
        else ToastHelper.showWarning(this, getString(R.string.izin_kamera_diperlukan))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Aplikasi bisa dimatikan sistem saat kamera terbuka, jadi lokasi foto ikut disimpan
        fotoSementara = savedInstanceState?.getString(KEY_FILE)?.let { File(it) }
        blokDipilih = savedInstanceState?.getString(KEY_BLOK)

        enableEdgeToEdge()
        binding = ActivityGaleriKebunBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.applySystemBarsPadding(includeBottom = true)
        Log.e("onCreate", "GaleriKebunActivity dibuat pertama kali")

        pasangToolbar(binding.toolbar, getString(R.string.galeri_kebun), blokFilter ?: getString(R.string.semua_blok))

        binding.gridFoto.adapter = adapter
        binding.gridFoto.setOnItemClickListener { _, _, position, _ ->
            startActivity(
                Intent(this, DetailFotoActivity::class.java)
                    .putExtra(DetailFotoActivity.EXTRA_PATH, adapter.getItem(position).file.absolutePath)
            )
        }
        binding.fabAmbilFoto.setOnClickListener { mulaiAmbilFoto() }
    }

    override fun onResume() {
        super.onResume()
        tampilkan()
    }

    private fun tampilkan() {
        val foto = FotoStorage.daftar(this, blokFilter)
        adapter.submit(foto)
        binding.tvKosongFoto.visibility = if (foto.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun mulaiAmbilFoto() {
        val blok = blokFilter
        if (blok != null) {
            blokDipilih = blok
            cekIzin()
            return
        }
        lifecycleScope.launch {
            val nama = app.sawitRepository.getBlok().map { it.nama }.toTypedArray()
            val dialog = MaterialAlertDialogBuilder(this@GaleriKebunActivity).setTitle(R.string.foto_untuk_blok)
            if (nama.isEmpty()) dialog.setMessage(R.string.blok_kosong)
            else dialog.setItems(nama) { _, i ->
                blokDipilih = nama[i]
                cekIzin()
            }
            dialog.setNegativeButton(R.string.batal, null).show()
        }
    }

    private fun cekIzin() {
        val punyaIzin = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (punyaIzin) bukaKamera() else izinKamera.launch(Manifest.permission.CAMERA)
    }

    private fun bukaKamera() {
        val file = FotoStorage.fileBaru(this, blokDipilih ?: return)
        fotoSementara = file
        try {
            ambilFoto.launch(FotoStorage.uri(this, file))
        } catch (e: ActivityNotFoundException) {
            Log.e("GaleriKebun", "Aplikasi kamera tidak ditemukan", e)
            fotoSementara = null
            ToastHelper.showError(this, getString(R.string.kamera_gagal))
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_FILE, fotoSementara?.absolutePath)
        outState.putString(KEY_BLOK, blokDipilih)
    }

    override fun onStart() {
        super.onStart()
        Log.e("onStart", "onStart: GaleriKebunActivity terlihat di layar")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.e("onDestroy", "GaleriKebunActivity dihapus dari stack")
    }

    companion object {
        const val EXTRA_BLOK = "blok"
        private const val KEY_FILE = "fotoSementara"
        private const val KEY_BLOK = "blokDipilih"
    }
}
