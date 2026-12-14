# Siklus 2: Audit Kontrol Wajib, Analisis Statis, dan Catatan Kompromi

**Mata Kuliah:** Keamanan Informasi (PBL Terintegrasi)  
**Proyek:** Bombom Bakery Management System  
**Kelompok:** Kelompok 3, Program Studi Teknik Komputer dan Jaringan, Jurusan Teknik Informatika dan Komputer, Politeknik Negeri Ujung Pandang  
**Gerbang Evaluasi:** G3 dan G4 (Siklus 2: Membangun Aman)  
**Peran Siklus 2:** Muh. Wahyu Aditya H. (Penguji dan Insinyur), Aisyah (Analis), Andi Sulistiani Kamil (Arsitek)

---

## 2.1 Audit Tujuh Area Kontrol Wajib Aplikasi Mobile
Pemeriksaan dilakukan langsung pada kode sumber backend Laravel 13 dan aplikasi Android Kotlin mengacu pada tujuh area kontrol wajib aplikasi mobile dalam Panduan Mahasiswa.

| No | Area Kontrol Wajib | Implementasi pada Bombom Bakery | Berkas Kode Acuan | Status Verifikasi |
| :--- | :--- | :--- | :--- | :--- |
| 1 | Rahasia | Berkas `.env`, `google-services.json`, `firebase-credentials.json`, direktori `backend/storage/app/firebase/`, dan berkas keystore diblokir oleh `.gitignore`. Tidak ada kata sandi atau kunci privat yang ditanam langsung pada kode Android maupun backend. | `.gitignore`, `backend/.env.example` | Terverifikasi melalui `gitleaks 8.30.1` (0 kebocoran pada 9 commit). |
| 2 | Autentikasi dan Otorisasi | Login utama memakai Firebase Authentication yang diverifikasi tanda tangan JWT-nya oleh `FirebaseAuthService`. Otorisasi peran ditegakkan di server melalui middleware `auth:sanctum` dan `role:superadmin` (`EnsureRole.php`, menolak HTTP 403). Harga lima saluran dan validasi varian aktif/tidak terhapus diperiksa di `OrderController.php`. Pembatasan laju login (`throttle:login`) diatur 5 percobaan per menit per kombinasi email dan IP serta 15 percobaan per menit per IP. | `backend/routes/api.php`, `AuthController.php`, `FirebaseAuthService.php`, `EnsureRole.php`, `OrderController.php`, `AppServiceProvider.php` | Terverifikasi melalui `php artisan test` (11 dari 11 skenario lulus, 122 assertions). |
| 3 | Komunikasi | Konfigurasi jaringan utama (`src/main/res/xml/network_security_config.xml`) menetapkan `cleartextTrafficPermitted="false"`. Pada build rilis, `TokenManager.getBaseUrl()` mengunci alamat tujuan ke `BuildConfig.API_BASE_URL` berbasis HTTPS dan menonaktifkan pengubahan URL debug. | `android/app/build.gradle.kts`, `network_security_config.xml`, `TokenManager.kt` | Terverifikasi pada manifest terkompilasi APK rilis melalui `jadx` dan `aapt2`. |
| 4 | Penyimpanan | Token sesi Sanctum, identitas pengguna, dan peran disimpan menggunakan `EncryptedSharedPreferences` dengan `MasterKey` skema AES256-GCM (kunci dienkripsi AES256-SIV, nilai dienkripsi AES256-GCM) berbasis Android Keystore. Seluruh data sesi dihapus melalui `clearSession()` saat logout atau saat menerima status HTTP 401. `HttpLoggingInterceptor` tidak aktif pada rilis dan menyensor header `Authorization` pada mode debug. | `TokenManager.kt`, `ApiClient.kt` | Terverifikasi pada inspeksi kode dan hasil dekompilasi APK. |
| 5 | Permukaan Serangan | Manifest hanya meminta izin jaringan (`INTERNET`) tanpa izin sensitif seperti lokasi, kontak, kamera, atau penyimpanan eksternal bebas. Flag `android:allowBackup="false"` aktif, seluruh Activity internal selain `LoginActivity` memakai `android:exported="false"`, serta build rilis mengaktifkan `isDebuggable=false`, `isMinifyEnabled=true`, dan `isShrinkResources=true` (R8). | `AndroidManifest.xml`, `android/app/build.gradle.kts`, `proguard-rules.pro` | Terverifikasi pada berkas APK terkompilasi menggunakan `aapt2` dan `jadx`. |
| 6 | Pembaruan (Dependensi) | Audit kerentanan dependensi backend dijalankan menggunakan `composer audit`. Pada pemeriksaan awal ditemukan 24 advisory kerentanan pada 7 paket. Seluruh paket yang terdampak kemudian diperbarui melalui `composer update` sehingga hasil audit ulang mencapai 0 kerentanan. Pustaka Android di `libs.versions.toml` menggunakan versi stabil terkini (AGP 9.3.3, Firebase BoM 34.10.0, Retrofit 2.11.0, OkHttp 4.12.0, Security Crypto 1.1.0). | `backend/composer.json`, `backend/composer.lock`, `android/gradle/libs.versions.toml` | Terverifikasi melalui `composer audit` sebelum dan sesudah pembaruan serta `php artisan test`. |
| 7 | Deteksi (Logging) | Seluruh peristiwa autentikasi gagal, penolakan token Firebase, akses ditolak (HTTP 403), perubahan harga saluran, koreksi stok manual, pembatalan pesanan, penghapusan produk/varian, ekspor Excel, dan pengelolaan akun dicatat pada tabel `security_audit_logs` dan dapat dipantau oleh Superadmin melalui layar Log Keamanan Terbaru. | `SecurityAuditLog.php`, seluruh Controller API, `AuditLogsAdapter.kt` | Terverifikasi melalui `php artisan test` dan pengecekan rute `/api/audit-logs`. |

---

## 2.2 Hasil Pemindaian Statis Otomatis dan Perbaikan Temuan

### 2.2.1 Pemindaian Riwayat Git dengan Gitleaks
Pemindaian dijalankan pada seluruh riwayat repositori menggunakan `gitleaks 8.30.1` dengan perintah:

```powershell
gitleaks detect --source . --verbose --no-banner --report-format json --report-path docs/security/evidence/gitleaks_report.json
```

Hasil aktual yang tercatat pada [gitleaks_scan.txt](evidence/gitleaks_scan.txt) dan [gitleaks_report.json](evidence/gitleaks_report.json):
- Jumlah commit dipindai: 9 commit (dari commit awal `4b2f51a` hingga commit `83a819b`).
- Total volume data dipindai: 1.610.294 byte (1,61 MB) dalam waktu 2,57 detik.
- Jumlah temuan rahasia bocor: 0 (`no leaks found`).

### 2.2.2 Audit Kerentanan Dependensi Backend dengan Composer Audit
Pada pemeriksaan awal (Kondisi Sebelum, tersimpan pada [composer_audit_before.txt](evidence/composer_audit_before.txt)), perintah `composer audit` menemukan **24 advisory kerentanan keamanan pada 7 paket** dengan rincian tingkat keparahan 2 High, 18 Medium, dan 4 Low:
- `laravel/framework`: 12 advisory (versi lama `v13.43.0`)
- `league/commonmark`: 3 advisory (versi lama `2.10.7`)
- `guzzlehttp/guzzle`: 2 advisory (versi lama `8.6.0`)
- `nesbot/carbon`: 2 advisory (versi lama `3.15.1`)
- `symfony/mailer`: 2 advisory (versi lama `v8.1.10`)
- `symfony/routing`: 2 advisory (versi lama `v8.1.11`)
- `symfony/http-kernel`: 1 advisory (versi lama `v8.1.11`)

**Tindakan Perbaikan yang Dilakukan:**
1. Memperbarui 44 paket melalui `composer update`, termasuk `laravel/framework` ke `v13.46.0`, `guzzlehttp/guzzle` ke `8.7.0`, `league/commonmark` ke `2.10.12`, `nesbot/carbon` ke `3.15.2`, `firebase/php-jwt` ke `v7.3.0`, `kreait/firebase-php` ke `8.8.0`, dan komponen `symfony/*` ke `v8.2.1`.
2. Memperkuat `RateLimiter::for('login')` di `backend/app/Providers/AppServiceProvider.php` dengan menambahkan batas kedua sebesar 15 percobaan per menit per alamat IP di samping batas 5 percobaan per menit per kombinasi email dan IP, guna mencegah percobaan login lintas email dari satu alamat IP.

**Hasil Verifikasi Ulang (Kondisi Sesudah):**
- Hasil `composer audit` pada [composer_audit_after.txt](evidence/composer_audit_after.txt): `No security vulnerability advisories found` (turun dari 24 advisory menjadi 0).
- Hasil pengujian regresi `php artisan test`: seluruh 11 skenario pengujian (122 assertions) lulus dalam 1,19 detik tanpa kerusakan fungsi.

### 2.2.3 Analisis Statis Berkas APK dengan aapt2 dan jadx
Perbandingan dilakukan terhadap berkas kompilasi `android/app/build/outputs/apk/debug/app-debug.apk` dan `android/app/build/outputs/apk/release/app-release-unsigned.apk` menggunakan `aapt2` (Android Build Tools 36.0.0) serta `jadx 1.5.7`. Bukti lengkap tersimpan pada [aapt2_release_manifest.txt](evidence/aapt2_release_manifest.txt) dan [jadx_apk_comparison.txt](evidence/jadx_apk_comparison.txt).

| Parameter Analisis Statis APK | APK Debug (`app-debug.apk`) | APK Rilis (`app-release-unsigned.apk`) | Keterangan Evaluasi |
| :--- | :--- | :--- | :--- |
| Ukuran berkas APK | 11,60 MB | 3,29 MB | Menyusut 71,6% akibat R8 minify dan shrinkResources. |
| Jumlah berkas DEX | 16 berkas DEX | 1 berkas DEX | Kode tak terpakai dibersihkan dan digabung oleh R8. |
| Kelas terbaca di `com/bombombakery/app` | 204 kelas utuh (termasuk `ApiClient`, `AuthApi`, `BuildConfig`) | 8 kelas (hanya `BombomApp`, `R`, dan 6 Activity manifest) | Seluruh kelas logika bisnis, repository, ViewModel, dan jaringan ter-obfuscate. |
| Flag `android:debuggable` | `true` (`application-debuggable`) | `false` (tidak ada) | Memenuhi SR-10 dan OWASP M7. |
| Flag `android:allowBackup` | `false` | `false` | Memenuhi SR-10 dan OWASP M9. |
| `network_security_config.xml` | `cleartextTrafficPermitted="true"` | `cleartextTrafficPermitted="false"` | Memenuhi SR-01 dan OWASP M5. |
| Activity internal `exported` | `false` (kecuali `LoginActivity`) | `false` (kecuali `LoginActivity`) | Memenuhi SR-10 dan OWASP M8. |
| Alamat HTTP lokal (`http://10.0.2.2:8000`) | Ditemukan (1 referensi) | 0 referensi (berganti HTTPS rilis) | URL pengembangan tidak bocor ke build rilis. |
| Pencarian pola kunci privat dan password seed | 0 temuan | 0 temuan | Tidak ada kredensial ditanam di APK. |
| Indikasi string `service_account` | 0 temuan | 1 temuan pada `defpackage/cs0.java` | Diverifikasi manual sebagai konstanta internal SDK Google Play Services (`google_auth_service_accounts`), berstatus **Positif Palsu**. |

---

## 2.3 Catatan Kompromi (Trade-off) Keamanan dan Kemudahan Penggunaan
Dalam merancang dan memasang kontrol keamanan pada aplikasi operasional UMKM, kelompok kami mencatat lima keputusan kompromi teknis beserta alasan dan mitigasinya:

1. **Pemisahan HTTP pada Debug dibandingkan HTTPS Wajib pada Rilis.**  
   Penggunaan sertifikat TLS valid pada jaringan lokal pengembangan menyulitkan proses pengujian harian di emulator maupun HP fisik. Komprominya adalah mengizinkan lalu lintas HTTP khusus pada varian `debug` (dengan pengubah URL server di layar login), sedangkan varian `release` secara mutlak menolak HTTP (`cleartextTrafficPermitted="false"`) dan mengunci alamat server ke HTTPS melalui `BuildConfig`.
2. **Masa Berlaku Token Sesi 24 Jam (`1440` Menit) dibandingkan Durasi Sangat Pendek.**  
   Token yang kedaluwarsa setiap 15 atau 30 menit akan mengganggu staf kasir Bombom Bakery yang melayani pembeli sepanjang hari. Sebagai kompromi, masa berlaku token Sanctum ditetapkan 24 jam agar cukup untuk satu hari kerja penuh, namun diimbangi dengan penyimpanan terenkripsi Android Keystore (AES-256-GCM) serta pencabutan otomatis seluruh token apabila akun dinonaktifkan oleh Superadmin.
3. **Arsitektur Hybrid Laravel + MySQL + Firebase Auth dibandingkan Firebase Realtime Database Murni.**  
   Memelihara backend Laravel dan MySQL menambah kebutuhan deployment server saat masuk tahap produksi dibandingkan memakai BaaS murni. Namun kompromi ini diambil karena pencatatan stok tiga angka membutuhkan transaksi basis data atomik (`lockForUpdate`), validasi harga lima kanal di server, pembuatan berkas `.xlsx` empat lembar kerja, serta pencatatan audit log yang terpusat.
4. **Keberadaan Sakelar `AUTH_PASSWORD_LOGIN_ENABLED` pada Endpoint `/api/login`.**  
   Menghapus endpoint `/api/login` sepenuhnya akan menyulitkan pengujian otomatis API tanpa bergantung pada jaringan internet Firebase. Komprominya, endpoint tetap tersedia untuk lingkungan uji lokal, tetapi dilengkapi sakelar lingkungan `AUTH_PASSWORD_LOGIN_ENABLED=false` yang menolak seluruh permintaan ke `/api/login` dengan status HTTP 403 pada lingkungan produksi dan mencatatnya pada audit log.
5. **Batas Rate Limiting Berlapis pada Login (`5/menit` per `email|ip` dan `15/menit` per IP).**  
   Membatasi terlalu ketat murni per IP (misalnya 3 percobaan per menit per IP) berisiko memblokir seluruh 6 staf outlet yang berbagi satu koneksi Wi-Fi apabila satu staf salah mengetik kata sandi. Oleh karena itu diterapkan batas berlapis: 5 percobaan per menit untuk setiap kombinasi email dan IP, ditambah pengaman kedua 15 percobaan per menit per alamat IP untuk meredam percobaan penebakan lintas akun.
