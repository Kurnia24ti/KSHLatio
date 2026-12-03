@file:Suppress("PackageName")

package com.example.KSHLatio.ui.petani

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ksh_latio.databinding.FragmentDashboardPetaniBinding
import com.example.KSHLatio.adapter.PanenAdapter
import com.example.KSHLatio.data.local.DatabaseHelper
import com.example.KSHLatio.data.local.SessionManager
import com.example.KSHLatio.util.ToastHelper

class DashboardPetaniFragment : Fragment() {

    private var _binding: FragmentDashboardPetaniBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var session: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardPetaniBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val act = requireActivity() as AppCompatActivity
        act.setSupportActionBar(binding.toolbar)
        act.supportActionBar?.setDisplayShowTitleEnabled(false)

        dbHelper = DatabaseHelper(requireContext())
        session = SessionManager(requireContext())

        val nama = session.username ?: "Petani"
        binding.tvGreeting.text = "Selamat Datang, $nama!"
        binding.tvAvatar.text = nama.take(2).uppercase()

        binding.btnFormPemupukan.setOnClickListener {
            startActivity(Intent(requireContext(), FormPemupukanActivity::class.java))
        }

        binding.btnFormPenyiraman.setOnClickListener {
            startActivity(Intent(requireContext(), FormPenyiramanActivity::class.java))
        }

        binding.btnFormPanen.setOnClickListener {
            startActivity(Intent(requireContext(), FormPanenActivity::class.java))
        }

        loadAktivitasData()
    }

    override fun onResume() {
        super.onResume()
        loadAktivitasData()
    }

    private fun loadAktivitasData() {
        val list = dbHelper.getAllAktivitas()
        binding.rvAktivitasPetani.layoutManager = LinearLayoutManager(requireContext())
        binding.rvAktivitasPetani.adapter = PanenAdapter(list) { item ->
            ToastHelper.showInfo(requireContext(), "Aktivitas dipilih: ${item.title}")
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}