@file:Suppress("PackageName")

package com.example.KSHLatio.home.pertemuan_12

import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.KSHLatio.data.api.CatFactApiClient
import com.example.KSHLatio.data.api.PhotoApiClient
import com.example.KSHLatio.home.photo.PhotoAdapter
import com.example.KSHLatio.util.applySystemBarsPadding
import com.example.ksh_latio.R
import com.example.ksh_latio.databinding.ActivityTwelfthBinding
import kotlinx.coroutines.launch

/** [P12] Latihan Retrofit: GET catfact.ninja dan picsum.photos. */
class TwelfthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTwelfthBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityTwelfthBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.applySystemBarsPadding(includeBottom = true)
        Log.e("onCreate", "TwelfthActivity dibuat pertama kali")

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Activity Twelfth"
            subtitle = "Retrofit REST API"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        loadCatFact()
        binding.btnRefresh.setOnClickListener { loadCatFact() }
        loadPhoto()
    }

    private fun loadCatFact() {
        lifecycleScope.launch {
            try {
                val response = CatFactApiClient.apiService.getCatFact()
                binding.tvCatFact.text = "\"${response.fact}\""
            } catch (e: Exception) {
                binding.tvCatFact.text = getString(R.string.gagal_cat_fact)
            }
        }
    }

    private fun loadPhoto() {
        lifecycleScope.launch {
            try {
                val photos = PhotoApiClient.apiService.getPhotos()
                binding.rvGallery.adapter = PhotoAdapter(photos)
                /** List Tampil Grid */
                binding.rvGallery.layoutManager = GridLayoutManager(this@TwelfthActivity, 2)
                /** List Tampil Vertical: LinearLayoutManager(this) */
                /** List Tampil Horizontal: LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false) */
            } catch (e: Exception) {
                Toast.makeText(this@TwelfthActivity, getString(R.string.gagal_gambar), Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onStart() {
        super.onStart()
        Log.e("onStart", "onStart: TwelfthActivity terlihat di layar")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.e("onDestroy", "TwelfthActivity dihapus dari stack")
    }
}
