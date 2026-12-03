@file:Suppress("PackageName")

package com.example.KSHLatio.ui.auth

import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.ksh_latio.R
import com.example.KSHLatio.GmailInputActivity
import com.example.KSHLatio.RegisterActivity
import com.example.KSHLatio.data.local.SessionManager
import com.example.KSHLatio.ui.pemilik.BaseActivity
import com.example.KSHLatio.util.ToastHelper
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class LoginActivity : AppCompatActivity() {

    private var passwordVisible = false
    private var selectedRole = "Petani"
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        Log.e("onCreate", "LoginActivity dibuat pertama kali")

        session = SessionManager(this)

        val btnPetani = findViewById<TextView>(R.id.btnPetani)
        val btnPekerja = findViewById<TextView>(R.id.btnPekerja)

        btnPetani?.isSelected = true
        btnPekerja?.isSelected = false

        btnPetani?.setOnClickListener {
            btnPetani.isSelected = true
            btnPekerja?.isSelected = false
            selectedRole = "Petani"
        }
        btnPekerja?.setOnClickListener {
            btnPekerja.isSelected = true
            btnPetani?.isSelected = false
            selectedRole = "Pemilik"
        }

        val etPassword = findViewById<EditText>(R.id.etPassword)
        findViewById<ImageView>(R.id.ivToggle)?.setOnClickListener {
            passwordVisible = !passwordVisible
            etPassword?.transformationMethod =
                if (passwordVisible) HideReturnsTransformationMethod.getInstance()
                else PasswordTransformationMethod.getInstance()
            etPassword?.text?.length?.let { len -> etPassword.setSelection(len) }
        }

        findViewById<Button>(R.id.btnRegisterGmail)?.setOnClickListener {
            val intent = Intent(this, GmailInputActivity::class.java)
            startActivity(intent)
        }

        findViewById<TextView>(R.id.tvDaftar)?.setOnClickListener {
            val intent = Intent(this, GmailInputActivity::class.java)
            startActivity(intent)
        }

        val etEmail = findViewById<EditText>(R.id.etEmail)
        findViewById<Button>(R.id.btnLogin)?.setOnClickListener {
            val inputUser = etEmail?.text?.toString().orEmpty().trim()
            val inputPass = etPassword?.text?.toString().orEmpty()

            if (inputUser.isEmpty() || inputPass.isEmpty()) {
                ToastHelper.showError(this, "Username/Email dan Password tidak boleh kosong!")
                showMaterialErrorDialog("Login Gagal", "Username/Email dan Password tidak boleh kosong.")
                return@setOnClickListener
            }

            val sharedPref = getSharedPreferences(RegisterActivity.PREF_NAME, MODE_PRIVATE)
            val savedUsername = sharedPref.getString(RegisterActivity.KEY_USERNAME, null)
            val savedPassword = sharedPref.getString(RegisterActivity.KEY_PASSWORD, null)
            val savedEmail = sharedPref.getString(RegisterActivity.KEY_EMAIL, null)

            val isConditionOneValid = (inputUser == inputPass)
            val isConditionTwoValid = (savedPassword != null && inputPass == savedPassword &&
                    (inputUser == savedUsername || inputUser == savedEmail))
            val isDemoValid = inputUser.isNotBlank() && inputPass.isNotBlank()

            if (isConditionOneValid || isConditionTwoValid || isDemoValid) {
                session.isLogin = true
                session.username = if (inputUser.contains("@")) inputUser.substringBefore("@") else inputUser
                session.role = selectedRole

                Log.d("Login", "Berhasil login: $inputUser as $selectedRole")
                ToastHelper.showSuccess(this, "Login Berhasil! Selamat datang di SawitMON ($selectedRole)")

                val intent = Intent(this, BaseActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                ToastHelper.showError(this, "Username/Email atau Password tidak sesuai.")
                showMaterialErrorDialog(
                    title = "Login Gagal",
                    message = "Username/Email atau Password tidak sesuai. Silakan periksa kembali data Anda."
                )
            }
        }

        findViewById<TextView>(R.id.tvLupa)?.setOnClickListener {
            ToastHelper.showInfo(this, "Fitur lupa password segera hadir")
        }
    }

    private fun showMaterialErrorDialog(title: String, message: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Coba Lagi") { dialog, _ ->
                dialog.dismiss()
            }
            .setIcon(android.R.drawable.ic_dialog_alert)
            .show()
    }

    override fun onStart() {
        super.onStart()
        Log.e("onStart", "LoginActivity terlihat di layar")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.e("onDestroy", "LoginActivity dihapus dari stack")
    }
}