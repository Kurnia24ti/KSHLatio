> Struktur terbaru: lihat README.md (bagian Struktur package) dan AUDIT_MATERI.md.

# AGENTS.md — Aturan & Spesifikasi Arsitektur SawitMON (Kotlin + View System)

## 0. Konteks Project & Spesifikasi Fitur SawitMON

- Aplikasi: **SawitMON** (Sistem Pemantauan & Monitoring Perkebunan Kelapa Sawit Digital).
- Bahasa & System: **Kotlin + XML (View System & ViewBinding)**. DO NOT use Jetpack Compose.
- Package Root: `com.example.KSHLatio` (WAJIB DIPERTAHANKAN, JANGAN DI-RENAME).
- Tema Visual: Hijau Sawit/Emerald (`#107C41` / `#0F5132`), latar putih bersih, CardView membulat.

### Alur Awal & Autentikasi:
`SplashActivity` -> `LandingActivity` (tombol 'Mulai Sekarang') -> `LoginActivity` (pilihan Hak Akses: "Petani" vs "Pemilik", form Email & Password, link Daftar -> `RegisterActivity`, validasi error).

### Role 1 — Petani (Pekerja Kebun):
- **Dashboard Petani**: Sapaan pengguna dinamis, ringkasan jumlah aktivitas (Pemupukan, Penyiraman, Panen), dan daftar Aktivitas Terbaru.
- **3 Form Input Perawatan** (dengan validasi field & konfirmasi sukses):
  1. Form Pemupukan (Jenis pupuk, jumlah, tanggal, blok kebun).
  2. Form Penyiraman (Tanggal, kondisi kebun).
  3. Form Panen (Jumlah hasil panen Kg, tanggal, blok kebun).

### Role 2 — Pemilik Kebun (Owner):
- **Dashboard Pemilik**: Kartu Total Panen (Kg), ringkasan operasional hari ini, visualisasi Grafik Perkembangan Panen & Aktivitas, serta daftar Aktivitas Terbaru.
- **Menu Riwayat Perawatan**: Menampilkan seluruh data perawatan yang diinput petani + Filter jenis aktivitas (`Semua`, `Pemupukan`, `Penyiraman`, `Panen`) dan periode waktu.
- **Navigasi (Drawer & Bottom Navigation)**: Dashboard, Data Kebun, Riwayat Kerja, Profil, dan Logout (membersihkan sesi & kembali ke LoginActivity).

---

## 1. Sub-Package Architecture Target

```
com.example.KSHLatio
├── ui/
│   ├── auth/         SplashActivity, LandingActivity, LoginActivity, RegisterActivity, RegisterSuccessActivity
│   ├── pemilik/      Dashboard Pemilik, Grafik, Riwayat & Filter, BaseActivity
│   ├── petani/       Dashboard Petani, Form Pemupukan, Penyiraman, Panen
│   └── profile/      ProfileActivity & Pengaturan Akun
├── data/
│   ├── model/        User, Pemupukan, Penyiraman, Panen, Kebun, MessageModel, ProductModel
│   └── local/        SessionManager, DatabaseHelper / SQLite / Room / SharedPreferences
├── adapter/          PanenAdapter, KebunAdapter, MessageAdapter, ProductAdapter, AktivitasPagerAdapter
├── util/             DateHelper, ToastHelper, Insets, StatViews, HarvestChartView
└── home/             (Modul Praktikum Pertemuan 2 - 10)
    ├── pertemuan_2/  BelajarKotlin.kt, SecondActivity
    ├── pertemuan_3/  ThirdActivity, ThirdResultActivity
    ├── pertemuan_4/  FourthActivity
    ├── pertemuan_5/  FifthActivity, WebViewActivity
    ├── pertemuan_6/  SixthActivity, SatuFragment, DuaFragment, TigaFragment
    ├── pertemuan_9/  NinthActivity
    └── pertemuan_10/ TenthActivity, TenthTabsAdapter, TabAFragment, TabBFragment, TabCFragment
```

---

## 2. Aturan Kerja AI (WAJIB)

1. ViewBinding di semua Activity & Fragment.
2. Log Lifecycle (`onCreate`, `onStart`, `onDestroy`) di setiap Activity.
3. Seluruh string baru dimasukkan ke `strings.xml`, warna baru ke `colors.xml`, ikon berupa Vector Asset XML (`ic_xxx`).
4. Semua ConstraintLayout child wajib memiliki constraint yang valid.
5. Jalankan `gradle_build("app:assembleDebug")` setelah perbaikan untuk memastikan 0 compile error.