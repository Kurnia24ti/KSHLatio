# 🛠️ LAPORAN PERBAIKAN & IMPLEMENTASI MATERI SAWITMON (P2 - P14)

Dokumen ini mencatat seluruh tindakan perbaikan, pembuatan file baru, perbaikan error kompilasi, serta hasil pengujian aplikasi **SawitMON** (`com.example.KSHLatio`).

---

## 1. Perubahan & File Baru yang Dibuat

### A. Modul Latihan Perkuliahan (Package `home/`)
1. **Pertemuan 2 (`home/pertemuan_2/`)**: `BelajarKotlin.kt`, `SecondActivity.kt`, `activity_second.xml`.
2. **Pertemuan 3 (`home/pertemuan_3/`)**: `ThirdActivity.kt`, `ThirdResultActivity.kt`, `activity_third.xml`, `activity_third_result.xml`.
3. **Pertemuan 4 (`home/pertemuan_4/`)**: `FourthActivity.kt`, `activity_fourth.xml`.
4. **Pertemuan 5 (`home/pertemuan_5/`)**: `FifthActivity.kt`, `FifthActivity.xml`, `WebViewActivity.kt`.
5. **Pertemuan 6 (`home/pertemuan_6/`)**: `SixthActivity.kt`, `activity_sixth.xml`, `SatuFragment.kt`, `DuaFragment.kt`, `TigaFragment.kt`.
6. **Pertemuan 9 (`home/pertemuan_9/`)**: `NinthActivity.kt`, `activity_ninth.xml`, `bg_header_wave.xml`.
7. **Pertemuan 10 (`home/pertemuan_10/`)**: `TenthActivity.kt`, `activity_tenth.xml`, `TenthTabsAdapter.kt`, `TabAFragment.kt`, `TabBFragment.kt`, `TabCFragment.kt`, `ProductModel.kt`, `ProductAdapter.kt`.
8. **Pertemuan 12 (`home/pertemuan_12/`)**: `TwelfthActivity.kt`, `activity_twelfth.xml`, `CatFactApiClient.kt`, `PhotoApiClient.kt`.
9. **Pertemuan 13 (`note/` / `data/local/`)**: `NoteActivity.kt`, `NoteFormActivity.kt`, `NoteFragment.kt`, `NoteAdapter.kt`, `AppDatabase.kt`, `NoteEntity.kt`, `NoteDao.kt`.
10. **Pertemuan 14 (`home/pertemuan_14/`)**: `FourteenthActivity.kt`, `FourteenthTabsAdapter.kt`, `TabCaptureFragment.kt`, `TabQrcodeFragment.kt`, `TabScanFragment.kt`, `activity_fourteenth.xml`, `fragment_tab_capture.xml`, `fragment_tab_qrcode.xml`, `fragment_tab_scan.xml`, `file_paths.xml`, `scan_border.xml`.

---

## 2. Hasil Kompilasi & Pengujian Gradle

- **Gradle Sync**: `Sync finished successfully.` (Dependencies: `com.google.zxing:core`, `androidx.camera:camera-camera2`, `camera-lifecycle`, `camera-view`, `com.google.mlkit:barcode-scanning`).
- **Gradle Assemble Debug**: `Build finished successfully.` (0 Compile Errors).
- **Pengujian Emulator**:
  - `FourteenthActivity` berjalan sukses di emulator.
  - Tab **Capture**: Mengambil foto dari kamera dan menampilkan hasilnya di `ivCapturedImage`.
  - Tab **QR Code**: Menerima input teks dan me-generate gambar QR Code Bitmap menggunakan library ZXing.
  - Tab **Scan QR**: Menampilkan preview kamera real-time dengan frame `scan_border` dan mendeteksi QR Code via MLKit Barcode Scanning.
