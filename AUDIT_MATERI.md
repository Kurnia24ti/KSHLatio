# Audit Materi Pemrograman Mobile (P2 - P14) pada SawitMON

Diperiksa ulang terhadap modul di `MOBILE-MATERIAL` dan dibuktikan dengan build sukses + uji jalan di emulator.

| Pertemuan | Materi | Penerapan di SawitMON | Latihan modul (nama sesuai modul) |
|---|---|---|---|
| P2 | Kotlin, Activity, ConstraintLayout, findViewById, onClick | Seluruh layar | `pertemuan_2/BelajarKotlin`, `SecondActivity` (`inputNama`, `btnSubmit`, `textNama`) |
| P3 | ViewBinding, atribut, resource (drawable, **font**, string, color), Intent | ViewBinding di semua layar; font **Poppins** (`res/font`) untuk seluruh aplikasi; semua teks di `strings.xml` | `ThirdActivity` (`btnKirim`, `inputNoTujuan`, `textVerif` + `@font/poppins_bold`), `ThirdResultActivity` |
| P4 | putExtra, lifecycle log, Snackbar, MaterialAlertDialog, MaterialCardView | Log `onCreate/onStart/onDestroy` di **semua** Activity; dialog konfirmasi logout/hapus; kartu statistik | `FourthActivity` (`btnShowSnackbar`, `btnShowAlertDialog`), dibuka dari Lab Praktikum dengan extra name/from/age |
| P5 | Toolbar + back, Option Menu, CoordinatorLayout + AppBarLayout, WebView, Vector Asset | Toolbar di semua halaman; Pusat Bantuan memakai WebView (`assets/bantuan.html`); ikon `ic_xxx` | `FifthActivity`, `pertemuan_5/WebViewActivity` (`webView`, `canGoBack`, hide toolbar saat scroll) |
| P6 | SharedPreferences `user_pref`, isLogin, Splash Screen | `SessionManager` (isLogin, peran, token, tema, ingat email); `SplashScreenActivity` (`lifecycleScope` + `delay`) cek sesi | - |
| P7 | Fragment, BaseActivity + BottomNavigationView, Toolbar di Fragment | `BaseActivity` (`fragment_container`, `bottom_nav_view`) 4 menu + drawer | `SixthActivity` (`btnFragment1..3`, `addToBackStack`) |
| P9* | TextInputLayout, MaterialButton, Chip/ChipGroup, background drawable, GridLayout | Semua form memakai TextInputLayout; filter riwayat `chipGroupFilter`; Lab Praktikum memakai GridLayout | `NinthActivity` |
| P10 | ListView (ArrayAdapter, SimpleAdapter), Custom Adapter + Glide | Menu Akun `listViewItems` (SimpleAdapter `simple_list_item_2`); Notifikasi `listMessageItems` + `MessageAdapter` + Glide | - |
| P11 | TabLayout + ViewPager2, RecyclerView, Onboarding + DotsIndicator | RecyclerView riwayat & blok; onboarding Panduan Penggunaan (`Tutorial1/2/3Fragment`, `tutorialMessageViewPager`, `dot_indicator`) | `TenthActivity` (`tab_layout`, `view_pager`, badge, `rvProducts` 50 produk) |
| P12 | REST API, BaaS Supabase, Retrofit | **Seluruh data SawitMON** lewat Retrofit ke Supabase (`SupabaseApiService/Client`, schema `mobile`, Accept/Content-Profile) | `TwelfthActivity`: `CatFactApiService/Client`, `PhotoApiService/Client`, `tvCatFact`, `btnRefresh`, `rvGallery`, `PhotoAdapter`, `item_photo` |
| P13 | Room (Entity, DAO, Database, coroutine), FAB, delete | Room = penyimpanan mode lokal & cache offline (pemupukan, penyiraman, panen, blok, users); Catatan Kebun | `note/NoteFragment` (`rvNotes`, `fabAddNote`), `NoteFormActivity` (`btnSaveNote`), `NoteAdapter` (`btnDelete`) |
| P14 | Camera Capture, Generate QR Code ZXing, Scan QR ML Kit + CameraX | Fitur Ambil Foto Perawatan Kebun, Generate QR Code & Scan QR Code | `pertemuan_14/FourteenthActivity` (`tab_layout`, `view_pager`), `TabCaptureFragment` (`btnCapture`, `ivCapturedImage`), `TabQrcodeFragment` (`edtQrInput`, `btnGenerate`, `ivQrCode`), `TabScanFragment` (`previewView`, `tvScanResult`, `scan_border`) |

\* Modul P8-P9 = materi Material Components yang ada di file modul Pertemuan 10.
