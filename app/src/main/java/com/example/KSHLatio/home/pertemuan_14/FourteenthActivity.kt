@file:Suppress("PackageName")

package com.example.KSHLatio.home.pertemuan_14

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.ksh_latio.databinding.ActivityFourteenthBinding
import com.google.android.material.tabs.TabLayoutMediator

class FourteenthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFourteenthBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFourteenthBinding.inflate(layoutInflater)
        setContentView(binding.root)
        Log.e("onCreate", "FourteenthActivity dibuat pertama kali")

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Pertemuan 14"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        val tabsAdapter = FourteenthTabsAdapter(this)
        binding.viewPager.adapter = tabsAdapter

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            when (position) {
                0 -> tab.text = "Capture"
                1 -> tab.text = "QR Code"
                2 -> tab.text = "Scan QR"
            }
        }.attach()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    override fun onStart() {
        super.onStart()
        Log.e("onStart", "onStart: FourteenthActivity terlihat di layar")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.e("onDestroy", "FourteenthActivity dihapus dari stack")
    }
}