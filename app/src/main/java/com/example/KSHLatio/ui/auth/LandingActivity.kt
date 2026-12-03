@file:Suppress("PackageName")

package com.example.KSHLatio.ui.auth

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.ksh_latio.databinding.ActivityLandingBinding
import com.example.KSHLatio.ProfileActivity
import com.example.KSHLatio.WebActivity
import com.example.KSHLatio.data.local.SessionManager

class LandingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLandingBinding
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLandingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        Log.e("onCreate", "LandingActivity dibuat pertama kali")

        session = SessionManager(this)

        binding.btnMulaiSekarang.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }

        binding.tvSubjudul.setOnClickListener {
            val intent = Intent(this, WebActivity::class.java)
            intent.putExtra("URL", "https://merdeka.com")
            intent.putExtra("TITLE", "Platform SawitMON Digital")
            startActivity(intent)
        }

        binding.btnMenuProfil.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        binding.btnLogout.setOnClickListener {
            session.clearSession()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    override fun onStart() {
        super.onStart()
        Log.e("onStart", "LandingActivity terlihat di layar")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.e("onDestroy", "LandingActivity dihapus dari stack")
    }
}