@file:Suppress("PackageName")

package com.example.KSHLatio.util

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import com.example.KSHLatio.data.model.AktivitasItem
import com.example.ksh_latio.R
import com.example.ksh_latio.databinding.ItemAktivitasBinding
import com.example.ksh_latio.databinding.ItemStatBigBinding
import com.example.ksh_latio.databinding.ItemStatKebunBinding
import com.example.ksh_latio.databinding.ItemStatOpsBinding
import com.example.ksh_latio.databinding.ItemStatStatusBinding

/** Komponen kartu statistik yang dipakai berulang di dashboard. */

fun ImageView.tintIcon(iconRes: Int, iconColor: Int, softColor: Int) {
    setImageResource(iconRes)
    imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, iconColor))
    backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, softColor))
}

fun LinearLayout.addBigStat(
    label: String, value: String, sub: String,
    badge: String? = null, filled: Boolean = false, showTrend: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val b = ItemStatBigBinding.inflate(LayoutInflater.from(context), this, false)
    b.tvLabel.text = label
    b.tvValue.text = value
    b.tvSub.text = sub
    if (filled) {
        b.root.setCardBackgroundColor(ContextCompat.getColor(context, R.color.mint))
        b.root.strokeColor = ContextCompat.getColor(context, R.color.mint_stroke)
    }
    if (badge != null) {
        b.tvBadge.text = badge
        b.tvBadge.visibility = View.VISIBLE
    }
    if (showTrend) b.ivTrend.visibility = View.VISIBLE
    b.root.setOnClickListener { onClick?.invoke() }
    addView(b.root)
}

fun LinearLayout.addOpsStat(
    label: String, sub: String, value: String,
    iconRes: Int, iconColor: Int, softColor: Int,
    onClick: (() -> Unit)? = null
) {
    val b = ItemStatOpsBinding.inflate(LayoutInflater.from(context), this, false)
    b.tvLabel.text = label
    b.tvSub.text = sub
    b.tvValue.text = value
    b.ivIcon.tintIcon(iconRes, iconColor, softColor)
    b.root.setOnClickListener { onClick?.invoke() }
    addView(b.root)
}

fun LinearLayout.addStatusStat(
    label: String, value: String, unit: String,
    iconRes: Int, iconColor: Int, softColor: Int,
    onClick: (() -> Unit)? = null
) {
    val b = ItemStatStatusBinding.inflate(LayoutInflater.from(context), this, false)
    b.tvLabel.text = label
    b.tvValue.text = value
    b.tvUnit.text = unit
    b.ivIcon.tintIcon(iconRes, iconColor, softColor)
    b.root.setOnClickListener { onClick?.invoke() }
    addView(b.root)
}

fun LinearLayout.addKebunStat(
    value: String, label: String,
    iconRes: Int, iconColor: Int, softColor: Int,
    onClick: (() -> Unit)? = null
) {
    val b = ItemStatKebunBinding.inflate(LayoutInflater.from(context), this, false)
    b.tvValue.text = value
    b.tvLabel.text = label
    b.ivIcon.tintIcon(iconRes, iconColor, softColor)
    if (onClick == null) b.ivArrow.visibility = View.GONE
    b.root.setOnClickListener { onClick?.invoke() }
    addView(b.root)
}

/** Isi satu baris aktivitas perawatan ke binding item_aktivitas. */
fun ItemAktivitasBinding.bind(item: AktivitasItem, showDivider: Boolean, tampilkanPetani: Boolean) {
    val ctx = root.context
    tvJudul.text = item.judul
    tvDetail.text = if (tampilkanPetani) "${item.detail} · oleh ${item.petani}" else item.detail
    ivIcon.tintIcon(item.jenis.iconRes, item.jenis.colorRes, item.jenis.softColorRes)
    tvStatus.text = item.jenis.label
    tvStatus.setTextColor(ContextCompat.getColor(ctx, item.jenis.colorRes))
    tvStatus.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(ctx, item.jenis.softColorRes))
    tvWaktu.text = Format.relatif(item.tanggal)
    divider.visibility = if (showDivider) View.VISIBLE else View.GONE
}

fun LinearLayout.addAktivitas(
    item: AktivitasItem,
    showDivider: Boolean = true,
    tampilkanPetani: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val b = ItemAktivitasBinding.inflate(LayoutInflater.from(context), this, false)
    b.bind(item, showDivider, tampilkanPetani)
    b.root.setOnClickListener { onClick?.invoke() }
    addView(b.root)
}
