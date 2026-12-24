@file:Suppress("PackageName")

package com.example.KSHLatio.laporan

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.KSHLatio.util.applySystemBarsPadding
import com.example.KSHLatio.util.pasangToolbar
import com.example.ksh_latio.R
import com.example.ksh_latio.databinding.ActivityLaporanBinding
import com.google.android.material.tabs.TabLayoutMediator

/** Laporan kebun: tiga tab [P11] TabLayout + ViewPager2 dengan satu ViewModel bersama. */
class LaporanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLaporanBinding
    private val viewModel: LaporanViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLaporanBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.applySystemBarsPadding(includeBottom = true)
        Log.e("onCreate", "LaporanActivity dibuat pertama kali")

        pasangToolbar(binding.toolbar, getString(R.string.laporan_kebun))

        val judulTab = listOf(R.string.jenis_panen, R.string.tab_perawatan, R.string.tab_per_blok)
        val ikonTab = listOf(R.drawable.ic_inventory, R.drawable.ic_eco, R.drawable.ic_map)
        binding.viewPager.adapter = LaporanTabsAdapter(this)
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.setText(judulTab[position])
            tab.setIcon(ikonTab[position])
        }.attach()

        // [P10] ChipGroup untuk memilih periode
        binding.chipGroupPeriode.setOnCheckedStateChangeListener { _, checkedIds ->
            when (checkedIds.firstOrNull()) {
                R.id.chip3Bulan -> viewModel.pilihPeriode(3)
                R.id.chip6Bulan -> viewModel.pilihPeriode(6)
                R.id.chip12Bulan -> viewModel.pilihPeriode(12)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.muat()
        Log.e("onStart", "onStart: LaporanActivity terlihat di layar")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.e("onDestroy", "LaporanActivity dihapus dari stack")
    }
}

class LaporanTabsAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {
    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment = when (position) {
        0 -> LaporanPanenFragment()
        1 -> LaporanPerawatanFragment()
        else -> LaporanBlokFragment()
    }
}
