@file:Suppress("PackageName")

package com.example.KSHLatio.ui.auth

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.KSHLatio.BaseActivity
import com.example.KSHLatio.app
import com.example.KSHLatio.data.SessionManager
import com.example.KSHLatio.data.api.SupabaseApiClient
import com.example.KSHLatio.util.ToastHelper
import com.example.KSHLatio.util.applySystemBarsPadding
import com.example.ksh_latio.R
import com.example.ksh_latio.databinding.ActivityLoginBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

/**
 * KF101 / UC01 Login.
 * Pengguna memilih hak akses (Pemilik / Petani), memasukkan email & password,
 * lalu diarahkan ke dashboard sesuai perannya.
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private var selectedRole = SessionManager.ROLE_PEMILIK

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.applySystemBarsPadding(includeBottom = true)
        Log.e("onCreate", "LoginActivity dibuat pertama kali")

        pilihPeran(SessionManager.ROLE_PEMILIK)
        binding.btnPemilik.setOnClickListener { pilihPeran(SessionManager.ROLE_PEMILIK) }
        binding.btnPetani.setOnClickListener { pilihPeran(SessionManager.ROLE_PETANI) }

        // "Ingat saya": isi otomatis email terakhir
        app.session.rememberedEmail?.let {
            binding.etEmail.setText(it)
            binding.cbIngat.isChecked = true
        }

        if (!SupabaseApiClient.isConfigured) {
            binding.tvModeInfo.visibility = View.VISIBLE
            binding.tvModeInfo.text = getString(R.string.login_mode_lokal)
            // Mode demo: ketuk kotak info untuk mengisi akun demo sesuai hak akses yang dipilih
            binding.tvModeInfo.setOnClickListener {
                val pemilik = selectedRole == SessionManager.ROLE_PEMILIK
                binding.etEmail.setText(if (pemilik) "pemilik@sawitmon.id" else "petani@sawitmon.id")
                binding.etPassword.setText(if (pemilik) "pemilik123" else "petani123")
            }
        }

        binding.btnLogin.setOnClickListener { prosesLogin() }
        binding.etPassword.setOnEditorActionListener { _, _, _ -> prosesLogin(); true }

        binding.tvDaftar.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
        binding.tvLupa.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.forgot_password)
                .setMessage(R.string.lupa_password_info)
                .setPositiveButton(R.string.ok, null)
                .show()
        }
    }

    private fun pilihPeran(role: String) {
        selectedRole = role
        binding.btnPemilik.isSelected = role == SessionManager.ROLE_PEMILIK
        binding.btnPetani.isSelected = role == SessionManager.ROLE_PETANI
    }

    private fun prosesLogin() {
        val email = binding.etEmail.text?.toString().orEmpty().trim()
        val password = binding.etPassword.text?.toString().orEmpty()

        // Validasi per field
        binding.tilEmail.error = when {
            email.isEmpty() -> getString(R.string.err_email_kosong)
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> getString(R.string.err_email_format)
            else -> null
        }
        binding.tilPassword.error = if (password.isEmpty()) getString(R.string.err_password_kosong) else null
        if (binding.tilEmail.error != null || binding.tilPassword.error != null) return

        setLoading(true)
        lifecycleScope.launch {
            val result = app.authRepository.login(email, password, selectedRole)
            setLoading(false)
            result.onSuccess {
                app.session.rememberedEmail = if (binding.cbIngat.isChecked) email else null
                ToastHelper.showSuccess(this@LoginActivity, getString(R.string.login_berhasil, app.session.nama))
                // Bersihkan stack agar tombol Back tidak kembali ke halaman login
                startActivity(
                    Intent(this@LoginActivity, BaseActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                )
                finish()
            }.onFailure { e ->
                MaterialAlertDialogBuilder(this@LoginActivity)
                    .setTitle(R.string.login_gagal)
                    .setMessage(e.message)
                    .setPositiveButton(R.string.coba_lagi, null)
                    .show()
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.btnLogin.isEnabled = !loading
        binding.progressLogin.visibility = if (loading) View.VISIBLE else View.GONE
    }

    override fun onStart() {
        super.onStart()
        Log.e("onStart", "onStart: LoginActivity terlihat di layar")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.e("onDestroy", "LoginActivity dihapus dari stack")
    }
}
