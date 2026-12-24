@file:Suppress("PackageName")

package com.example.KSHLatio.qr

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.KSHLatio.app
import com.example.KSHLatio.kebun.DetailBlokActivity
import com.example.KSHLatio.util.QrHelper
import com.example.KSHLatio.util.applySystemBarsPadding
import com.example.KSHLatio.util.pasangToolbar
import com.example.ksh_latio.R
import com.example.ksh_latio.databinding.ActivityScanBlokBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.launch
import java.util.concurrent.Executors

/** [P14] Scan QR papan blok (CameraX + ML Kit), lalu langsung membuka Detail Blok. */
class ScanBlokActivity : AppCompatActivity() {

    private lateinit var binding: ActivityScanBlokBinding
    private val cameraExecutor = Executors.newSingleThreadExecutor()
    private val scanner = BarcodeScanning.getClient(
        BarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_QR_CODE).build()
    )

    /** Mencegah satu QR membuka halaman detail berkali-kali. */
    private var sedangDiproses = false

    private val izinKamera = registerForActivityResult(ActivityResultContracts.RequestPermission()) { diizinkan ->
        if (diizinkan) mulaiKamera() else binding.tvHasilScan.setText(R.string.izin_kamera_diperlukan)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityScanBlokBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.applySystemBarsPadding(includeBottom = true)
        Log.e("onCreate", "ScanBlokActivity dibuat pertama kali")

        pasangToolbar(binding.toolbar, getString(R.string.scan_qr_blok))
        binding.btnPilihManual.setOnClickListener { pilihManual() }

        val punyaIzin = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (punyaIzin) mulaiKamera() else izinKamera.launch(Manifest.permission.CAMERA)
    }

    override fun onResume() {
        super.onResume()
        sedangDiproses = false
    }

    private fun mulaiKamera() {
        val future = ProcessCameraProvider.getInstance(this)
        future.addListener({
            if (isDestroyed) return@addListener
            try {
                val provider = future.get()
                val preview = Preview.Builder().build().apply {
                    setSurfaceProvider(binding.previewView.surfaceProvider)
                }
                val analisis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .apply { setAnalyzer(cameraExecutor) { bacaQr(it) } }
                provider.unbindAll()
                provider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, preview, analisis)
            } catch (e: Exception) {
                Log.e("ScanBlok", "Gagal memulai kamera", e)
                binding.tvHasilScan.setText(R.string.kamera_gagal)
            }
        }, ContextCompat.getMainExecutor(this))
    }

    @OptIn(ExperimentalGetImage::class)
    private fun bacaQr(proxy: ImageProxy) {
        val gambar = proxy.image
        if (gambar == null) {
            proxy.close()
            return
        }
        scanner.process(InputImage.fromMediaImage(gambar, proxy.imageInfo.rotationDegrees))
            .addOnSuccessListener { daftar -> daftar.firstOrNull()?.rawValue?.let { prosesHasil(it) } }
            .addOnCompleteListener { proxy.close() }
    }

    private fun prosesHasil(isi: String) {
        if (sedangDiproses || isDestroyed) return
        val nama = QrHelper.namaBlok(isi)
        if (nama == null) {
            binding.tvHasilScan.setText(R.string.qr_bukan_blok)
            return
        }
        sedangDiproses = true
        lifecycleScope.launch {
            if (app.sawitRepository.getBlok().any { it.nama == nama }) {
                bukaDetail(nama)
            } else {
                binding.tvHasilScan.text = getString(R.string.blok_x_tidak_ada, nama)
                sedangDiproses = false
            }
        }
    }

    /** Cadangan jika kamera tidak tersedia atau papan QR rusak. */
    private fun pilihManual() {
        lifecycleScope.launch {
            val nama = app.sawitRepository.getBlok().map { it.nama }.toTypedArray()
            val dialog = MaterialAlertDialogBuilder(this@ScanBlokActivity).setTitle(R.string.pilih_blok)
            if (nama.isEmpty()) dialog.setMessage(R.string.blok_kosong)
            else dialog.setItems(nama) { _, i -> bukaDetail(nama[i]) }
            dialog.setNegativeButton(R.string.batal, null).show()
        }
    }

    private fun bukaDetail(nama: String) {
        startActivity(Intent(this, DetailBlokActivity::class.java).putExtra(DetailBlokActivity.EXTRA_BLOK, nama))
    }

    override fun onStart() {
        super.onStart()
        Log.e("onStart", "onStart: ScanBlokActivity terlihat di layar")
    }

    override fun onDestroy() {
        super.onDestroy()
        scanner.close()
        cameraExecutor.shutdown()
        Log.e("onDestroy", "ScanBlokActivity dihapus dari stack")
    }
}
