@file:Suppress("PackageName")

package com.example.KSHLatio.ui.auth

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import com.example.KSHLatio.home.pertemuan_5.WebViewActivity
import com.example.KSHLatio.util.applySystemBarsPadding
import com.example.ksh_latio.R
import com.example.ksh_latio.databinding.ActivityLandingBinding

/** Halaman sambutan sebelum login (mockup landing page). */
class LandingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLandingBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLandingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.applySystemBarsPadding(includeBottom = true)
        Log.e("onCreate", "LandingActivity dibuat pertama kali")

        binding.btnMulaiSekarang.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }

        binding.tvJelajahi.setOnClickListener { bukaBantuan() }

        binding.btnMenu.setOnClickListener { anchor ->
            PopupMenu(this, anchor).apply {
                menuInflater.inflate(R.menu.landing_menu, menu)
                setOnMenuItemClickListener { item ->
                    when (item.itemId) {
                        R.id.action_masuk -> startActivity(Intent(this@LandingActivity, LoginActivity::class.java))
                        R.id.action_daftar -> startActivity(Intent(this@LandingActivity, RegisterActivity::class.java))
                        R.id.action_bantuan -> bukaBantuan()
                    }
                    true
                }
            }.show()
        }
    }

    private fun bukaBantuan() {
        startActivity(
            Intent(this, WebViewActivity::class.java)
                .putExtra(WebViewActivity.EXTRA_URL, WebViewActivity.URL_BANTUAN)
                .putExtra(WebViewActivity.EXTRA_TITLE, getString(R.string.akun_help))
        )
    }

    override fun onStart() {
        super.onStart()
        Log.e("onStart", "onStart: LandingActivity terlihat di layar")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.e("onDestroy", "LandingActivity dihapus dari stack")
    }
}
