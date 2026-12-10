@file:Suppress("PackageName")

package com.example.KSHLatio.util

import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointBackward
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/** Bantuan untuk form input data perawatan (KnF05: form mudah dipahami petani). */
object FormHelper {

    /**
     * Field tanggal dengan MaterialDatePicker. Nilai ISO (yyyy-MM-dd) disimpan di tag view,
     * teks yang tampil memakai format Indonesia. Tanggal masa depan tidak bisa dipilih.
     */
    fun setupTanggal(activity: AppCompatActivity, field: TextInputEditText, awal: LocalDate = LocalDate.now()) {
        setTanggal(field, awal)
        field.setOnClickListener {
            val terpilih = Format.parse(field.tag as? String ?: "") ?: LocalDate.now()
            val picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Pilih tanggal")
                .setSelection(terpilih.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
                .setCalendarConstraints(
                    CalendarConstraints.Builder().setValidator(DateValidatorPointBackward.now()).build()
                )
                .build()
            picker.addOnPositiveButtonClickListener { millis ->
                setTanggal(field, Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
            }
            picker.show(activity.supportFragmentManager, "tanggal")
        }
    }

    private fun setTanggal(field: TextInputEditText, date: LocalDate) {
        field.tag = date.toString()
        field.setText(Format.tanggal(date.toString()))
    }

    fun tanggalIso(field: TextInputEditText): String = field.tag as? String ?: LocalDate.now().toString()

    /** Dropdown pilihan (ExposedDropdownMenu). */
    fun setupDropdown(view: AutoCompleteTextView, pilihan: List<String>) {
        view.setAdapter(ArrayAdapter(view.context, android.R.layout.simple_list_item_1, pilihan))
    }

    /** Validasi wajib isi: tampilkan pesan per field yang kosong (UC03 alternate flow 1). */
    fun wajib(til: TextInputLayout, value: String, pesan: String): Boolean {
        til.error = if (value.isBlank()) pesan else null
        return value.isNotBlank()
    }

    /** Validasi angka > 0 (UC05 alternate flow 2: format jumlah salah). */
    fun angkaPositif(til: TextInputLayout, raw: String, label: String): Double? {
        val angka = raw.replace(",", ".").toDoubleOrNull()
        til.error = when {
            raw.isBlank() -> "$label wajib diisi"
            angka == null -> "$label harus berupa angka"
            angka <= 0 -> "$label harus lebih dari 0"
            angka > 100_000 -> "$label terlalu besar, periksa kembali"
            else -> null
        }
        return if (til.error == null) angka else null
    }

    /** Pesan error hilang begitu pengguna mulai mengisi field. */
    fun hapusErrorSaatDiisi(vararg fields: TextInputLayout) {
        fields.forEach { til -> til.editText?.doAfterTextChanged { if (til.error != null) til.error = null } }
    }
}
