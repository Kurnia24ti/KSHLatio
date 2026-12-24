@file:Suppress("PackageName")

package com.example.KSHLatio.akun

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SimpleAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.example.KSHLatio.BaseActivity
import com.example.KSHLatio.app
import com.example.KSHLatio.data.api.SupabaseApiClient
import com.example.KSHLatio.home.LabPraktikumActivity
import com.example.KSHLatio.home.pertemuan_5.WebViewActivity
import com.example.KSHLatio.message.NotifikasiActivity
import com.example.KSHLatio.message.tutorial.TutorialMessageActivity
import com.example.KSHLatio.util.initials
import com.example.ksh_latio.R
import com.example.ksh_latio.databinding.FragmentAkunBinding
import com.example.ksh_latio.databinding.ViewAkunFooterBinding
import com.example.ksh_latio.databinding.ViewAkunHeaderBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/** Halaman Akun: profil, mode gelap, menu lainnya (ListView), dan logout. */
class AkunFragment : Fragment() {

    private var _binding: FragmentAkunBinding? = null
    private val binding get() = _binding!!
    private var header: ViewAkunHeaderBinding? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAkunBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val act = requireActivity() as AppCompatActivity
        act.setSupportActionBar(binding.toolbar)
        act.supportActionBar?.apply {
            setDisplayShowTitleEnabled(true)
            title = getString(R.string.nav_akun)
        }

        val session = requireContext().app.session
        val header = ViewAkunHeaderBinding.inflate(layoutInflater, binding.listViewItems, false)
        this.header = header
        header.tvEmail.text = session.email
        header.tvRole.text = getString(if (session.isPemilik) R.string.role_pemilik_kebun else R.string.role_petani_kebun)
        header.cardProfil.setOnClickListener { bukaEditProfil() }
        header.tvModeData.text = getString(
            if (SupabaseApiClient.isConfigured) R.string.mode_supabase else R.string.mode_lokal
        )

        // [P6] Simpan preferensi tema (gelap / terang) di SharedPreferences
        header.switchDarkMode.isChecked = session.isDarkMode
        header.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            session.isDarkMode = isChecked
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        val footer = ViewAkunFooterBinding.inflate(layoutInflater, binding.listViewItems, false)
        footer.btnLogout.setOnClickListener { (requireActivity() as? BaseActivity)?.confirmLogout() }

        binding.listViewItems.addHeaderView(header.root, null, false)
        binding.listViewItems.addFooterView(footer.root, null, false)

        // [P10] SimpleAdapter dengan android.R.layout.simple_list_item_2 (title + desc)
        val dataListWithDesc = listOf(
            mapOf("title" to getString(R.string.edit_profil), "desc" to getString(R.string.menu_edit_profil_desc)),
            mapOf("title" to getString(R.string.notifikasi), "desc" to getString(R.string.menu_notif_desc)),
            mapOf("title" to getString(R.string.panduan), "desc" to getString(R.string.menu_panduan_desc)),
            mapOf("title" to getString(R.string.akun_help), "desc" to getString(R.string.menu_bantuan_desc)),
            mapOf("title" to getString(R.string.lab_praktikum), "desc" to getString(R.string.menu_lab_desc)),
            mapOf("title" to getString(R.string.akun_about), "desc" to getString(R.string.menu_tentang_desc))
        )
        val adapter = SimpleAdapter(
            requireContext(),
            dataListWithDesc,
            android.R.layout.simple_list_item_2,
            arrayOf("title", "desc"),
            intArrayOf(android.R.id.text1, android.R.id.text2)
        )
        binding.listViewItems.adapter = adapter

        binding.listViewItems.setOnItemClickListener { parent, _, position, _ ->
            @Suppress("UNCHECKED_CAST")
            val selected = parent.getItemAtPosition(position) as? Map<String, String> ?: return@setOnItemClickListener
            when (selected["title"]) {
                getString(R.string.edit_profil) -> bukaEditProfil()
                getString(R.string.notifikasi) ->
                    startActivity(Intent(requireContext(), NotifikasiActivity::class.java))
                getString(R.string.panduan) ->
                    startActivity(Intent(requireContext(), TutorialMessageActivity::class.java))
                getString(R.string.akun_help) -> startActivity(
                    Intent(requireContext(), WebViewActivity::class.java)
                        .putExtra(WebViewActivity.EXTRA_URL, WebViewActivity.URL_BANTUAN)
                        .putExtra(WebViewActivity.EXTRA_TITLE, getString(R.string.akun_help))
                )
                getString(R.string.lab_praktikum) ->
                    startActivity(Intent(requireContext(), LabPraktikumActivity::class.java))
                getString(R.string.akun_about) -> tampilkanTentang()
            }
        }
    }

    private fun bukaEditProfil() = startActivity(Intent(requireContext(), EditProfilActivity::class.java))

    override fun onResume() {
        super.onResume()
        // Nama langsung diperbarui setelah kembali dari Edit Profil
        val nama = requireContext().app.session.nama
        header?.tvNama?.text = nama
        header?.tvAvatar?.text = nama.initials()
    }

    private fun tampilkanTentang() {
        MaterialAlertDialogBuilder(requireContext())
            .setIcon(R.drawable.ic_eco)
            .setTitle(R.string.brand_name)
            .setMessage(R.string.tentang_isi)
            .setPositiveButton(R.string.ok, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        header = null
        _binding = null
    }
}
