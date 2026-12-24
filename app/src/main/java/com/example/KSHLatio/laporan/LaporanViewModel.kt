@file:Suppress("PackageName")

package com.example.KSHLatio.laporan

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.KSHLatio.app
import com.example.KSHLatio.data.repository.SawitRepository
import com.example.KSHLatio.util.KebunStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Keadaan halaman laporan yang dipakai bersama oleh ketiga tab. */
data class LaporanState(val periodeBulan: Int = 6, val stats: KebunStats? = null)

/** State management: data dan periode tetap aman saat layar diputar atau tab diganti. */
class LaporanViewModel(application: Application) : AndroidViewModel(application) {

    private val _state = MutableStateFlow(LaporanState())
    val state: StateFlow<LaporanState> = _state.asStateFlow()

    fun muat() {
        viewModelScope.launch {
            val data = getApplication<Application>().app.sawitRepository.loadAll()
            _state.update { it.copy(stats = KebunStats(data, SawitRepository.toAktivitas(data))) }
        }
    }

    fun pilihPeriode(bulan: Int) = _state.update { it.copy(periodeBulan = bulan) }
}
