@file:Suppress("PackageName")

package com.example.KSHLatio.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.KSHLatio.BaseActivity
import com.example.KSHLatio.app
import com.example.KSHLatio.aktivitas.DetailAktivitasSheet
import com.example.KSHLatio.data.api.SupabaseApiClient
import com.example.KSHLatio.data.model.JenisAktivitas
import com.example.KSHLatio.data.repository.SawitRepository
import com.example.KSHLatio.message.NotifikasiActivity
import com.example.KSHLatio.util.Format
import com.example.KSHLatio.util.KebunStats
import com.example.KSHLatio.util.addAktivitas
import com.example.KSHLatio.util.addBigStat
import com.example.KSHLatio.util.addOpsStat
import com.example.KSHLatio.util.initials
import com.example.ksh_latio.R
import com.example.ksh_latio.databinding.FragmentHomeBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Dashboard Pemilik.
 * KF107 / UC06: ringkasan total panen, jumlah aktivitas perawatan, dan update terakhir.
 * KF108 / UC07: grafik perkembangan hasil panen dari waktu ke waktu.
 */
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private var stats: KebunStats? = null
    private var periodeBulan = 6
    private val pilihanPeriode = intArrayOf(3, 6, 12)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // [P7] Toolbar di Fragment
        val act = requireActivity() as AppCompatActivity
        act.setSupportActionBar(binding.toolbar)
        act.supportActionBar?.setDisplayShowTitleEnabled(false)

        val session = requireContext().app.session
        binding.header.tvTanggal.text = Format.tanggalHeader()
        binding.header.tvAvatar.text = session.nama.initials()
        binding.header.tvAvatar.setOnClickListener { (requireActivity() as? BaseActivity)?.openDrawer() }
        binding.header.flBell.setOnClickListener {
            binding.header.viewNotifDot.visibility = View.GONE
            startActivity(Intent(requireContext(), NotifikasiActivity::class.java))
        }

        binding.tvPeriode.setOnClickListener { pilihPeriode() }
        binding.tvLihatDetail.setOnClickListener { keAktivitas() }
        binding.tvLihatSemua.setOnClickListener { keAktivitas() }

        binding.swipeRefresh.setColorSchemeResources(R.color.primary)
        binding.swipeRefresh.setOnRefreshListener { muatData() }
    }

    override fun onResume() {
        super.onResume()
        muatData()
    }

    private fun muatData() {
        viewLifecycleOwner.lifecycleScope.launch {
            val repo = requireContext().app.sawitRepository
            tampilkan(repo.loadAll().let { KebunStats(it, SawitRepository.toAktivitas(it)) })
            if (SupabaseApiClient.isConfigured) {
                // UC06 alternate flow 2: koneksi terputus -> notifikasi, data cache tetap tampil
                repo.refresh().onFailure { e ->
                    Snackbar.make(binding.root, e.message.orEmpty(), Snackbar.LENGTH_LONG)
                        .setAction(R.string.coba_lagi) { muatData() }
                        .show()
                }
                tampilkan(repo.loadAll().let { KebunStats(it, SawitRepository.toAktivitas(it)) })
            }
            binding.swipeRefresh.isRefreshing = false
        }
    }

    private fun tampilkan(s: KebunStats) {
        stats = s
        val aktivitas = s.aktivitas

        binding.tvKosongDashboard.visibility = if (s.isEmpty) View.VISIBLE else View.GONE
        binding.tvUpdateTerakhir.text = s.terakhir?.let {
            getString(R.string.update_terakhir, it.judul, Format.relatif(it.tanggal), it.petani)
        } ?: getString(R.string.update_terakhir_kosong)
        binding.header.viewNotifDot.visibility =
            if (s.aktivitasHariIni > 0) View.VISIBLE else View.GONE

        // Total panen + produktivitas
        binding.rowTop.removeAllViews()
        val tren = s.trenPanenPersen
        binding.rowTop.addBigStat(
            getString(R.string.total_panen), Format.kg(s.totalPanenBulanIni), getString(R.string.panen_bulan_ini),
            badge = tren?.let { (if (it >= 0) "+" else "-") + Format.angka(abs(it)) + "%" },
            filled = true
        ) { keAktivitas() }
        binding.rowTop.addBigStat(
            getString(R.string.produktivitas), Format.angka(s.produktivitasTonHa),
            getString(R.string.ton_per_ha), showTrend = s.produktivitasTonHa > 0
        )

        // Operasional (jumlah aktivitas perawatan)
        binding.rowOps1.removeAllViews()
        binding.rowOps2.removeAllViews()
        binding.rowOps1.addOpsStat(
            getString(R.string.aktivitas), getString(R.string.hari_ini), s.aktivitasHariIni.toString(),
            R.drawable.ic_show_chart, R.color.purple, R.color.purple_soft
        ) { keAktivitas() }
        binding.rowOps1.addOpsStat(
            JenisAktivitas.PEMUPUKAN.label, getString(R.string.bulan_ini),
            s.jumlahBulanIni(JenisAktivitas.PEMUPUKAN).toString(),
            JenisAktivitas.PEMUPUKAN.iconRes, R.color.primary, R.color.mint
        ) { keAktivitas() }
        binding.rowOps2.addOpsStat(
            JenisAktivitas.PENYIRAMAN.label, getString(R.string.bulan_ini),
            s.jumlahBulanIni(JenisAktivitas.PENYIRAMAN).toString(),
            JenisAktivitas.PENYIRAMAN.iconRes, R.color.blue, R.color.blue_soft
        ) { keAktivitas() }
        binding.rowOps2.addOpsStat(
            getString(R.string.blok_aktif), getString(R.string.dari_n_blok, s.data.blok.size),
            s.blokAktif.toString(), R.drawable.ic_map, R.color.amber, R.color.amber_soft
        ) { (requireActivity() as? BaseActivity)?.selectTab(R.id.kebun) }

        tampilkanGrafik()

        // Aktivitas terbaru (3 data)
        val terbaru = aktivitas.take(3)
        binding.tvJumlahAktivitas.text = aktivitas.size.toString()
        binding.llAktivitas.removeAllViews()
        terbaru.forEachIndexed { i, item ->
            binding.llAktivitas.addAktivitas(item, showDivider = i != terbaru.lastIndex, tampilkanPetani = true) {
                DetailAktivitasSheet.show(childFragmentManager, item)
            }
        }
    }

    private fun tampilkanGrafik() {
        val s = stats ?: return
        val seri = s.panenPerBulan(periodeBulan)
        val adaData = seri.any { it.second > 0f }
        binding.chartPanen.setData(seri)
        binding.chartPanen.contentDescription = seri.joinToString { "${it.first} ${Format.kg(it.second.toDouble())}" }
        binding.tvChartKosong.visibility = if (adaData) View.GONE else View.VISIBLE
        binding.tvPeriode.text = getString(R.string.periode_bulan, periodeBulan)
        binding.tvChartSub.text = getString(R.string.home_chart_sub, periodeBulan)
        binding.tvTrenPanen.text = s.trenPeriode(periodeBulan)?.let {
            getString(R.string.tren_periode, (if (it >= 0) "+ " else "- ") + Format.angka(abs(it)))
        } ?: ""
    }

    private fun pilihPeriode() {
        val label = pilihanPeriode.map { getString(R.string.n_bulan_terakhir, it) }.toTypedArray()
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.pilih_periode)
            .setSingleChoiceItems(label, pilihanPeriode.indexOf(periodeBulan)) { dialog, which ->
                periodeBulan = pilihanPeriode[which]
                tampilkanGrafik()
                dialog.dismiss()
            }
            .show()
    }

    private fun keAktivitas() = (requireActivity() as? BaseActivity)?.selectTab(R.id.aktivitas)

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
