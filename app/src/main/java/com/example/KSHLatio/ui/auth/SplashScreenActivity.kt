@file:Suppress("PackageName")

package com.example.KSHLatio.ui.auth

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.KSHLatio.BaseActivity
import com.example.KSHLatio.app
import com.example.KSHLatio.util.applySystemBarsPadding
import com.example.ksh_latio.databinding.ActivitySplashScreenBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * [P6] Splash Screen: tampil 2 detik lalu mengecek isLogin di SharedPreferences.
 * isLogin true -> BaseActivity, false -> LandingActivity.
 */
@SuppressLint("CustomSplashScreen")
class SplashScreenActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashScreenBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySplashScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.splashMain.applySystemBarsPadding(includeBottom = true)
        Log.e("onCreate", "SplashScreenActivity dibuat pertama kali")

        lifecycleScope.launch {
            delay(2000) // simulasi pengambilan data selama 2 detik
            val tujuan = if (app.session.isLogin) BaseActivity::class.java else LandingActivity::class.java
            startActivity(Intent(this@SplashScreenActivity, tujuan))
            finish()
        }
    }

    override fun onStart() {
        super.onStart()
        Log.e("onStart", "onStart: SplashScreenActivity terlihat di layar")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.e("onDestroy", "SplashScreenActivity dihapus dari stack")
    }
}
