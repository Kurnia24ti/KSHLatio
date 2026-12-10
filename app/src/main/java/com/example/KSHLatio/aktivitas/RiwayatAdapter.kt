@file:Suppress("PackageName")

package com.example.KSHLatio.aktivitas

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.KSHLatio.data.model.AktivitasItem
import com.example.KSHLatio.util.bind
import com.example.ksh_latio.databinding.ItemAktivitasBinding

/** [P11] RecyclerView Adapter untuk daftar riwayat perawatan. */
class RiwayatAdapter(
    private val tampilkanPetani: Boolean,
    private val onItemClick: (AktivitasItem) -> Unit
) : ListAdapter<AktivitasItem, RiwayatAdapter.RiwayatViewHolder>(Diff) {

    inner class RiwayatViewHolder(val binding: ItemAktivitasBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RiwayatViewHolder =
        RiwayatViewHolder(ItemAktivitasBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: RiwayatViewHolder, position: Int) {
        val item = getItem(position)
        holder.binding.bind(item, showDivider = position != itemCount - 1, tampilkanPetani = tampilkanPetani)
        holder.binding.root.setOnClickListener { onItemClick(item) }
    }

    private object Diff : DiffUtil.ItemCallback<AktivitasItem>() {
        override fun areItemsTheSame(a: AktivitasItem, b: AktivitasItem) = a.jenis == b.jenis && a.id == b.id
        override fun areContentsTheSame(a: AktivitasItem, b: AktivitasItem) = a == b
    }
}
