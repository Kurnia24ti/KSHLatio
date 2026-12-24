@file:Suppress("PackageName")

package com.example.KSHLatio.qr

import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.os.Environment
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.example.KSHLatio.util.QrHelper
import com.example.KSHLatio.util.ToastHelper
import com.example.KSHLatio.util.applySystemBarsPadding
import com.example.KSHLatio.util.pasangToolbar
import com.example.ksh_latio.R
import com.example.ksh_latio.databinding.ActivityQrBlokBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/** [P14] QR Code untuk papan penanda blok kebun (dibuat dengan ZXing). */
class QrBlokActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQrBlokBinding
    private var qr: Bitmap? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityQrBlokBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.applySystemBarsPadding(includeBottom = true)
        Log.e("onCreate", "QrBlokActivity dibuat pertama kali")

        val namaBlok = intent.getStringExtra(EXTRA_BLOK).orEmpty()
        pasangToolbar(binding.toolbar, getString(R.string.qr_blok), namaBlok)
        binding.tvNamaBlok.text = namaBlok

        lifecycleScope.launch {
            val hasil = withContext(Dispatchers.Default) { QrHelper.buatQr(QrHelper.isiQrBlok(namaBlok)) }
            qr = hasil
            binding.ivQrBlok.setImageBitmap(hasil)
        }
        binding.btnBagikanQr.setOnClickListener { bagikan() }
    }

    private fun bagikan() {
        val bitmap = qr ?: return
        lifecycleScope.launch {
            runCatching {
                val file = withContext(Dispatchers.IO) {
                    File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "qr_blok.png").also { f ->
                        f.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
                    }
                }
                val uri = FileProvider.getUriForFile(this@QrBlokActivity, "$packageName.fileprovider", file)
                val kirim = Intent(Intent.ACTION_SEND)
                    .setType("image/png")
                    .putExtra(Intent.EXTRA_STREAM, uri)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                startActivity(Intent.createChooser(kirim, getString(R.string.bagikan_qr)))
            }.onFailure { ToastHelper.showError(this@QrBlokActivity, getString(R.string.gagal_membagikan)) }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.e("onStart", "onStart: QrBlokActivity terlihat di layar")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.e("onDestroy", "QrBlokActivity dihapus dari stack")
    }

    companion object {
        const val EXTRA_BLOK = "blok"
    }
}
