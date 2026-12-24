@file:Suppress("PackageName")

package com.example.KSHLatio.kebun

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.KSHLatio.data.entity.BlokKebunEntity
import com.example.KSHLatio.util.Format
import com.example.ksh_latio.R
import com.example.ksh_latio.databinding.ItemBlokBinding

/** Ringkasan per blok: luas, pohon, panen 12 bulan, aktivitas terakhir. */
data class BlokRingkas(
    val blok: BlokKebunEntity,
    val panen12BulanKg: Double,
    val terakhir: String?
)

/** [P11] RecyclerView Adapter daftar blok kebun. */
class BlokAdapter(
    private val bisaKelola: Boolean,
    private val onKelola: (BlokKebunEntity) -> Unit,
    private val onBuka: (BlokKebunEntity) -> Unit
) : RecyclerView.Adapter<BlokAdapter.BlokViewHolder>() {

    private val items = mutableListOf<BlokRingkas>()

    inner class BlokViewHolder(val binding: ItemBlokBinding) : RecyclerView.ViewHolder(binding.root)

    fun submit(list: List<BlokRingkas>) {
        items.clear()
        items.addAll(list)
        @Suppress("NotifyDataSetChanged")
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        BlokViewHolder(ItemBlokBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: BlokViewHolder, position: Int) {
        val item = items[position]
        val ctx = holder.itemView.context
        with(holder.binding) {
            tvKodeBlok.text = item.blok.nama.removePrefix("Blok").trim().take(2).ifBlank { "B" }.uppercase()
            tvNamaBlok.text = item.blok.nama
            tvInfoBlok.text = ctx.getString(R.string.info_blok, Format.ha(item.blok.luasHa), item.blok.jumlahPohon)
            tvPanenBlok.text = ctx.getString(R.string.panen_12_bulan, Format.kg(item.panen12BulanKg))
            tvTerakhirBlok.text = item.terakhir?.let { ctx.getString(R.string.terakhir_x, it) }
                ?: ctx.getString(R.string.belum_ada_aktivitas_blok)
            ivMore.visibility = if (bisaKelola) View.VISIBLE else View.GONE
            root.setOnClickListener { onBuka(item.blok) }
            ivMore.setOnClickListener { onKelola(item.blok) }
        }
    }

    override fun getItemCount(): Int = items.size
}
