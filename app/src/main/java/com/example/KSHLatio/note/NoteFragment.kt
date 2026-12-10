@file:Suppress("PackageName")

package com.example.KSHLatio.note

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.KSHLatio.data.AppDatabase
import com.example.KSHLatio.data.entity.NoteEntity
import com.example.KSHLatio.util.ToastHelper
import com.example.ksh_latio.R
import com.example.ksh_latio.databinding.FragmentNoteBinding
import kotlinx.coroutines.launch

/**
 * [P13] Catatan Kebun dengan Room Database: RecyclerView + FAB tambah + hapus.
 * Dipakai pemilik/petani untuk mencatat hal yang tidak masuk form (mis. temuan hama, rencana kerja).
 */
class NoteFragment : Fragment() {

    private var _binding: FragmentNoteBinding? = null
    private val binding get() = _binding!!

    /** Variabel database & Adapter **/
    private lateinit var adapter: NoteAdapter
    private lateinit var db: AppDatabase
    private val notes = mutableListOf<NoteEntity>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentNoteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.apply {
            title = getString(R.string.catatan_kebun)
            setDisplayHomeAsUpEnabled(true)
        }
        binding.toolbar.setNavigationOnClickListener { requireActivity().finish() }

        /** Inisialisasi AppDatabase & Adapter **/
        db = AppDatabase.getInstance(requireContext())
        adapter = NoteAdapter(notes, this)
        binding.rvNotes.layoutManager = LinearLayoutManager(requireContext())
        binding.rvNotes.adapter = adapter
        /** Garis pemisah antar item **/
        val dividerItemDecoration = DividerItemDecoration(context, DividerItemDecoration.VERTICAL)
        binding.rvNotes.addItemDecoration(dividerItemDecoration)

        binding.fabAddNote.setOnClickListener {
            startActivity(Intent(requireContext(), NoteFormActivity::class.java))
        }
    }

    private fun fetchNotes() {
        viewLifecycleOwner.lifecycleScope.launch {
            val data = db.noteDao().getAll() // pemanggilan query
            notes.clear()
            notes.addAll(data)
            @Suppress("NotifyDataSetChanged")
            adapter.notifyDataSetChanged()
            binding.tvKosong.visibility = if (notes.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    /** Dipanggil kembali setelah NoteFormActivity ditutup, sehingga data terbaru langsung tampil. */
    override fun onResume() {
        super.onResume()
        fetchNotes()
    }

    fun deleteNote(note: NoteEntity) {
        viewLifecycleOwner.lifecycleScope.launch {
            db.noteDao().delete(note) // Hapus Note
            ToastHelper.showInfo(requireContext(), getString(R.string.catatan_dihapus, note.title))
            fetchNotes()              // Fetch lagi data notes terbaru
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
