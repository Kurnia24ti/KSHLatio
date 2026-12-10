@file:Suppress("PackageName")

package com.example.KSHLatio.home.pertemuan_10

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.example.ksh_latio.databinding.FragmentTabCBinding

class TabCFragment : Fragment() {

    private var _binding: FragmentTabCBinding? = null
    private val binding get() = _binding!!

    // [P11] 50 data produk perlengkapan kebun sawit
    private val productList = listOf(
        ProductModel("Pupuk NPK 16-16-16 50 Kg", "Rp 485.000", "https://picsum.photos/seed/sawit1/400/300"),
        ProductModel("Pupuk Urea 50 Kg", "Rp 320.000", "https://picsum.photos/seed/sawit2/400/300"),
        ProductModel("Pupuk KCl 50 Kg", "Rp 410.000", "https://picsum.photos/seed/sawit3/400/300"),
        ProductModel("Pupuk Dolomit 50 Kg", "Rp 95.000", "https://picsum.photos/seed/sawit4/400/300"),
        ProductModel("Pupuk TSP 50 Kg", "Rp 390.000", "https://picsum.photos/seed/sawit5/400/300"),
        ProductModel("Pupuk Kompos Organik 25 Kg", "Rp 60.000", "https://picsum.photos/seed/sawit6/400/300"),
        ProductModel("Pupuk Borat 25 Kg", "Rp 350.000", "https://picsum.photos/seed/sawit7/400/300"),
        ProductModel("Pupuk Kieserit 50 Kg", "Rp 280.000", "https://picsum.photos/seed/sawit8/400/300"),
        ProductModel("Dodos Sawit Besar", "Rp 145.000", "https://picsum.photos/seed/sawit9/400/300"),
        ProductModel("Dodos Sawit Kecil", "Rp 110.000", "https://picsum.photos/seed/sawit10/400/300"),
        ProductModel("Egrek Sawit Galvanis", "Rp 185.000", "https://picsum.photos/seed/sawit11/400/300"),
        ProductModel("Gagang Egrek 6 Meter", "Rp 250.000", "https://picsum.photos/seed/sawit12/400/300"),
        ProductModel("Gancu Brondolan", "Rp 45.000", "https://picsum.photos/seed/sawit13/400/300"),
        ProductModel("Angkong Sawit", "Rp 650.000", "https://picsum.photos/seed/sawit14/400/300"),
        ProductModel("Keranjang Brondolan", "Rp 55.000", "https://picsum.photos/seed/sawit15/400/300"),
        ProductModel("Tojok Sawit", "Rp 65.000", "https://picsum.photos/seed/sawit16/400/300"),
        ProductModel("Batu Asah Dodos", "Rp 25.000", "https://picsum.photos/seed/sawit17/400/300"),
        ProductModel("Sarung Tangan Kebun", "Rp 15.000", "https://picsum.photos/seed/sawit18/400/300"),
        ProductModel("Sepatu Boot Karet", "Rp 95.000", "https://picsum.photos/seed/sawit19/400/300"),
        ProductModel("Helm Pemanen", "Rp 75.000", "https://picsum.photos/seed/sawit20/400/300"),
        ProductModel("Sprayer Elektrik 16 L", "Rp 650.000", "https://picsum.photos/seed/sawit21/400/300"),
        ProductModel("Sprayer Manual 15 L", "Rp 285.000", "https://picsum.photos/seed/sawit22/400/300"),
        ProductModel("Herbisida Glifosat 1 L", "Rp 85.000", "https://picsum.photos/seed/sawit23/400/300"),
        ProductModel("Insektisida Sipermetrin 1 L", "Rp 95.000", "https://picsum.photos/seed/sawit24/400/300"),
        ProductModel("Fungisida Ganoderma 1 L", "Rp 120.000", "https://picsum.photos/seed/sawit25/400/300"),
        ProductModel("Selang Air 50 Meter", "Rp 210.000", "https://picsum.photos/seed/sawit26/400/300"),
        ProductModel("Pompa Air Bensin", "Rp 1.850.000", "https://picsum.photos/seed/sawit27/400/300"),
        ProductModel("Ember Takar Pupuk", "Rp 35.000", "https://picsum.photos/seed/sawit28/400/300"),
        ProductModel("Timbangan Gantung 300 Kg", "Rp 450.000", "https://picsum.photos/seed/sawit29/400/300"),
        ProductModel("Timbangan Duduk 500 Kg", "Rp 1.650.000", "https://picsum.photos/seed/sawit30/400/300"),
        ProductModel("Parang Babat", "Rp 75.000", "https://picsum.photos/seed/sawit31/400/300"),
        ProductModel("Cangkul Baja", "Rp 85.000", "https://picsum.photos/seed/sawit32/400/300"),
        ProductModel("Mesin Babat Rumput", "Rp 2.450.000", "https://picsum.photos/seed/sawit33/400/300"),
        ProductModel("Tali Tambang 50 Meter", "Rp 120.000", "https://picsum.photos/seed/sawit34/400/300"),
        ProductModel("Terpal Plastik 4x6 M", "Rp 110.000", "https://picsum.photos/seed/sawit35/400/300"),
        ProductModel("Bibit Sawit DxP Siap Tanam", "Rp 45.000", "https://picsum.photos/seed/sawit36/400/300"),
        ProductModel("Polybag Bibit Besar", "Rp 35.000", "https://picsum.photos/seed/sawit37/400/300"),
        ProductModel("Meteran Lahan 50 Meter", "Rp 95.000", "https://picsum.photos/seed/sawit38/400/300"),
        ProductModel("Cat Penanda Pohon", "Rp 45.000", "https://picsum.photos/seed/sawit39/400/300"),
        ProductModel("Patok Blok Kebun", "Rp 30.000", "https://picsum.photos/seed/sawit40/400/300"),
        ProductModel("Lampu Senter Kepala", "Rp 65.000", "https://picsum.photos/seed/sawit41/400/300"),
        ProductModel("Jas Hujan Kebun", "Rp 85.000", "https://picsum.photos/seed/sawit42/400/300"),
        ProductModel("Kotak P3K Lapangan", "Rp 125.000", "https://picsum.photos/seed/sawit43/400/300"),
        ProductModel("Masker Penyemprotan", "Rp 40.000", "https://picsum.photos/seed/sawit44/400/300"),
        ProductModel("Kacamata Pelindung", "Rp 35.000", "https://picsum.photos/seed/sawit45/400/300"),
        ProductModel("Gerobak Dorong", "Rp 550.000", "https://picsum.photos/seed/sawit46/400/300"),
        ProductModel("Karung Goni", "Rp 8.000", "https://picsum.photos/seed/sawit47/400/300"),
        ProductModel("Buku Catatan Kebun", "Rp 20.000", "https://picsum.photos/seed/sawit48/400/300"),
        ProductModel("Pisau Okulasi", "Rp 55.000", "https://picsum.photos/seed/sawit49/400/300"),
        ProductModel("Gunting Pelepah", "Rp 130.000", "https://picsum.photos/seed/sawit50/400/300")
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTabCBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvProducts.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvProducts.adapter = ProductAdapter(productList) { item ->
            Toast.makeText(requireContext(), "Anda memilih: ${item.name}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}