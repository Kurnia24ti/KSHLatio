# SawitMON Android

Aplikasi Android **SawitMON (Sawit Monitoring)**: sistem pemantauan perawatan kebun kelapa sawit skala kecil,
versi mobile dari project web SawitMON (SKPL Kelompok 1, studi kasus Kebun Ibu Santi, Desa Sibabat, Indragiri Hulu).
Sekaligus menerapkan seluruh materi praktikum Pemrograman Mobile Pertemuan 2 - 13.

## Fitur (sesuai SKPL)

| Kode | Fitur | Peran | Lokasi di aplikasi |
|---|---|---|---|
| KF101 | Login email + password berdasarkan peran | Semua | `ui/auth/LoginActivity` |
| KF102 | Logout aman (sesi & cache dihapus) | Semua | Drawer / Akun → Logout |
| KF103 | Input pemupukan (jenis, jumlah, tanggal, blok) | Petani | `ui/petani/FormPemupukanActivity` |
| KF104 | Input penyiraman (tanggal, kondisi kebun) | Petani | `ui/petani/FormPenyiramanActivity` |
| KF105 | Input panen (jumlah, tanggal, blok) | Petani | `ui/petani/FormPanenActivity` |
| KF106 | Riwayat seluruh data tersimpan | Semua | Room + Supabase |
| KF107 | Dashboard ringkasan (total panen, aktivitas, update terakhir) | Pemilik | `home/HomeFragment` |
| KF108 | Grafik perkembangan panen (3/6/12 bulan) | Pemilik | `widget/HarvestChartView` |
| KF109 | Grafik aktivitas perawatan | Pemilik | `widget/ActivityBarChartView` |
| KF110 | Riwayat + filter jenis & periode tanggal | Pemilik (petani: miliknya) | `aktivitas/AktivitasFragment` |
| Bab 7 | Data blok kebun (luas, pohon) | Pemilik kelola, petani lihat | `kebun/KebunFragment` |

## Fitur tambahan Project Akhir

| Fitur | Komponen | Lokasi di aplikasi |
|---|---|---|
| Detail Blok | RecyclerView, putExtra, CardView | `kebun/DetailBlokActivity` |
| QR Code Blok dan Scan QR | ZXing, CameraX, ML Kit | `qr/QrBlokActivity`, `qr/ScanBlokActivity` |
| Galeri dan Detail Foto | GridView, Glide, kamera, FileProvider | `galeri/` |
| Laporan Kebun (pemilik) | TabLayout, ViewPager2, ChipGroup, ViewModel + StateFlow | `laporan/` |
| Edit Profil | TextInputLayout, Retrofit | `akun/EditProfilActivity` |

Total 24 halaman di luar Lab Praktikum. Pemetaan Pertemuan X ke halaman Y ada di `docs/Diagram_SawitMON.tldr` (buka di tldraw.com).

## Penyimpanan data

- **Mode lokal** (default, tanpa setup): data di Room. Akun demo:
  `pemilik@sawitmon.id / pemilik123` dan `petani@sawitmon.id / petani123`
  (di layar login, ketuk kotak "Mode lokal" untuk mengisi otomatis).
- **Mode Supabase** (data terpusat, HP pemilik & petani berbagi data):
  1. Jalankan `supabase_setup.sql` di SQL Editor Supabase.
  2. Integrations → Data API → Settings → centang schema `mobile`.
  3. Authentication → Email → matikan "Confirm email".
  4. Isi `SUPABASE_URL` dan `SUPABASE_KEY` (publishable key) di `local.properties`, lalu Sync Gradle.
  Room otomatis menjadi cache offline.

## Struktur package

```
com.example.KSHLatio
├── SawitApp, BaseActivity            Application + wadah 4 menu (Dashboard · Kebun · Aktivitas · Akun)
├── ui/auth                           SplashScreen, Landing, Login, Register
├── ui/petani                         Dashboard petani + 3 form input
├── home                              HomeFragment (dashboard pemilik), LabPraktikumActivity
│   ├── pertemuan_2 … pertemuan_12    latihan modul (nama class & ID sesuai modul)
│   └── photo                         PhotoAdapter (P12)
├── kebun, aktivitas, akun            halaman menu utama
├── message (+ tutorial)              Notifikasi (P10) & onboarding (P11)
├── note                              Catatan Kebun - Room (P13)
├── data                              AppDatabase, SessionManager, entity/, dao/, api/, model/, repository/
├── util, widget                      helper format/statistik/form, grafik Canvas
```

Lihat `AUDIT_MATERI.md` untuk pemetaan materi P2 - P13.
