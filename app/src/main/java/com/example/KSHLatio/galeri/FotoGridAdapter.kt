@file:Suppress("PackageName")

package com.example.KSHLatio.galeri

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import com.bumptech.glide.Glide
import com.example.KSHLatio.util.Format
import com.example.ksh_latio.R
import com.example.ksh_latio.databinding.ItemFotoKebunBinding

/** [P10] Custom Adapter untuk GridView galeri foto; gambar dimuat dengan Glide. */
class FotoGridAdapter : BaseAdapter() {

    private var items: List<FotoKebun> = emptyList()

    fun submit(list: List<FotoKebun>) {
        items = list
        notifyDataSetChanged()
    }

    override fun getCount(): Int = items.size
    override fun getItem(position: Int): FotoKebun = items[position]
    override fun getItemId(position: Int): Long = items[position].waktu

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val binding = if (convertView == null) {
            ItemFotoKebunBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        } else {
            ItemFotoKebunBinding.bind(convertView)
        }
        val item = items[position]
        binding.tvBlokFoto.text = item.blok
        binding.tvTanggalFoto.text = Format.relatif(item.tanggalIso)
        Glide.with(parent.context)
            .load(item.file)
            .placeholder(R.drawable.bg_empty_panel)
            .centerCrop()
            .into(binding.ivFoto)
        return binding.root
    }
}
