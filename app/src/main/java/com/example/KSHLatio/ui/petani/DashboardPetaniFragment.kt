@file:Suppress("PackageName")

package com.example.KSHLatio.ui.petani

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
import com.example.KSHLatio.data.model.AktivitasItem
import com.example.KSHLatio.data.model.JenisAktivitas
import com.example.KSHLatio.data.repository.SawitRepository
import com.example.KSHLatio.message.NotifikasiActivity
import com.example.KSHLatio.util.Format
import com.example.KSHLatio.util.addAktivitas
import com.example.KSHLatio.util.addKebunStat
import com.example.KSHLatio.util.initials
import com.example.ksh_latio.R
import com.example.ksh_latio.databinding.FragmentDashboardPetaniBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import java.time.YearMonth

/** Dashboard Petani: akses cepat ke form input (KF103-KF105) dan riwayat input milik sendiri. */
class DashboardPetaniFragment : Fragment() {

    private var _binding: FragmentDashboardPetaniBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDashboardPetaniBinding.inflate(inflater, container, false)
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
            startActivity(Intent(requireContext(), NotifikasiActivity::class.java))
        }
        binding.tvWelcome.text = getString(R.string.kbn_welcome, session.nama)

        binding.btnFormPemupukan.setOnClickListener {
            startActivity(Intent(requireContext(), FormPemupukanActivity::class.java))
        }
        binding.btnFormPenyiraman.setOnClickListener {
            startActivity(Intent(requireContext(), FormPenyiramanActivity::class.java))
        }
        binding.btnFormPanen.setOnClickListener {
            startActivity(Intent(requireContext(), FormPanenActivity::class.java))
        }
        binding.tvLihatSemua.setOnClickListener {
            (requireActivity() as? BaseActivity)?.selectTab(R.id.aktivitas)
        }
        binding.swipeRefresh.setColorSchemeResources(R.color.primary)
        binding.swipeRefresh.setOnRefreshListener { muatData() }
    }

    override fun onResume() {
        super.onResume()
        muatData() // data baru langsung tampil setelah form ditutup
    }

    private fun muatData() {
        viewLifecycleOwner.lifecycleScope.launch {
            val repo = requireContext().app.sawitRepository
            tampilkan(SawitRepository.toAktivitas(repo.loadAll()))
            if (SupabaseApiClient.isConfigured) {
                repo.refresh().onFailure { e ->
                    Snackbar.make(binding.root, e.message.orEmpty(), Snackbar.LENGTH_LONG).show()
                }
                tampilkan(SawitRepository.toAktivitas(repo.loadAll()))
            }
            binding.swipeRefresh.isRefreshing = false
        }
    }

    private fun tampilkan(semua: List<AktivitasItem>) {
        val userId = requireContext().app.session.userId
        val milikSaya = semua.filter { it.userId == userId }
        val bulanIni = YearMonth.now()
        val bulanan = milikSaya.filter { Format.parse(it.tanggal)?.let { d -> YearMonth.from(d) } == bulanIni }

        binding.tvStatus.text = milikSaya.firstOrNull()
            ?.let { getString(R.string.status_input_terakhir, Format.relatif(it.tanggal).lowercase()) }
            ?: getString(R.string.status_belum_input)

        binding.rowRingkasan.removeAllViews()
        binding.rowRingkasan.addKebunStat(
            bulanan.size.toString(), getString(R.string.input_bulan_ini),
            R.drawable.ic_assignment, R.color.primary, R.color.mint
        )
        binding.rowRingkasan.addKebunStat(
            Format.kg(bulanan.filter { it.jenis == JenisAktivitas.PANEN }.sumOf { it.nilaiKg }),
            getString(R.string.panen_bulan_ini),
            R.drawable.ic_inventory, R.color.amber, R.color.amber_soft
        )

        val terbaru = milikSaya.take(5)
        binding.tvKosong.visibility = if (terbaru.isEmpty()) View.VISIBLE else View.GONE
        binding.llAktivitas.removeAllViews()
        terbaru.forEachIndexed { i, item ->
            binding.llAktivitas.addAktivitas(item, showDivider = i != terbaru.lastIndex) {
                DetailAktivitasSheet.show(childFragmentManager, item)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
