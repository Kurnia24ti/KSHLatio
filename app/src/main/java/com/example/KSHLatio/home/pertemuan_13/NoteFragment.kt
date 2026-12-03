@file:Suppress("PackageName")

package com.example.KSHLatio.home.pertemuan_13

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ksh_latio.databinding.FragmentNoteBinding
import com.example.KSHLatio.data.local.AppDatabase
import com.example.KSHLatio.data.local.entity.NoteEntity
import com.example.KSHLatio.util.ToastHelper

class NoteFragment : Fragment() {

    private var _binding: FragmentNoteBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: AppDatabase
    private lateinit var adapter: NoteAdapter
    private val notes = mutableListOf<NoteEntity>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNoteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        db = AppDatabase.getInstance(requireContext())
        adapter = NoteAdapter(notes) { note ->
            deleteNote(note)
        }

        binding.rvNotes.layoutManager = LinearLayoutManager(requireContext())
        binding.rvNotes.adapter = adapter
        binding.rvNotes.addItemDecoration(
            DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL)
        )

        binding.fabAddNote.setOnClickListener {
            startActivity(Intent(requireContext(), NoteFormActivity::class.java))
        }

        fetchNotes()
    }

    override fun onResume() {
        super.onResume()
        fetchNotes()
    }

    private fun fetchNotes() {
        val data = db.noteDao().getAll()
        notes.clear()
        notes.addAll(data)
        adapter.notifyDataSetChanged()
    }

    private fun deleteNote(note: NoteEntity) {
        db.noteDao().delete(note)
        ToastHelper.showInfo(requireContext(), "Catatan ${note.title} dihapus!")
        fetchNotes()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}