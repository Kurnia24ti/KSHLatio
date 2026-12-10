@file:Suppress("PackageName")

package com.example.KSHLatio.home.photo

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.KSHLatio.data.model.PhotoModel
import com.example.ksh_latio.R
import com.example.ksh_latio.databinding.ItemPhotoBinding

// [P12] RecyclerView Adapter galeri foto hasil Retrofit
class PhotoAdapter(private val items: List<PhotoModel>) : RecyclerView.Adapter<PhotoAdapter.PhotoViewHolder>() {

    inner class PhotoViewHolder(val binding: ItemPhotoBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PhotoViewHolder {
        val binding = ItemPhotoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PhotoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PhotoViewHolder, position: Int) {
        val item = items[position]
        holder.binding.tvAuthor.text = item.author
        Glide.with(holder.itemView.context)
            // ukuran kecil agar hemat kuota (gambar aslinya bisa 5000px)
            .load("https://picsum.photos/id/${item.id}/600/400")
            .placeholder(R.drawable.bg_empty_panel)
            .centerCrop()
            .into(holder.binding.imgPhoto)
    }

    override fun getItemCount(): Int = items.size
}
