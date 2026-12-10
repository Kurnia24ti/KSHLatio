@file:Suppress("PackageName")

package com.example.KSHLatio.message

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.KSHLatio.app
import com.example.KSHLatio.data.repository.SawitRepository
import com.example.KSHLatio.message.tutorial.TutorialMessageActivity
import com.example.KSHLatio.util.Format
import com.example.ksh_latio.R
import com.example.ksh_latio.databinding.FragmentMessageBinding
import kotlinx.coroutines.launch

/**
 * [P10] Pusat Notifikasi: daftar aktivitas perawatan terbaru (dari data asli kebun)
 * ditampilkan dengan ListView + Custom Adapter + Glide.
 * Pemilik melihat semua laporan petani, petani melihat catatan miliknya.
 */
class MessageFragment : Fragment() {

    private var _binding: FragmentMessageBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        @Suppress("DEPRECATION")
        setHasOptionsMenu(true) // [P11] option menu di Fragment
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMessageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.apply {
            title = getString(R.string.notifikasi)
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            val session = requireContext().app.session
            val semua = SawitRepository.toAktivitas(requireContext().app.sawitRepository.loadAll())
            val daftar = (if (session.isPemilik) semua else semua.filter { it.userId == session.userId })
                .sortedByDescending { it.createdAt }
                .take(30)
                .map { item ->
                    MessageModel(
                        senderName = item.petani,
                        messageText = "Mencatat ${item.judul.replaceFirstChar { it.lowercase() }} — ${item.detail}",
                        avatarUrl = avatarUrl(item.petani),
                        waktu = Format.relatif(item.tanggal)
                    )
                }
            val messageList = if (daftar.isEmpty()) emptyList() else listOf(
                MessageModel(
                    getString(R.string.brand_name),
                    getString(R.string.notif_selamat_datang, session.nama),
                    avatarUrl("SawitMON")
                )
            ) + daftar

            binding.tvKosong.visibility = if (daftar.isEmpty()) View.VISIBLE else View.GONE
            val adapter = MessageAdapter(requireContext(), messageList)
            binding.listMessageItems.adapter = adapter
        }
    }

    /** Avatar inisial nama dari layanan ui-avatars (dimuat dengan Glide). */
    private fun avatarUrl(nama: String) =
        "https://ui-avatars.com/api/?background=16A34A&color=fff&bold=true&name=" + Uri.encode(nama)

    @Deprecated("Deprecated in Java")
    @Suppress("DEPRECATION")
    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.message_toolbar_menu, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }

    @Deprecated("Deprecated in Java")
    @Suppress("DEPRECATION")
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                requireActivity().onBackPressedDispatcher.onBackPressed()
                true
            }
            R.id.action_tutorial -> {
                startActivity(Intent(requireContext(), TutorialMessageActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
