@file:Suppress("PackageName")

package com.example.KSHLatio.aktivitas

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.FragmentManager
import com.example.KSHLatio.data.model.AktivitasItem
import com.example.KSHLatio.data.model.JenisAktivitas
import com.example.KSHLatio.util.Format
import com.example.KSHLatio.util.tintIcon
import com.example.ksh_latio.databinding.SheetDetailAktivitasBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

/** Detail satu catatan perawatan dalam bentuk bottom sheet. */
class DetailAktivitasSheet : BottomSheetDialogFragment() {

    private var _binding: SheetDetailAktivitasBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = SheetDetailAktivitasBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val args = requireArguments()
        val jenis = JenisAktivitas.valueOf(args.getString(ARG_JENIS) ?: JenisAktivitas.PANEN.name)
        binding.ivIcon.tintIcon(jenis.iconRes, jenis.colorRes, jenis.softColorRes)
        binding.tvJenis.text = jenis.label.uppercase()
        binding.tvJenis.setTextColor(ContextCompat.getColor(requireContext(), jenis.colorRes))
        binding.tvJudul.text = args.getString(ARG_JUDUL)
        binding.tvTanggal.text = Format.tanggal(args.getString(ARG_TANGGAL).orEmpty())
        binding.tvBlok.text = args.getString(ARG_BLOK)
        binding.tvRincian.text = args.getString(ARG_DETAIL)
        binding.tvPetani.text = args.getString(ARG_PETANI)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_JENIS = "jenis"
        private const val ARG_JUDUL = "judul"
        private const val ARG_TANGGAL = "tanggal"
        private const val ARG_BLOK = "blok"
        private const val ARG_DETAIL = "detail"
        private const val ARG_PETANI = "petani"

        fun show(fm: FragmentManager, item: AktivitasItem) {
            DetailAktivitasSheet().apply {
                arguments = bundleOf(
                    ARG_JENIS to item.jenis.name, ARG_JUDUL to item.judul, ARG_TANGGAL to item.tanggal,
                    ARG_BLOK to item.blok, ARG_DETAIL to item.detail, ARG_PETANI to item.petani
                )
            }.show(fm, "detail_aktivitas")
        }
    }
}
