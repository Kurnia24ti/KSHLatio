@file:Suppress("PackageName")

package com.example.KSHLatio.galeri

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.KSHLatio.util.Format
import com.example.KSHLatio.util.ToastHelper
import com.example.KSHLatio.util.applySystemBarsPadding
import com.example.KSHLatio.util.pasangToolbar
import com.example.ksh_latio.R
import com.example.ksh_latio.databinding.ActivityDetailFotoBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.io.File

/** Tampilan penuh satu foto kebun, bisa dibagikan atau dihapus. */
class DetailFotoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailFotoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetailFotoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.applySystemBarsPadding(includeBottom = true)
        Log.e("onCreate", "DetailFotoActivity dibuat pertama kali")

        pasangToolbar(binding.toolbar, getString(R.string.detail_foto))

        val foto = FotoStorage.baca(File(intent.getStringExtra(EXTRA_PATH).orEmpty()))
        if (foto == null || !foto.file.exists()) {
            finish()
            return
        }
        binding.tvBlokFoto.text = foto.blok
        binding.tvTanggalFoto.text = getString(R.string.diambil_pada, Format.tanggal(foto.tanggalIso))
        Glide.with(this).load(foto.file).fitCenter().into(binding.ivFotoBesar)

        binding.btnBagikanFoto.setOnClickListener { bagikan(foto.file) }
        binding.btnHapusFoto.setOnClickListener { konfirmasiHapus(foto.file) }
    }

    private fun bagikan(file: File) {
        val kirim = Intent(Intent.ACTION_SEND)
            .setType("image/jpeg")
            .putExtra(Intent.EXTRA_STREAM, FotoStorage.uri(this, file))
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        startActivity(Intent.createChooser(kirim, getString(R.string.bagikan)))
    }

    private fun konfirmasiHapus(file: File) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.hapus_foto)
            .setMessage(R.string.hapus_foto_msg)
            .setPositiveButton(R.string.hapus) { _, _ ->
                if (file.delete()) {
                    ToastHelper.showSuccess(this, getString(R.string.foto_dihapus))
                    finish()
                } else {
                    ToastHelper.showError(this, getString(R.string.foto_gagal_dihapus))
                }
            }
            .setNegativeButton(R.string.batal, null)
            .show()
    }

    override fun onStart() {
        super.onStart()
        Log.e("onStart", "onStart: DetailFotoActivity terlihat di layar")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.e("onDestroy", "DetailFotoActivity dihapus dari stack")
    }

    companion object {
        const val EXTRA_PATH = "path"
    }
}
