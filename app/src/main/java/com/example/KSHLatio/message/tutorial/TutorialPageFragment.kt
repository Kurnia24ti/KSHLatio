@file:Suppress("PackageName")

package com.example.KSHLatio.message.tutorial

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import com.example.ksh_latio.databinding.FragmentTutorialItemBinding

/** Halaman onboarding dasar; Tutorial1/2/3Fragment tinggal mengisi ikon, judul, dan deskripsi. */
abstract class TutorialPageFragment(
    @param:DrawableRes private val iconRes: Int,
    @param:StringRes private val titleRes: Int,
    @param:StringRes private val descRes: Int
) : Fragment() {

    private var _binding: FragmentTutorialItemBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTutorialItemBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.ivTutorialIcon.setImageResource(iconRes)
        binding.tvTutorialTitle.setText(titleRes)
        binding.tvTutorialDesc.setText(descRes)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
