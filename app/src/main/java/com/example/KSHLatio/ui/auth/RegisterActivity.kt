@file:Suppress("PackageName")

package com.example.KSHLatio.ui.auth

import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.view.MenuItem
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.KSHLatio.app
import com.example.KSHLatio.data.SessionManager
import com.example.KSHLatio.util.applySystemBarsPadding
import com.example.ksh_latio.R
import com.example.ksh_latio.databinding.ActivityRegisterBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

/** Pendaftaran akun pemilik / petani. */
class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.applySystemBarsPadding(includeBottom = true)
        Log.e("onCreate", "RegisterActivity dibuat pertama kali")

        // [P5] Toolbar + tombol back
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = getString(R.string.register_now)
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        binding.btnDaftar.setOnClickListener { prosesDaftar() }
    }

    private fun prosesDaftar() {
        val nama = binding.etNama.text?.toString().orEmpty().trim()
        val email = binding.etEmail.text?.toString().orEmpty().trim()
        val password = binding.etPassword.text?.toString().orEmpty()
        val konfirmasi = binding.etKonfirmasi.text?.toString().orEmpty()
        val role = if (binding.chipGroupRole.checkedChipId == R.id.chipPemilik)
            SessionManager.ROLE_PEMILIK else SessionManager.ROLE_PETANI

        binding.tilNama.error = if (nama.length < 3) getString(R.string.err_nama) else null
        binding.tilEmail.error = when {
            email.isEmpty() -> getString(R.string.err_email_kosong)
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> getString(R.string.err_email_format)
            else -> null
        }
        binding.tilPassword.error = if (password.length < 6) getString(R.string.helper_password) else null
        binding.tilKonfirmasi.error = if (konfirmasi != password) getString(R.string.err_konfirmasi) else null
        if (listOf(binding.tilNama, binding.tilEmail, binding.tilPassword, binding.tilKonfirmasi).any { it.error != null }) return

        setLoading(true)
        lifecycleScope.launch {
            val result = app.authRepository.register(nama, email, password, role)
            setLoading(false)
            result.onSuccess { langsungAktif ->
                MaterialAlertDialogBuilder(this@RegisterActivity)
                    .setTitle(R.string.daftar_berhasil)
                    .setMessage(if (langsungAktif) R.string.daftar_berhasil_msg else R.string.daftar_konfirmasi_msg)
                    .setCancelable(false)
                    .setPositiveButton(R.string.ke_login) { _, _ -> finish() }
                    .show()
            }.onFailure { e ->
                MaterialAlertDialogBuilder(this@RegisterActivity)
                    .setTitle(R.string.daftar_gagal)
                    .setMessage(e.message)
                    .setPositiveButton(R.string.coba_lagi, null)
                    .show()
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.btnDaftar.isEnabled = !loading
        binding.progressDaftar.visibility = if (loading) View.VISIBLE else View.GONE
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressedDispatcher.onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onStart() {
        super.onStart()
        Log.e("onStart", "onStart: RegisterActivity terlihat di layar")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.e("onDestroy", "RegisterActivity dihapus dari stack")
    }
}
