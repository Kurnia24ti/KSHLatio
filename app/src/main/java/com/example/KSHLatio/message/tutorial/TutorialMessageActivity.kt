@file:Suppress("PackageName")

package com.example.KSHLatio.message.tutorial

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.KSHLatio.util.applySystemBarsPadding
import com.example.ksh_latio.R
import com.example.ksh_latio.databinding.ActivityTutorialMessageBinding

/** [P11] Onboarding panduan penggunaan SawitMON: ViewPager2 + DotsIndicator. */
class TutorialMessageActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTutorialMessageBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityTutorialMessageBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.applySystemBarsPadding(includeBottom = true)
        Log.e("onCreate", "TutorialMessageActivity dibuat pertama kali")

        // Setup ViewPager dengan adapter
        val fragmentsList = listOf(Tutorial1Fragment(), Tutorial2Fragment(), Tutorial3Fragment())
        val adapter = TutorialFragmentAdapter(this, fragmentsList)
        binding.tutorialMessageViewPager.adapter = adapter
        binding.dotIndicator.attachTo(binding.tutorialMessageViewPager)

        binding.tutorialMessageViewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                binding.btnDoneTutorial.setText(
                    if (position == fragmentsList.lastIndex) R.string.mulai_gunakan else R.string.lanjut
                )
            }
        })
        binding.btnDoneTutorial.setOnClickListener {
            val pos = binding.tutorialMessageViewPager.currentItem
            if (pos < fragmentsList.lastIndex) binding.tutorialMessageViewPager.currentItem = pos + 1 else finish()
        }
    }

    override fun onStart() {
        super.onStart()
        Log.e("onStart", "onStart: TutorialMessageActivity terlihat di layar")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.e("onDestroy", "TutorialMessageActivity dihapus dari stack")
    }
}
