@file:Suppress("PackageName")

package com.example.KSHLatio.widget

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import androidx.core.content.ContextCompat
import com.example.KSHLatio.data.model.JenisAktivitas
import com.example.ksh_latio.R

/**
 * KF109 - Grafik aktivitas perawatan: batang berkelompok (pemupukan, penyiraman, panen) per bulan.
 * Digambar manual dengan Canvas agar tidak butuh library grafik tambahan.
 */
class ActivityBarChartView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private var data: List<Pair<String, Map<JenisAktivitas, Int>>> = emptyList()
    private val d = resources.displayMetrics.density

    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1f * d
        color = ContextCompat.getColor(context, R.color.stroke)
        pathEffect = DashPathEffect(floatArrayOf(4f * d, 4f * d), 0f)
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 10f, resources.displayMetrics)
        color = ContextCompat.getColor(context, R.color.text_gray)
    }
    private val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
        textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 9f, resources.displayMetrics)
        color = ContextCompat.getColor(context, R.color.text_dark)
    }

    fun setData(newData: List<Pair<String, Map<JenisAktivitas, Int>>>) {
        data = newData
        contentDescription = newData.joinToString { (bulan, m) ->
            "$bulan: " + m.entries.joinToString { "${it.key.label} ${it.value}" }
        }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (data.isEmpty()) return

        val labelH = 22f * d
        val topPad = 14f * d
        val chartH = height - labelH
        val maxValue = data.maxOf { it.second.values.maxOrNull() ?: 0 }.coerceAtLeast(1)

        for (i in 1..3) {
            val y = topPad + (chartH - topPad) * i / 4f
            canvas.drawLine(0f, y, width.toFloat(), y, gridPaint)
        }

        val slot = width.toFloat() / data.size
        val jenis = JenisAktivitas.entries
        val groupW = slot * 0.7f
        val barW = groupW / jenis.size
        data.forEachIndexed { i, (label, counts) ->
            val startX = slot * i + (slot - groupW) / 2f
            jenis.forEachIndexed { j, jns ->
                val v = counts[jns] ?: 0
                val h = (chartH - topPad) * (v.toFloat() / maxValue)
                val left = startX + barW * j + barW * 0.12f
                val right = startX + barW * (j + 1) - barW * 0.12f
                barPaint.color = ContextCompat.getColor(context, jns.colorRes)
                if (v > 0) {
                    canvas.drawRoundRect(left, chartH - h, right, chartH, 4f * d, 4f * d, barPaint)
                    canvas.drawText(v.toString(), (left + right) / 2f, chartH - h - 3f * d, valuePaint)
                }
            }
            canvas.drawText(label, slot * i + slot / 2f, height - 5f * d, labelPaint)
        }
    }
}
