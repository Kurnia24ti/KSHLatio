@file:Suppress("PackageName")

package com.example.KSHLatio.message.tutorial

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter

// [P11] Adapter ViewPager2 untuk halaman tutorial
class TutorialFragmentAdapter(
    activity: TutorialMessageActivity,
    private val fragments: List<Fragment>
) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = fragments.size

    override fun createFragment(position: Int): Fragment = fragments[position]
}
