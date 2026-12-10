@file:Suppress("PackageName")

package com.example.KSHLatio

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.util.Log
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.core.widget.TextViewCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.KSHLatio.akun.AkunFragment
import com.example.KSHLatio.aktivitas.AktivitasFragment
import com.example.KSHLatio.home.HomeFragment
import com.example.KSHLatio.kebun.KebunFragment
import com.example.KSHLatio.ui.auth.LoginActivity
import com.example.KSHLatio.ui.petani.DashboardPetaniFragment
import com.example.KSHLatio.util.applySystemBarsPadding
import com.example.ksh_latio.R
import com.example.ksh_latio.databinding.ActivityBaseBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

/**
 * [P7] Activity utama: FrameLayout (fragment_container) + BottomNavigationView.
 * Menu: Dashboard · Kebun · Aktivitas · Akun. Isi Dashboard dibedakan per peran (KnF08).
 */
class BaseActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBaseBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Jika sesi sudah berakhir, wajib login ulang (US-02)
        if (!app.session.isLogin) {
            keLogin()
            return
        }
        enableEdgeToEdge()
        binding = ActivityBaseBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.applySystemBarsPadding()
        Log.e("onCreate", "BaseActivity dibuat pertama kali")

        binding.tvPortal.text = getString(
            if (app.session.isPemilik) R.string.drawer_portal_pemilik else R.string.drawer_portal
        )

        if (savedInstanceState == null) {
            replaceFragment(dashboardFragment())
            highlightDrawer(R.id.home)
        }

        binding.bottomNavView.setOnItemSelectedListener {
            highlightDrawer(it.itemId)
            when (it.itemId) {
                R.id.home -> { replaceFragment(dashboardFragment()); true }
                R.id.kebun -> { replaceFragment(KebunFragment()); true }
                R.id.aktivitas -> { replaceFragment(AktivitasFragment()); true }
                R.id.akun -> { replaceFragment(AkunFragment()); true }
                else -> false
            }
        }
        // Klik ulang menu yang sama tidak membuat fragment baru
        binding.bottomNavView.setOnItemReselectedListener { }

        binding.tvMenuDashboard.setOnClickListener { selectTab(R.id.home) }
        binding.tvMenuKebun.setOnClickListener { selectTab(R.id.kebun) }
        binding.tvMenuRiwayat.setOnClickListener { selectTab(R.id.aktivitas) }
        binding.tvMenuProfil.setOnClickListener { selectTab(R.id.akun) }
        binding.ivCloseDrawer.setOnClickListener { binding.drawerLayout.closeDrawer(GravityCompat.START) }
        binding.btnLogoutDrawer.setOnClickListener {
            binding.drawerLayout.closeDrawer(GravityCompat.START)
            confirmLogout()
        }

        onBackPressedDispatcher.addCallback(this) {
            when {
                binding.drawerLayout.isDrawerOpen(GravityCompat.START) ->
                    binding.drawerLayout.closeDrawer(GravityCompat.START)
                binding.bottomNavView.selectedItemId != R.id.home -> selectTab(R.id.home)
                else -> {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        }
    }

    /** Pemilik melihat ringkasan kebun, petani melihat menu input data. */
    private fun dashboardFragment(): Fragment =
        if (app.session.isPemilik) HomeFragment() else DashboardPetaniFragment()

    fun openDrawer() = binding.drawerLayout.openDrawer(GravityCompat.START)

    fun selectTab(itemId: Int) {
        binding.drawerLayout.closeDrawer(GravityCompat.START)
        binding.bottomNavView.selectedItemId = itemId
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(binding.fragmentContainer.id, fragment)
            // .addToBackStack(null) -> dinonaktifkan agar tombol back tidak menumpuk tab
            .commit()
    }

    private fun highlightDrawer(itemId: Int) {
        val menus = mapOf(
            R.id.home to binding.tvMenuDashboard,
            R.id.kebun to binding.tvMenuKebun,
            R.id.aktivitas to binding.tvMenuRiwayat,
            R.id.akun to binding.tvMenuProfil
        )
        menus.forEach { (id, tv) ->
            val active = id == itemId
            tv.setBackgroundResource(if (active) R.drawable.bg_menu_active else 0)
            tv.setTextColor(ContextCompat.getColor(this, if (active) R.color.primary else R.color.text_dark))
            TextViewCompat.setCompoundDrawableTintList(
                tv,
                ColorStateList.valueOf(ContextCompat.getColor(this, if (active) R.color.primary else R.color.text_gray))
            )
            tv.paint.isFakeBoldText = active
        }
    }

    /** KF102 / UC02 Logout dengan konfirmasi. */
    fun confirmLogout() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.logout_title)
            .setMessage(R.string.logout_message)
            .setPositiveButton(R.string.ya) { dialog, _ ->
                dialog.dismiss()
                lifecycleScope.launch {
                    app.authRepository.logout()
                    keLogin()
                }
            }
            .setNegativeButton(R.string.batal) { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun keLogin() {
        startActivity(
            Intent(this, LoginActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
        finish()
    }

    override fun onStart() {
        super.onStart()
        Log.e("onStart", "onStart: BaseActivity terlihat di layar")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.e("onDestroy", "BaseActivity dihapus dari stack")
    }
}
