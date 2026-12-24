@file:Suppress("PackageName")

package com.example.KSHLatio.laporan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.KSHLatio.data.model.JenisAktivitas
import com.example.KSHLatio.util.Format
import com.example.KSHLatio.util.KebunStats
import com.example.KSHLatio.util.addKebunStat
import com.example.ksh_latio.R
import com.example.ksh_latio.databinding.FragmentLaporanBlokBinding
import com.example.ksh_latio.databinding.FragmentLaporanPanenBinding
import com.example.ksh_latio.databinding.FragmentLaporanPerawatanBinding
import com.example.ksh_latio.databinding.ItemLaporanBlokBinding
import kotlinx.coroutines.launch
import java.time.YearMonth

/** Jalankan [aksi] setiap kali data atau periode laporan berubah. */
private fun Fragment.amatiLaporan(viewModel: LaporanViewModel, aksi: (KebunStats, Int) -> Unit) {
    viewLifecycleOwner.lifecycleScope.launch {
        viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.state.collect { s -> s.stats?.let { aksi(it, s.periodeBulan) } }
        }
    }
}

/** Tab 1: grafik dan ringkasan hasil panen. */
class LaporanPanenFragment : Fragment() {

    private var _binding: FragmentLaporanPanenBinding? = null
    private val binding get() = _binding!!
    private val viewModel: LaporanViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLaporanPanenBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        amatiLaporan(viewModel) { stats, bulan ->
            val seri = stats.panenPerBulan(bulan)
            val total = seri.sumOf { it.second.toDouble() }
            val terbaik = seri.maxByOrNull { it.second }?.takeIf { it.second > 0f }

            binding.tvSubGrafik.text = getString(R.string.home_chart_sub, bulan)
            binding.chartPanen.setData(seri)
            binding.chartPanen.contentDescription =
                seri.joinToString { "${it.first} ${Format.kg(it.second.toDouble())}" }
            binding.tvKosong.visibility = if (total > 0) View.GONE else View.VISIBLE

            binding.rowRingkasan.removeAllViews()
            binding.rowRingkasan.addKebunStat(
                Format.kg(total), getString(R.string.total_panen), R.drawable.ic_inventory, R.color.amber, R.color.amber_soft
            )
            binding.rowRingkasan.addKebunStat(
                Format.kg(total / bulan), getString(R.string.rata_per_bulan),
                R.drawable.ic_bar_chart, R.color.primary, R.color.mint
            )
            binding.tvTerbaik.text = terbaik?.let {
                getString(R.string.bulan_terbaik, it.first, Format.kg(it.second.toDouble()))
            } ?: getString(R.string.data_panen_belum_ada)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

/** Tab 2: frekuensi pemupukan, penyiraman, dan panen. */
class LaporanPerawatanFragment : Fragment() {

    private var _binding: FragmentLaporanPerawatanBinding? = null
    private val binding get() = _binding!!
    private val viewModel: LaporanViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLaporanPerawatanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        amatiLaporan(viewModel) { stats, bulan ->
            val seri = stats.frekuensiPerBulan(bulan)
            binding.chartAktivitas.setData(seri)
            binding.rowJumlah.removeAllViews()
            JenisAktivitas.entries.forEach { jenis ->
                binding.rowJumlah.addKebunStat(
                    seri.sumOf { it.second[jenis] ?: 0 }.toString(), jenis.label,
                    jenis.iconRes, jenis.colorRes, jenis.softColorRes
                )
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

/** Tab 3: peringkat blok berdasarkan hasil panen. */
class LaporanBlokFragment : Fragment() {

    private var _binding: FragmentLaporanBlokBinding? = null
    private val binding get() = _binding!!
    private val viewModel: LaporanViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLaporanBlokBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val adapter = LaporanBlokAdapter()
        binding.rvLaporanBlok.layoutManager = LinearLayoutManager(requireContext())
        binding.rvLaporanBlok.adapter = adapter

        amatiLaporan(viewModel) { stats, bulan ->
            val awal = YearMonth.now().minusMonths(bulan - 1L)
            val panen = stats.data.panen.filter { p ->
                Format.parse(p.tanggal)?.let { !YearMonth.from(it).isBefore(awal) } == true
            }
            val daftar = stats.data.blok
                .map { b -> LaporanBlok(b.nama, b.luasHa, panen.filter { it.blok == b.nama }.sumOf { it.jumlahKg }) }
                .sortedByDescending { it.panenKg }
            adapter.submit(daftar)
            binding.tvKosong.visibility = if (daftar.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

data class LaporanBlok(val nama: String, val luasHa: Double, val panenKg: Double)

/** [P11] RecyclerView Adapter peringkat blok. */
class LaporanBlokAdapter : RecyclerView.Adapter<LaporanBlokAdapter.LaporanBlokViewHolder>() {

    private var items: List<LaporanBlok> = emptyList()

    inner class LaporanBlokViewHolder(val binding: ItemLaporanBlokBinding) : RecyclerView.ViewHolder(binding.root)

    fun submit(list: List<LaporanBlok>) {
        items = list
        @Suppress("NotifyDataSetChanged")
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        LaporanBlokViewHolder(ItemLaporanBlokBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: LaporanBlokViewHolder, position: Int) {
        val item = items[position]
        val tertinggi = items.maxOf { it.panenKg }
        with(holder.binding) {
            tvPeringkat.text = (position + 1).toString()
            tvNamaBlok.text = item.nama
            tvPanenBlok.text = Format.kg(item.panenKg)
            val tonPerHa = if (item.luasHa > 0) item.panenKg / 1000 / item.luasHa else 0.0
            tvProduktivitas.text = root.context.getString(R.string.produktivitas_blok, Format.angka(tonPerHa))
            progressPanen.progress = if (tertinggi > 0) (item.panenKg / tertinggi * 100).toInt() else 0
        }
    }

    override fun getItemCount(): Int = items.size
}
