@file:Suppress("PackageName")

package com.example.KSHLatio.aktivitas

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.setPadding
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.KSHLatio.BaseActivity
import com.example.KSHLatio.app
import com.example.KSHLatio.data.api.SupabaseApiClient
import com.example.KSHLatio.data.model.AktivitasItem
import com.example.KSHLatio.data.model.JenisAktivitas
import com.example.KSHLatio.data.repository.SawitRepository
import com.example.KSHLatio.message.NotifikasiActivity
import com.example.KSHLatio.ui.petani.FormPanenActivity
import com.example.KSHLatio.ui.petani.FormPemupukanActivity
import com.example.KSHLatio.ui.petani.FormPenyiramanActivity
import com.example.KSHLatio.util.Format
import com.example.KSHLatio.util.KebunStats
import com.example.KSHLatio.util.addStatusStat
import com.example.KSHLatio.util.initials
import com.example.ksh_latio.R
import com.example.ksh_latio.databinding.FragmentAktivitasBinding
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Riwayat perawatan kebun.
 * - Pemilik: seluruh data + grafik aktivitas perawatan (KF109, KF110 / UC08, UC09).
 * - Petani : hanya data yang ia input sendiri.
 * Filter berdasarkan jenis aktivitas (US-11) dan periode waktu (US-12).
 */
class AktivitasFragment : Fragment() {

    private var _binding: FragmentAktivitasBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: RiwayatAdapter
    private var semua: List<AktivitasItem> = emptyList()
    private var stats: KebunStats? = null

    private var filterJenis: JenisAktivitas? = null
    private var dariTanggal: LocalDate? = null
    private var sampaiTanggal: LocalDate? = null
    private var periodeGrafik = 6

    private val isPemilik get() = requireContext().app.session.isPemilik

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAktivitasBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val act = requireActivity() as AppCompatActivity
        act.setSupportActionBar(binding.toolbar)
        act.supportActionBar?.setDisplayShowTitleEnabled(false)

        val session = requireContext().app.session
        binding.header.tvTanggal.text = Format.tanggalHeader()
        binding.header.tvAvatar.text = session.nama.initials()
        binding.header.tvAvatar.setOnClickListener { (requireActivity() as? BaseActivity)?.openDrawer() }
        binding.header.flBell.setOnClickListener {
            startActivity(Intent(requireContext(), NotifikasiActivity::class.java))
        }

        // Pemilik hanya memantau (tidak input), petani melihat riwayat miliknya sendiri
        binding.btnBuatAksi.visibility = if (isPemilik) View.GONE else View.VISIBLE
        binding.cardGrafik.visibility = if (isPemilik) View.VISIBLE else View.GONE
        binding.tvJudulRiwayat.text = getString(if (isPemilik) R.string.riwayat_title else R.string.riwayat_title_petani)
        binding.btnBuatAksi.setOnClickListener { pilihForm() }

        adapter = RiwayatAdapter(tampilkanPetani = isPemilik) { item ->
            DetailAktivitasSheet.show(childFragmentManager, item)
        }
        binding.rvRiwayat.layoutManager = LinearLayoutManager(requireContext())
        binding.rvRiwayat.adapter = adapter

        // [P9] ChipGroup: deteksi chip yang dipilih
        binding.chipGroupFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            filterJenis = when (checkedIds.firstOrNull()) {
                R.id.chipPemupukan -> JenisAktivitas.PEMUPUKAN
                R.id.chipPenyiraman -> JenisAktivitas.PENYIRAMAN
                R.id.chipPanen -> JenisAktivitas.PANEN
                else -> null
            }
            terapkanFilter()
        }
        binding.btnPeriode.setOnClickListener { pilihPeriode() }
        binding.btnResetPeriode.setOnClickListener {
            dariTanggal = null
            sampaiTanggal = null
            terapkanFilter()
        }
        binding.tvPeriodeGrafik.setOnClickListener { pilihPeriodeGrafik() }

        buatLegenda()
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
            tampilkan(repo)
            if (SupabaseApiClient.isConfigured) {
                repo.refresh().onFailure { e ->
                    Snackbar.make(binding.root, e.message.orEmpty(), Snackbar.LENGTH_LONG)
                        .setAction(R.string.coba_lagi) { muatData() }
                        .show()
                }
                tampilkan(repo)
            }
            binding.swipeRefresh.isRefreshing = false
        }
    }

    private suspend fun tampilkan(repo: SawitRepository) {
        val data = repo.loadAll()
        val userId = requireContext().app.session.userId
        semua = SawitRepository.toAktivitas(data).let { list ->
            if (isPemilik) list else list.filter { it.userId == userId }
        }
        val s = KebunStats(data, semua)
        stats = s

        binding.rowStat1.removeAllViews()
        binding.rowStat2.removeAllViews()
        binding.rowStat1.addStatusStat(
            JenisAktivitas.PEMUPUKAN.label, s.jumlahBulanIni(JenisAktivitas.PEMUPUKAN).toString(),
            getString(R.string.kali_bulan_ini), JenisAktivitas.PEMUPUKAN.iconRes, R.color.primary, R.color.mint
        ) { pilihChip(R.id.chipPemupukan) }
        binding.rowStat1.addStatusStat(
            JenisAktivitas.PENYIRAMAN.label, s.jumlahBulanIni(JenisAktivitas.PENYIRAMAN).toString(),
            getString(R.string.kali_bulan_ini), JenisAktivitas.PENYIRAMAN.iconRes, R.color.blue, R.color.blue_soft
        ) { pilihChip(R.id.chipPenyiraman) }
        binding.rowStat2.addStatusStat(
            getString(R.string.total_panen), Format.angka(semua
                .filter { it.jenis == JenisAktivitas.PANEN && Format.parse(it.tanggal)?.let { d -> d.year == LocalDate.now().year && d.month == LocalDate.now().month } == true }
                .sumOf { it.nilaiKg }),
            getString(R.string.kg_bulan_ini), JenisAktivitas.PANEN.iconRes, R.color.amber, R.color.amber_soft
        ) { pilihChip(R.id.chipPanen) }
        binding.rowStat2.addStatusStat(
            getString(R.string.aktivitas_hari_ini), s.aktivitasHariIni.toString(),
            getString(R.string.kegiatan), R.drawable.ic_show_chart, R.color.purple, R.color.purple_soft
        )

        tampilkanGrafik()
        terapkanFilter()
    }

    /** KF109: grafik frekuensi aktivitas perawatan per bulan. */
    private fun tampilkanGrafik() {
        val s = stats ?: return
        val seri = s.frekuensiPerBulan(periodeGrafik)
        binding.chartAktivitas.setData(seri)
        val ada = seri.any { (_, m) -> m.values.any { it > 0 } }
        binding.tvGrafikKosong.visibility = if (ada) View.GONE else View.VISIBLE
        binding.tvPeriodeGrafik.text = getString(R.string.periode_bulan, periodeGrafik)
    }

    /** KF110: terapkan filter jenis + periode ke daftar riwayat. */
    private fun terapkanFilter() {
        val hasil = semua.filter { item ->
            val tgl = Format.parse(item.tanggal)
            (filterJenis == null || item.jenis == filterJenis) &&
                (dariTanggal == null || (tgl != null && !tgl.isBefore(dariTanggal))) &&
                (sampaiTanggal == null || (tgl != null && !tgl.isAfter(sampaiTanggal)))
        }
        adapter.submitList(hasil)

        val adaFilter = filterJenis != null || dariTanggal != null
        binding.tvJumlahHasil.text = getString(R.string.n_data, hasil.size)
        binding.tvKosongRiwayat.visibility = if (hasil.isEmpty()) View.VISIBLE else View.GONE
        binding.tvKosongRiwayat.text = getString(
            if (semua.isEmpty()) R.string.belum_ada_riwayat
            else if (adaFilter) R.string.data_tidak_ditemukan
            else R.string.belum_ada_riwayat
        )
        binding.btnResetPeriode.visibility = if (dariTanggal != null) View.VISIBLE else View.GONE
        binding.btnPeriode.text = if (dariTanggal != null && sampaiTanggal != null)
            "${Format.tanggal(dariTanggal.toString())} – ${Format.tanggal(sampaiTanggal.toString())}"
        else getString(R.string.semua_periode)
    }

    private fun pilihChip(id: Int) {
        binding.chipGroupFilter.check(id)
        binding.scrollAktivitas.post {
            binding.scrollAktivitas.smoothScrollTo(0, binding.rvRiwayat.top)
        }
    }

    /** US-12: pilih rentang tanggal (dari - sampai). */
    private fun pilihPeriode() {
        val picker = MaterialDatePicker.Builder.dateRangePicker()
            .setTitleText(R.string.pilih_periode)
            .build()
        picker.addOnPositiveButtonClickListener { range ->
            val dari = range.first ?: return@addOnPositiveButtonClickListener
            val sampai = range.second ?: dari
            dariTanggal = Instant.ofEpochMilli(dari).atZone(ZoneOffset.UTC).toLocalDate()
            sampaiTanggal = Instant.ofEpochMilli(sampai).atZone(ZoneOffset.UTC).toLocalDate()
            terapkanFilter()
        }
        picker.show(childFragmentManager, "periode")
    }

    private fun pilihPeriodeGrafik() {
        val pilihan = intArrayOf(3, 6, 12)
        val label = pilihan.map { getString(R.string.n_bulan_terakhir, it) }.toTypedArray()
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.pilih_periode)
            .setSingleChoiceItems(label, pilihan.indexOf(periodeGrafik)) { dialog, which ->
                periodeGrafik = pilihan[which]
                tampilkanGrafik()
                dialog.dismiss()
            }
            .show()
    }

    /** Petani: pilih form input dari tombol "Buat aksi". */
    private fun pilihForm() {
        val pilihan = JenisAktivitas.entries.map { it.label }.toTypedArray()
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.input_perawatan)
            .setItems(pilihan) { _, which ->
                val tujuan = when (JenisAktivitas.entries[which]) {
                    JenisAktivitas.PEMUPUKAN -> FormPemupukanActivity::class.java
                    JenisAktivitas.PENYIRAMAN -> FormPenyiramanActivity::class.java
                    JenisAktivitas.PANEN -> FormPanenActivity::class.java
                }
                startActivity(Intent(requireContext(), tujuan))
            }
            .setNegativeButton(R.string.batal, null)
            .show()
    }

    private fun buatLegenda() {
        val d = resources.displayMetrics.density
        JenisAktivitas.entries.forEach { j ->
            val tv = TextView(requireContext()).apply {
                text = j.label
                textSize = 11f
                setTextColor(ContextCompat.getColor(context, R.color.text_gray))
                setPadding((8 * d).toInt())
                compoundDrawablePadding = (6 * d).toInt()
                setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.bg_legend_dot, 0, 0, 0)
                compoundDrawableTintList = ColorStateList.valueOf(ContextCompat.getColor(context, j.colorRes))
            }
            binding.llLegend.addView(tv, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
