# Kasirneew v3 — BUILD NOTES (2.1.0, versionCode 3)

> **Status build — baca dulu, ini jujur:** APK **BELUM** di-build di VM Linux ini.
> Tidak ada Java / Gradle / Android SDK di VM ini (`java: command not found`,
> `ANDROID_HOME` kosong, tidak ada `~/Android/Sdk`), jadi `gradle assembleDebug`
> **tidak bisa dijalankan di sini**. Yang sudah dilakukan: pemeriksaan statis —
> keseimbangan kurung semua file `.kt` yang diubah/dibuat (seimbang, kecuali
> `NoteImportHelper.kt` yang memang sudah begitu di source lama dan tidak disentuh
> v3, kemungkinan kurung di dalam string literal), pengecekan silang nama
> fungsi/field yang dipakai, dan verifikasi format kunci lisensi contoh
> (bagian tanggal `000GCF` = hari ke-21183 = 2027-12-31; checksum HMAC diverifikasi
> agen lisensi dengan simulasi Python independen terhadap validator yang sama).
> **Build APK wajib lewat GitHub Actions** (workflow sudah ada) atau Android Studio.
> Jangan klaim APK v3 sudah jadi sebelum salah satu dari itu hijau.

## 0. Ringkasan — apa yang berubah dari v2.0

Source v2.0 (zip asli, tidak diubah) disalin ke `~/workspace/kasirneew-v3/` dan
dikembangkan di sana. **Tidak ada fitur lama yang dihapus.** Yang berubah adalah
cara fitur diatur dan diaktifkan:

- Preset profesi diperluas 6 → **8 profesi**, dengan sistem kartu dashboard dan
  katalog fitur (`FeatureCatalog` / `ProfessionPreset`) di atas `BusinessConfig`.
- Onboarding baru 3 langkah ~60 detik, tanpa email dulu (nama toko + nomor WA).
- Peran Owner / Admin / Kasir / Dapur diperketat (kebijakan + state sesi).
- Sistem lisensi/kunci 3 paket: Offline / Online / Dobel (Pro), trial 20 transaksi.
- Mode Cloud: Mati / Firebase / File Saja. Laporan offline ke owner via file
  (tutup shift → laporan + backup `.iyonz` → Share Intent WA/Email 1 tap).
- Web Menu jadi toggle: kalau mati, hilang total dari UI.
- Mode Jualan Cepat default untuk Gerobakan/Sembako + tombol uang pas, suara
  kembalian (memakai bunyi sukses yang sudah ada), struk WA 1 tap, QRIS toko.
- Versi: `versionName 2.0.0-dev` → `2.1.0`, `versionCode 2` → `3`.
  `minSdk 24`, `targetSdk 36` dipertahankan.

## 1. Perubahan per file

### File BARU

| File | Isi |
|---|---|
| `app/src/main/java/com/iyonzkasir/core/FeatureCatalog.kt` | `FeatureDef` (id, judul, deskripsi bahasa pengguna, lapis 1/2/3, configKey) + `FeatureCatalog.all` — **35 fitur**. `isEnabled(featureId, config)` membaca boolean `BusinessConfig` yang sesuai (Lapis 1 selalu `true`); `enabledFeatures(config)`. |
| `app/src/main/java/com/iyonzkasir/core/ProfessionPreset.kt` | `ProfessionId` 8 nilai + `ProfessionPreset` (label, subtitle, emoji, `dashboardCards` 4–6, `defaultPosView`, `sellingStyles`, `featuresOn`, `featuresOptional`, `featuresHidden`, `processLabel`, `terms`) + `ProfessionPresets.forId()`. `MAX_CUSTOM_EXTRA_FEATURES = 5`. |
| `app/src/main/java/com/iyonzkasir/core/LicenseManager.kt` | `LicensePackage` (TRIAL/OFFLINE/ONLINE/PRO, prefix OFF/ON/PRO), `ParsedLicenseKey`, `LicenseInfo`, `LicenseFeature`, `LicenseManager.parseKey/buildKey/computeChecksum/isFeatureAllowed/isExpired/canUseDevice` (kuota default 2 perangkat), trial 20 transaksi. Secret HMAC **hanya placeholder** — lihat §5. |
| `app/src/main/java/com/iyonzkasir/core/OfflineReport.kt` | `CloudMode { OFF, FIREBASE, FILE }` + `fromId`, `DailyReport`, `buildDailySummaryText()` (teks WA ringkas), `buildDailyReportCsv()`, `shouldRemindToSend()` (pengingat jam 21.00), `isWebMenuEnabled(config/mode)`, konstanta `K_LAST_REPORT_SENT`. Tidak ada auto-bot WA. |
| `app/src/main/java/com/iyonzkasir/ui/auth/OnboardingV3Screen.kt` | Onboarding 3 langkah, state Compose lokal, tanpa Firebase/Auth. Langkah 1: 8 kartu profesi besar. Langkah 2: cara jualan per profesi + Nama Toko + Nomor WA. Langkah 3: ringkasan + tombol "MULAI JUALAN". Callback `onFinished(professionId, sellingStyle, storeName, waNumber)`. |
| `app/src/main/java/com/iyonzkasir/ui/auth/LicenseScreen.kt` | Layar aktivasi: input kunci + preview paket/tanggal, tombol Aktivasi, "Coba Gratis 20 Transaksi", "Beli / Upgrade — hubungi penjual via WA" (teks saja, tanpa link/nomor). Callback `onActivated(package)`, `onTrial()`. **Belum dipasang ke route navigasi — lihat §6.** |
| `app/src/main/java/com/iyonzkasir/ui/manage/ShiftCloseReportScreen.kt` | Layar ringkasan tutup shift dari Room lokal + tombol "Kirim Laporan ke Owner" (Share Intent `ACTION_SEND`, teks ringkasan + CSV) + tombol "Buat Backup .iyonz" (memakai `V2BackupHelper`, enkripsi tidak diubah). |

### File DIUBAH (fitur lama dipertahankan)

| File | Perubahan |
|---|---|
| `app/src/main/java/com/iyonzkasir/core/BusinessConfig.kt` | Tambah `BusinessMode.PHARMACY` (Apotek 💊) dan `BUILDING` (Toko Bangunan 🏗️); `fromId` tetap fallback ke `CULINARY_RESTO`. Field baru ber-default aman: `professionId=""`, `cloudMode="FILE"`, `licensePackage="TRIAL"`, `dashboardCards=[]` (kosong = pakai preset), `sellingStyle=""` — semua masuk serialisasi JSON/Firestore dengan default aman. `BusinessConfigPresets.forMode` tambah cabang PHARMACY/BUILDING; `forProfession(preset, existing)` menerapkan preset via **merge** (fitur yang sudah nyala tidak dimatikan diam-diam; `cloudMode`/`licensePackage` dipertahankan); `migrateFromLegacy(config)` hanya mengisi yang kosong. Tidak ada field/fungsi lama yang dihapus atau diganti nama. |
| `app/src/main/java/com/iyonzkasir/core/Access.kt` | Tambah `Role { OWNER, ADMIN, KASIR, DAPUR }` + `RolePolicy` (`canSeeProfit`, `canEditPrice`, `canManageTeam`, `canExportFullBackup`, `canOpenSettings`, `canDeleteOwner()` selalu false, `canDeletePaidTransaction()`, `allowedMenus()`). |
| `app/src/main/java/com/iyonzkasir/core/SessionManager.kt` | Tambah `currentRole`/`roleState`, `setRole()`, `requireOwner()`, `canSeeProfitNow()`, `currentRolePolicy()`, `setRolePolicyFlags()`; peran ditebak saat `loginStaff` (Owner→OWNER, jabatan "dapur"→DAPUR, "admin"→ADMIN, lain→KASIR) dan dipersist. Fungsi lama tidak dihapus. Akun karyawan dibuat offline dengan PIN 4 digit, tanpa email Firebase. |
| `app/src/main/java/com/iyonzkasir/data/repo/PrefRepository.kt` | Tambah key lisensi `K_LICENSE_KEY/PACKAGE/EXPIRY/DEVICE_ID`, `K_TRIAL_TX_COUNT` + `saveLicense/getLicenseInfo/clearLicense/incrementTrialTxCount()`; tambah `K_CLOUD_MODE` + `getCloudMode()/setCloudMode()`. Pola sama seperti key lain di file itu. |
| `app/src/main/java/com/iyonzkasir/MainActivity.kt` | Route baru `onboarding_v3` (instal baru diarahkan ke sana; route lama `auth/business_setup/device_outlet/pin` tetap sebagai fallback). Route baru `manage_shift_report/{shiftId}`. Menu/badge/banner Web digate `isWebMenuEnabled(cfg)`; route `manage_web_store` dibungkus `if` (bila mati tampil placeholder penjelasan). |
| `app/src/main/java/com/iyonzkasir/ui/pos/PosCheckoutScreen.kt` | Chip uang pas (Uang Pas + 5rb/10rb/20rb/50rb/100rb, hanya Tunai, nominal < total disembunyikan), teks kembalian besar, dialog sukses setelah bayar (kembalian besar + tombol "Struk via WhatsApp" 1 tap via Share Intent teks struk + tombol "Selesai" → `onPaid()` lama), area "Tampilkan QRIS Toko" saat metode QRIS (placeholder upload di Pengaturan, tanpa QR palsu). Suara: memakai `AppSound.playSuccess()` yang sudah dibunyikan `PosV2State.submitOrder` — tidak ditambah bunyi kedua. |
| `app/src/main/java/com/iyonzkasir/ui/pos/PosV2Screen.kt` | Flag `isFastSelling` (POS List + mode Gerobakan/Sembako): elemen lebih besar, tombol Lapis 3 disembunyikan di POS (barcode tetap tampil). |
| `app/src/main/java/com/iyonzkasir/ui/home/HomeV2Screen.kt` | Kartu beranda dibatasi maks 6 (`homeDashboardCards = pinnedTiles.take(6)`); tile Web QR + banner pesanan web digate `isWebMenuEnabled(cfg)`. |
| `app/src/main/java/com/iyonzkasir/ui/activity/ActivityHubV2Screen.kt` | Tab "Order Web" digate `isWebMenuEnabled(cfg)`. |
| `app/src/main/java/com/iyonzkasir/ui/manage/ManageHubV2Screen.kt` | Baris "Menu Online & Link Meja" hanya tampil bila `can(WEB_ORDERS) && isWebMenuEnabled(cfg)` — bila mati, baris HILANG, bukan abu-abu. |
| `app/src/main/java/com/iyonzkasir/ui/manage/SettingsAndBackupV2Screen.kt` | Bagian "Mode Cloud": 3 pill Mati / Firebase / File Saja + deskripsi, disimpan via `prefRepo`. |
| `app/src/main/java/com/iyonzkasir/ui/manage/ShiftV2Screen.kt` | Param opsional `onOpenShiftReport: ((ShiftEntity) -> Unit)? = null` (pemanggil lama tetap kompilabel) + tombol "Lihat Laporan & Kirim ke Owner" di dialog rekap shift. |
| `app/src/main/java/com/iyonzkasir/data/remote/SyncCoordinator.kt` | Penjaga di awal `syncAll` (dalam mutex): baca `K_CLOUD_MODE` dari `localPrefDao`; bila OFF atau FILE, langsung `Result.success(SyncSummary(0,0))` tanpa menyentuh Firebase/gateway. |
| `app/build.gradle.kts` | `versionCode 3`, `versionName "2.1.0"`. `minSdk 24`, `targetSdk 36` dipertahankan. |
| `README.md` | Peringatan keamanan di atas isi lama (isi lama dipertahankan). |

### File yang SENGAJA tidak diubah

`NoteImportHelper.kt` (AI Import Nota foto/suara + Gemini key lokal), `ThermalPrinter.kt`,
`ScannerDialog.kt` (CameraX/ML Kit), `V2BackupHelper.kt` (enkripsi `.iyonz`),
`KitchenV2Screen.kt`, `web/index.html`, `firestore.rules`, `google-services.json`,
`debug.keystore` — semua fitur lama tetap ada dan jalan seperti sebelumnya.

**Perbaikan koordinator (di luar 4 modul):** pemetaan onboarding Apotek/Bangunan
di `OnboardingV3Screen.kt` diubah dari `BusinessMode.RETAIL` menjadi
`BusinessMode.PHARMACY` / `BusinessMode.BUILDING`, supaya konsisten dengan mode
baru di `BusinessConfig.kt` (modul onboarding dibuat sebelum mode itu ada).
Juga: direktori `.github/` yang tertinggal karena pola `mv *` tidak mencakup
file dotfile sudah dipindahkan ke tempat yang benar (`.github/workflows/android-build.yml`).

## 2. Mapping profesi vs fitur yang diimplementasikan

Inti (Lapis 1, selalu nyala semua profesi): Jual, Tambah Barang, Terima Bayar
(Tunai + QRIS), Lihat Uang Hari Ini, Struk WA 1 tap, Tunai + Tombol Uang Pas.

| Profesi | Dashboard (maks 4–6 kartu) | POS default | Fitur NYALA utama | Web Menu |
|---|---|---|---|---|
| Gerobakan 🛒 | omzet, antrean, top_produk, shift | Grid | Jual Cepat, nominal bebas, bundling, nomor antrean, voucher, member, shift | SEMBUNYI |
| Sembako 🏪 | omzet, stok_menipis, kasbon, top_produk | List Padat | scan barcode, qty desimal, satuan, grosir, stok menipis, import nota AI, kasbon, open bill | SEMBUNYI |
| Resto / Kafe 🍽️ | omzet, meja_aktif, pesanan_masuk, top_produk, shift | Grid | meja visual, open bill, tiket dapur, board proses, tipe order, pajak | NYALA |
| Retail 👕 | omzet, stok_menipis, kasbon, top_produk | Grid | scan barcode, satuan, grosir, stok menipis, kasbon, member, voucher | SEMBUNYI |
| Laundry / Jasa 🧺 | omzet, pesanan_masuk, siap_diambil, kasbon, shift | List Padat | board proses ("Proses Cucian"), pengingat ambil, qty desimal, kasbon | SEMBUNYI |
| Apotek 💊 | omzet, kadaluarsa, stok_menipis, resep_masuk, shift | List Padat | scan barcode, satuan, stok menipis, kadaluarsa/batch, board proses ("Resep Masuk"), pengingat ambil | SEMBUNYI |
| Toko Bangunan 🏗️ | omzet, proyek_aktif, piutang, stok_menipis, top_produk | List Padat | satuan m/kg/sak/pcs, grosir proyek, piutang proyek, kasbon, pajak | SEMBUNYI |
| Custom ⚙️ | omzet, antrean, top_produk, shift | Grid | = paket Gerobakan + maks 5 fitur Lapis 2 tambahan | OPSIONAL |

Lapis 3 (disembunyikan di awal, via Tambah Fitur): member/poin, voucher/diskon,
pajak, shift + PIN per staf, multi-cabang, web order, laporan lanjutan.
**Aturan ganti profesi:** hanya mengubah preset tampilan/fitur yang nyala —
tidak pernah menghapus, mereset, atau memindahkan data. Data fitur lama tetap
tersimpan dan muncul lagi kalau kembali ke profesi sebelumnya.

## 3. Sistem lisensi / kunci paket (untuk penjual aplikasi)

Tiga paket, satu kunci per pembeli:

| Paket | Prefix | Isi |
|---|---|---|
| Offline | `OFF-` | Semua fitur inti (POS, stok, kasbon, laporan, backup file, struk WA, printer). TANPA web order, sync cloud, multi-cabang cloud, pantau owner. |
| Online | `ON-` | Semua Offline + sync Firebase + web order + pantau owner jarak jauh. |
| Dobel / Pro | `PRO-` | Semua fitur, termasuk multi-cabang cloud. |

Format kunci: `PREFIX-XXXX-XXXX-XXXXXX-XXXXXX`
(bagian tanggal = jumlah hari sejak epoch dalam base36, 6 karakter;
checksum = 6 karakter pertama HMAC-SHA256 atas payload).
Trial: 20 transaksi tanpa kunci, setelah itu minta kunci.
Kuota default: 2 perangkat per kunci. Upgrade: masukkan kunci baru, tanpa reset data.
Kedaluwarsa/blokir: tidak mematikan mendadak di tengah jualan — kunci berlaku
sampai akhir hari kedaluwarsanya; setelah itu aplikasi meminta kunci baru.

### Kunci contoh untuk testing — VALID menurut validator di `LicenseManager.kt`

Kedua kunci di bawah kedaluwarsa **2027-12-31**. Bagian tanggal `000GCF`
(= hari ke-21183) sudah diverifikasi koordinator; checksum diverifikasi agen
lisensi dengan simulasi Python independen terhadap validator yang sama.
**Jangan pakai kunci ini di produksi — ini hanya untuk testing.**

- **Offline:** `OFF-A1B2-C3D4-000GCF-2EC6EA`
- **Online:** `ON-E5F6-G7H8-000GCF-C2A120`
- **Pro (Dobel):** `PRO-I9J0-K1L2-000GCF-3E693E`

Cara aktivasi (setelah `LicenseScreen` dipasang ke navigasi — lihat §6):
buka layar Aktivasi, ketik kunci, tekan Aktivasi. Validator menampilkan paket
dan tanggal berlaku sebelum disimpan. Kunci salah menampilkan pesan yang jelas
(format / prefix / checksum / tanggal).

### ⚠️ PENTING — secret lisensi

`LicenseManager.kt` memakai secret placeholder yang jelas ditandai
`TODO-REPLACE-BEFORE-PRODUCTION-CHANGE-ME`. **Ganti secret ini sebelum
distribusi apa pun, dan simpan secret produksi di luar repo** (jangan commit).
Kunci contoh di atas hanya valid dengan secret placeholder itu — kalau secret
diganti, generate ulang kunci contoh dengan `LicenseManager.buildKey()` /
`generateSampleKeys()`.

## 4. Cara build

### GitHub Actions (cara yang didukung)

Workflow sudah ada: `.github/workflows/android-build.yml`
(`ubuntu-latest`, Temurin Java 17, Gradle 8.14.3, `gradle assembleDebug`).
Push folder ini ke repo (branch `main`) → cek Actions hijau → unduh artifact
`iyonzkasir-debug-apk` (`app/build/outputs/apk/debug/app-debug.apk`).

### Android Studio / lokal

Butuh JDK 17 + Android SDK (compileSdk 36, `minSdk 24`, `targetSdk 36`).
Di folder `kasirneew-v3/`:

```sh
gradle assembleDebug --console=plain
# hasil: app/build/outputs/apk/debug/app-debug.apk
```

Tidak ada dependency baru di v3 — semua memakai dependency yang sudah ada di
`app/build.gradle.kts` (Compose BOM 2024.09.03, Room 2.6.1, CameraX 1.4.2,
ML Kit Barcode 17.3.0, Firebase BOM 33.7.0, WorkManager, OkHttp).

## 5. Cara test

### Onboarding 3 langkah (60 detik, tanpa internet)

1. Instal baru → layar "Kamu jualan apa?" → pilih 1 dari 8 kartu profesi.
2. Pilih cara jualan → isi Nama Toko + Nomor WA (WA opsional) → lanjut.
3. Cek ringkasan (profesi, fitur utama, nama toko, WA) → "MULAI JUALAN" → masuk POS.
   Harusnya sampai transaksi pertama tanpa email, tanpa internet.
   Fallback: tautan "Pakai pengisian lama (2 langkah)" → `business_setup` lama.

### Peran Owner / Admin / Kasir / Dapur

- Owner buat akun karyawan di Tim (nama + PIN 4 digit, offline, tanpa email).
- Login sebagai Kasir: hanya POS + omzet hari ini; tidak ada HPP/untung, tidak
  bisa edit harga, tidak bisa hapus transaksi lunas.
- Login sebagai Dapur: hanya board proses, tidak ada angka uang.
- Owner satu-satunya yang bisa buat/hapus Admin dan ekspor backup penuh.

### Mode offline + laporan ke owner

1. Di Pengaturan → Mode Cloud → pilih **File Saja**.
2. Jualan beberapa transaksi (offline, tanpa internet) → Tutup Shift →
   "Lihat Laporan & Kirim ke Owner".
3. Cek ringkasan (transaksi, omzet, tunai, QRIS, kasbon) → "Kirim Laporan ke
   Owner" → pilih WhatsApp owner → teks ringkas + CSV terkirim.
4. Di HP owner, tap file `.iyonz` (dari "Buat Backup .iyonz") → Import →
   transaksi masuk tanpa dobel (merge berdasarkan UUID transaksi).
5. Pengingat: bila sampai jam 21.00 laporan hari itu belum dikirim, kartu
   pengingat tampil (`shouldRemindToSend`).

### Lisensi

- Tanpa kunci: 20 transaksi trial, setelah itu diminta kunci.
- Masukkan kunci contoh di §3 satu per satu, cek paket yang terdeteksi dan
  tanggal 2027-12-31. Kunci OFF tidak boleh membuka web order / sync cloud;
  kunci PRO membuka semua.
- Ganti paket dengan memasukkan kunci baru — data dan transaksi lama harus
  tetap ada.

### Web Menu toggle

- Pilih profesi Gerobakan/Sembako/Apotek/Bangunan → menu Web QR, Web Store,
  dan tab Order Web harus HILANG total dari Beranda/Kelola/Aktivitas.
- Pilih Resto/Custom → Web Menu muncul seperti sebelumnya.

## 6. Batasan yang diketahui (jujur, belum selesai di v3 ini)

1. **APK belum di-build.** Tidak ada Java/Gradle/Android SDK di VM ini.
   Build pertama wajib lewat GitHub Actions / Android Studio; perbaiki error
   kompilasi yang muncul di sana dulu sebelum klaim apa pun.
2. **`LicenseScreen` belum dipasang ke route navigasi.** Layar dan validator
   sudah ada, tapi belum ada route `license` di `MainActivity.kt` dan belum
   ada penegakan trial (penghitung `TRIAL_TX_COUNT` tersimpan, tapi belum ada
   pemanggil yang menaikkan/memeriksanya saat transaksi lunas). Integrasi ini
   harus dikerjakan sebelum rilis.
3. **Kebijakan peran belum ditegakkan di layar-layar lama.** `RolePolicy` +
   state sesi sudah ada, tapi menu-menu lama belum disembunyikan berdasarkan
   peran. Itu pekerjaan integrasi UI berikutnya.
4. **Fitur tanpa saklar di `BusinessConfig`:** `feature_expiry` (kadaluarsa/
   batch Apotek), `feature_voice_change`, `feature_receipt_whatsapp`,
   `feature_thermal_printer`, `feature_web_order`, `feature_advanced_reports`
   — `FeatureCatalog.isEnabled()` mengembalikan `false` untuk ini sampai
   boolean-nya ditambahkan (misal `enableExpiryTracking`) dan dipetakan di
   `isEnabled` + `applyFeatureOn`. Dampak nyata: preset Apotek menyalakan
   `feature_expiry` di data preset, tapi gate `isEnabled` belum membukanya.
5. **Dua sumber kebenaran untuk Web Menu:** `ProfessionPreset.featuresHidden`
   (data preset) vs `OfflineReport.isWebMenuEnabled()` (logika berbasis mode:
   true hanya Resto + Custom). Keduanya konsisten dalam praktik sekarang,
   tapi idealnya disatukan ke satu sumber (preset) di iterasi berikutnya.
6. **Default Mode Cloud tidak seragam:** `BusinessConfig.cloudMode` default
   `"FILE"`, sedangkan `OfflineReport.CloudMode.fromId("")` default FIREBASE
   (sengaja, supaya pengguna lama tidak berubah perilaku). Instal baru
   mengikuti `BusinessConfig` (FILE); pengguna lama yang key-nya kosong
   mengikuti FIREBASE sampai mereka mengubahnya di Pengaturan.
7. **Alur tamu murni belum diuji ujung-ke-ujung:** `OnboardingV3Screen.onFinished`
   mengasumsikan `SessionManager.businessId` sudah terisi dari alur
   `AuthEntryScreen` normal. Bila kosong, ada fallback yang menyimpan preset +
   nama/WA ke `PrefRepository` lalu navigasi ke `main`, tapi `MainShell` bisa
   memantulkan ke `pin` karena belum ada staf yang login. Putuskan sebelum
   rilis apakah tamu offline murni diarahkan ke `business_setup` saja.
8. **Perubahan alur checkout:** tombol Bayar kini menampilkan dialog sukses
   dulu (kembalian besar + "Struk via WhatsApp") sebelum `onPaid()` ke layar
   sukses lama. Uji alur ini, jangan anggap sama persis dengan v2.0.
9. **Suara kembalian:** memakai bunyi sukses yang sudah ada di
   `PosV2State.submitOrder`; tidak ada bunyi khusus nominal kembalian.
10. **Keamanan sebelum distribusi publik (WAJIB):** hapus `app/google-services.json`
    dan `app/debug.keystore` dari repo publik, rotasi key Firebase, ganti
    `LICENSE_SECRET` placeholder, dan buat signing Release yang benar.
    Jangan distribusikan APK Debug sebagai rilis.
11. **Tidak ada auto-bot WA background.** Pengiriman laporan ke owner sengaja
    1 tap via Share Intent — WA pribadi tidak bisa auto-kirim di background.
    Pengingat jam 21.00 hanya pengingat, bukan pengiriman otomatis.
12. **Tidak ada test otomatis baru.** Tidak ada unit test untuk validator kunci,
    preset, atau merge import di v3 ini — tambahkan sebelum rilis bila memungkinkan.
