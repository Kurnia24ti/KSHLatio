@file:Suppress("PackageName")

package com.example.KSHLatio.util

import android.view.View
import android.view.ViewGroup
import android.widget.ScrollView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.NestedScrollView

/**
 * Beri padding sesuai status bar / navigation bar (edge-to-edge).
 * Jika [includeBottom] true, area konten juga menyusut setinggi keyboard (IME),
 * sehingga ScrollView / NestedScrollView otomatis menggulir kolom yang sedang diisi.
 */
fun View.applySystemBarsPadding(includeBottom: Boolean = false) {
    ViewCompat.setOnApplyWindowInsetsListener(this) { v, insets ->
        val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
        if (!includeBottom) {
            v.setPadding(bars.left, bars.top, bars.right, 0)
        } else if (v is ScrollView || v is NestedScrollView) {
            // Root berupa ScrollView: perpendek tingginya agar onSizeChanged menggulir ke kolom fokus
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            (v.layoutParams as? ViewGroup.MarginLayoutParams)?.let { lp ->
                val margin = maxOf(0, ime.bottom - bars.bottom)
                if (lp.bottomMargin != margin) {
                    lp.bottomMargin = margin
                    v.layoutParams = lp
                }
            }
        } else {
            v.setPadding(bars.left, bars.top, bars.right, maxOf(bars.bottom, ime.bottom))
        }
        insets
    }
}
