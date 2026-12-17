@file:Suppress("PackageName")

package com.example.KSHLatio.home

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.KSHLatio.home.pertemuan_10.TenthActivity
import com.example.KSHLatio.home.pertemuan_12.TwelfthActivity
import com.example.KSHLatio.home.pertemuan_14.FourteenthActivity
import com.example.KSHLatio.home.pertemuan_2.SecondActivity
import com.example.KSHLatio.home.pertemuan_3.ThirdActivity
import com.example.KSHLatio.home.pertemuan_4.FourthActivity
import com.example.KSHLatio.home.pertemuan_5.FifthActivity
import com.example.KSHLatio.home.pertemuan_6.SixthActivity
import com.example.KSHLatio.home.pertemuan_9.NinthActivity
import com.example.KSHLatio.message.NotifikasiActivity
import com.example.KSHLatio.message.tutorial.TutorialMessageActivity
import com.example.KSHLatio.note.NoteActivity
import com.example.KSHLatio.util.applySystemBarsPadding
import com.example.ksh_latio.R
import com.example.ksh_latio.databinding.ActivityLabPraktikumBinding

/** Lab Praktikum: kumpulan latihan modul mata kuliah Pemrograman Mobile (P2 - P14). */
class LabPraktikumActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLabPraktikumBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLabPraktikumBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.applySystemBarsPadding(includeBottom = true)
        Log.e("onCreate", "LabPraktikumActivity dibuat pertama kali")

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = getString(R.string.lab_praktikum)
            subtitle = getString(R.string.menu_lab_desc)
            setDisplayHomeAsUpEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        binding.btnToSecond.setOnClickListener { buka(SecondActivity::class.java) }
        binding.btnToThird.setOnClickListener { buka(ThirdActivity::class.java) }
        binding.btnToFifth.setOnClickListener { buka(FifthActivity::class.java) }
        binding.btnToSixth.setOnClickListener { buka(SixthActivity::class.java) }
        binding.btnToNinth.setOnClickListener { buka(NinthActivity::class.java) }
        binding.btnToMessage.setOnClickListener { buka(NotifikasiActivity::class.java) }
        binding.btnToTenth.setOnClickListener { buka(TenthActivity::class.java) }
        binding.btnToTutorial.setOnClickListener { buka(TutorialMessageActivity::class.java) }
        binding.btnToTwelfth.setOnClickListener { buka(TwelfthActivity::class.java) }
        binding.btnToThirteenth.setOnClickListener { buka(NoteActivity::class.java) }
        binding.btnToFourteenth.setOnClickListener { buka(FourteenthActivity::class.java) }
        // [P4] Kirim data antar Activity dengan putExtra()
        binding.btnToFourth.setOnClickListener {
            val intent = Intent(this, FourthActivity::class.java)
            intent.putExtra("name", "Politeknik Caltex Rumbai")
            intent.putExtra("from", "Rumbai")
            intent.putExtra("age", 25)
            startActivity(intent)
        }
    }

    private fun buka(tujuan: Class<*>) = startActivity(Intent(this, tujuan))

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressedDispatcher.onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onStart() {
        super.onStart()
        Log.e("onStart", "onStart: LabPraktikumActivity terlihat di layar")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.e("onDestroy", "LabPraktikumActivity dihapus dari stack")
    }
}