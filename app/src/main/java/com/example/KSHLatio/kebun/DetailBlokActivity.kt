@file:Suppress("PackageName")

package com.example.KSHLatio.kebun

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.KSHLatio.aktivitas.DetailAktivitasSheet
import com.example.KSHLatio.aktivitas.RiwayatAdapter
import com.example.KSHLatio.app
import com.example.KSHLatio.data.repository.SawitRepository
import com.example.KSHLatio.galeri.GaleriKebunActivity
import com.example.KSHLatio.qr.QrBlokActivity
import com.example.KSHLatio.util.Format
import com.example.KSHLatio.util.ToastHelper
import com.example.KSHLatio.util.addKebunStat
import com.example.KSHLatio.util.applySystemBarsPadding
import com.example.KSHLatio.util.pasangToolbar
import com.example.ksh_latio.R
import com.example.ksh_latio.databinding.ActivityDetailBlokBinding
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Detail satu blok kebun: luas, pohon, panen 12 bulan, dan riwayat perawatannya. */
class DetailBlokActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBlokBinding
    private lateinit var adapter: RiwayatAdapter
    private val namaBlok by lazy { intent.getStringExtra(EXTRA_BLOK).orEmpty() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetailBlokBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.applySystemBarsPadding(includeBottom = true)
        Log.e("onCreate", "DetailBlokActivity dibuat pertama kali")

        pasangToolbar(binding.toolbar, getString(R.string.detail_blok), namaBlok)

        adapter = RiwayatAdapter(tampilkanPetani = true) { item ->
            DetailAktivitasSheet.show(supportFragmentManager, item)
        }
        binding.rvRiwayatBlok.layoutManager = LinearLayoutManager(this)
        binding.rvRiwayatBlok.adapter = adapter

        // [P4] Kirim nama blok ke halaman lain dengan putExtra()
        binding.btnQrBlok.setOnClickListener {
            startActivity(Intent(this, QrBlokActivity::class.java).putExtra(QrBlokActivity.EXTRA_BLOK, namaBlok))
        }
        binding.btnFotoBlok.setOnClickListener {
            startActivity(
                Intent(this, GaleriKebunActivity::class.java).putExtra(GaleriKebunActivity.EXTRA_BLOK, namaBlok)
            )
        }
    }

    override fun onResume() {
        super.onResume()
        muatData()
    }

    private fun muatData() {
        lifecycleScope.launch {
            val data = app.sawitRepository.loadAll()
            val blok = data.blok.firstOrNull { it.nama == namaBlok }
            if (blok == null) {
                ToastHelper.showError(this@DetailBlokActivity, getString(R.string.blok_tidak_ditemukan))
                finish()
                return@launch
            }
            val batas = LocalDate.now().minusMonths(12)
            val panenKg = data.panen
                .filter { it.blok == namaBlok && Format.parse(it.tanggal)?.isAfter(batas) == true }
                .sumOf { it.jumlahKg }
            val riwayat = SawitRepository.toAktivitas(data).filter { it.blok == namaBlok }

            binding.tvNamaBlok.text = blok.nama
            binding.tvInfoBlok.text = getString(R.string.terdaftar_total_aktivitas, riwayat.size)

            binding.rowStat1.removeAllViews()
            binding.rowStat1.addKebunStat(
                Format.ha(blok.luasHa), getString(R.string.label_luas), R.drawable.ic_map, R.color.primary, R.color.mint
            )
            binding.rowStat1.addKebunStat(
                blok.jumlahPohon.toString(), getString(R.string.label_pohon),
                R.drawable.ic_eco, R.color.amber, R.color.amber_soft
            )
            binding.rowStat2.removeAllViews()
            binding.rowStat2.addKebunStat(
                Format.kg(panenKg), getString(R.string.total_panen_12_bulan),
                R.drawable.ic_inventory, R.color.purple, R.color.purple_soft
            )

            adapter.submitList(riwayat.take(MAKS_RIWAYAT))
            binding.tvKosongRiwayat.visibility = if (riwayat.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onStart() {
        super.onStart()
        Log.e("onStart", "onStart: DetailBlokActivity terlihat di layar")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.e("onDestroy", "DetailBlokActivity dihapus dari stack")
    }

    companion object {
        const val EXTRA_BLOK = "blok"
        private const val MAKS_RIWAYAT = 20
    }
}
