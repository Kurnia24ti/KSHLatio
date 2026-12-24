@file:Suppress("PackageName")

package com.example.KSHLatio.kebun

import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.KSHLatio.BaseActivity
import com.example.KSHLatio.app
import com.example.KSHLatio.data.api.SupabaseApiClient
import com.example.KSHLatio.data.entity.BlokKebunEntity
import com.example.KSHLatio.data.repository.SawitRepository
import com.example.KSHLatio.galeri.GaleriKebunActivity
import com.example.KSHLatio.laporan.LaporanActivity
import com.example.KSHLatio.message.NotifikasiActivity
import com.example.KSHLatio.note.NoteActivity
import com.example.KSHLatio.qr.ScanBlokActivity
import com.example.KSHLatio.util.Format
import com.example.KSHLatio.util.ToastHelper
import com.example.KSHLatio.util.addKebunStat
import com.example.KSHLatio.util.initials
import com.example.ksh_latio.R
import com.example.ksh_latio.databinding.DialogFormBlokBinding
import com.example.ksh_latio.databinding.FragmentKebunBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Data Kebun: luas lahan, jumlah pohon, daftar blok (dikelola pemilik), dan Catatan Kebun. */
class KebunFragment : Fragment() {

    private var _binding: FragmentKebunBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: BlokAdapter

    private val isPemilik get() = requireContext().app.session.isPemilik

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentKebunBinding.inflate(inflater, container, false)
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

        adapter = BlokAdapter(
            bisaKelola = isPemilik,
            onKelola = { blok -> kelolaBlok(blok) },
            onBuka = { blok ->
                startActivity(
                    Intent(requireContext(), DetailBlokActivity::class.java)
                        .putExtra(DetailBlokActivity.EXTRA_BLOK, blok.nama)
                )
            }
        )
        binding.rvBlok.layoutManager = LinearLayoutManager(requireContext())
        binding.rvBlok.adapter = adapter

        binding.btnTambahBlok.visibility = if (isPemilik) View.VISIBLE else View.GONE
        binding.btnTambahBlok.setOnClickListener { formBlok(null) }
        binding.cardCatatan.setOnClickListener {
            startActivity(Intent(requireContext(), NoteActivity::class.java))
        }

        binding.btnGaleri.setOnClickListener {
            startActivity(Intent(requireContext(), GaleriKebunActivity::class.java))
        }
        binding.btnScanBlok.setOnClickListener {
            startActivity(Intent(requireContext(), ScanBlokActivity::class.java))
        }
        // Laporan kinerja kebun hanya untuk pemilik, sama seperti dashboard
        binding.btnLaporan.visibility = if (isPemilik) View.VISIBLE else View.GONE
        binding.btnLaporan.setOnClickListener {
            startActivity(Intent(requireContext(), LaporanActivity::class.java))
        }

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
                    Snackbar.make(binding.root, e.message.orEmpty(), Snackbar.LENGTH_LONG).show()
                }
                tampilkan(repo)
            }
            binding.swipeRefresh.isRefreshing = false
        }
    }

    private suspend fun tampilkan(repo: SawitRepository) {
        val data = repo.loadAll()
        val aktivitas = SawitRepository.toAktivitas(data)
        val batas = LocalDate.now().minusMonths(12)

        binding.rowKebun.removeAllViews()
        binding.rowKebun.addKebunStat(
            Format.ha(data.blok.sumOf { it.luasHa }), getString(R.string.luas_kebun),
            R.drawable.ic_map, R.color.primary, R.color.mint
        )
        binding.rowKebun.addKebunStat(
            data.blok.sumOf { it.jumlahPohon }.toString(), getString(R.string.pohon_produktif),
            R.drawable.ic_eco, R.color.amber, R.color.amber_soft
        )

        val ringkas = data.blok.map { b ->
            val panen = data.panen.filter { it.blok == b.nama && Format.parse(it.tanggal)?.isAfter(batas) == true }
                .sumOf { it.jumlahKg }
            val terakhir = aktivitas.firstOrNull { it.blok == b.nama }
                ?.let { "${it.jenis.label} · ${Format.relatif(it.tanggal)}" }
            BlokRingkas(b, panen, terakhir)
        }
        adapter.submit(ringkas)
        binding.tvKosongBlok.visibility = if (ringkas.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun kelolaBlok(blok: BlokKebunEntity) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(blok.nama)
            .setItems(arrayOf(getString(R.string.ubah_blok), getString(R.string.hapus_blok))) { _, which ->
                if (which == 0) formBlok(blok) else hapusBlok(blok)
            }
            .show()
    }

    /** Tambah (blok == null) atau ubah data blok. */
    private fun formBlok(blok: BlokKebunEntity?) {
        val form = DialogFormBlokBinding.inflate(layoutInflater)
        blok?.let {
            form.etNamaBlok.setText(it.nama)
            form.etLuas.setText(Format.angka(it.luasHa).replace(".", "").replace(",", "."))
            form.etPohon.setText(it.jumlahPohon.toString())
        }
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (blok == null) R.string.tambah_blok else R.string.ubah_blok)
            .setView(form.root)
            .setPositiveButton(R.string.btn_simpan, null)
            .setNegativeButton(R.string.batal, null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                val nama = form.etNamaBlok.text?.toString().orEmpty().trim()
                val luas = form.etLuas.text?.toString().orEmpty().replace(",", ".").toDoubleOrNull()
                val pohon = form.etPohon.text?.toString().orEmpty().toIntOrNull()
                form.tilNamaBlok.error = if (nama.isEmpty()) getString(R.string.err_nama_blok) else null
                form.tilLuas.error = if (luas == null || luas <= 0) getString(R.string.err_luas) else null
                form.tilPohon.error = if (pohon == null || pohon < 0) getString(R.string.err_pohon) else null
                if (form.tilNamaBlok.error != null || form.tilLuas.error != null || form.tilPohon.error != null) {
                    return@setOnClickListener
                }
                viewLifecycleOwner.lifecycleScope.launch {
                    requireContext().app.sawitRepository.saveBlok(blok?.id, nama, luas!!, pohon!!)
                        .onSuccess {
                            dialog.dismiss()
                            ToastHelper.showSuccess(requireContext(), getString(R.string.data_tersimpan))
                            muatData()
                        }
                        .onFailure { e -> ToastHelper.showError(requireContext(), e.message.orEmpty()) }
                }
            }
        }
        dialog.show()
    }

    private fun hapusBlok(blok: BlokKebunEntity) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.hapus_blok)
            .setMessage(getString(R.string.hapus_blok_msg, blok.nama))
            .setPositiveButton(R.string.hapus) { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    requireContext().app.sawitRepository.deleteBlok(blok)
                        .onSuccess { muatData() }
                        .onFailure { e -> ToastHelper.showError(requireContext(), e.message.orEmpty()) }
                }
            }
            .setNegativeButton(R.string.batal, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
