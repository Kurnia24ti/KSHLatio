@file:Suppress("PackageName")

package com.example.KSHLatio.akun

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.KSHLatio.app
import com.example.KSHLatio.util.FormHelper
import com.example.KSHLatio.util.ToastHelper
import com.example.KSHLatio.util.applySystemBarsPadding
import com.example.KSHLatio.util.initials
import com.example.KSHLatio.util.pasangToolbar
import com.example.ksh_latio.R
import com.example.ksh_latio.databinding.ActivityEditProfilBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

/** Ubah nama profil. Email dan peran hanya ditampilkan karena menentukan hak akses. */
class EditProfilActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditProfilBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityEditProfilBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.applySystemBarsPadding(includeBottom = true)
        Log.e("onCreate", "EditProfilActivity dibuat pertama kali")

        pasangToolbar(binding.toolbar, getString(R.string.edit_profil))

        val session = app.session
        binding.tvAvatar.text = session.nama.initials()
        binding.etEmail.setText(session.email)
        binding.etPeran.setText(if (session.isPemilik) R.string.role_pemilik_kebun else R.string.role_petani_kebun)
        if (savedInstanceState == null) binding.etNama.setText(session.nama)

        // Inisial avatar ikut berubah saat nama diketik
        binding.etNama.doAfterTextChanged { binding.tvAvatar.text = it?.toString().orEmpty().initials() }
        FormHelper.hapusErrorSaatDiisi(binding.tilNama)
        binding.btnSimpanProfil.setOnClickListener { simpan() }
    }

    private fun simpan() {
        val nama = binding.etNama.text?.toString().orEmpty().trim()
        if (nama.length < 3) {
            binding.tilNama.error = getString(R.string.err_nama)
            return
        }
        setLoading(true)
        lifecycleScope.launch {
            val hasil = app.authRepository.ubahNama(nama)
            setLoading(false)
            hasil.onSuccess {
                ToastHelper.showSuccess(this@EditProfilActivity, getString(R.string.profil_tersimpan))
                finish()
            }.onFailure { e ->
                Snackbar.make(binding.root, e.message.orEmpty(), Snackbar.LENGTH_LONG).show()
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.btnSimpanProfil.isEnabled = !loading
        binding.progressSimpan.visibility = if (loading) View.VISIBLE else View.GONE
    }

    override fun onStart() {
        super.onStart()
        Log.e("onStart", "onStart: EditProfilActivity terlihat di layar")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.e("onDestroy", "EditProfilActivity dihapus dari stack")
    }
}
