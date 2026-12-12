# Siklus 1: Persyaratan Keamanan Terukur, Pemetaan Backlog, dan Kerangka Presentasi

**Mata Kuliah:** Keamanan Informasi (PBL Terintegrasi)  
**Proyek:** Bombom Bakery Management System  
**Kelompok:** Kelompok 3, Program Studi Teknik Komputer dan Jaringan, Jurusan Teknik Informatika dan Komputer, Politeknik Negeri Ujung Pandang  
**Gerbang Evaluasi:** G2 (Penutup Siklus 1: Merancang Aman)  
**Dokumen Rujukan:** [03_stride_dan_matriks_risiko.md](03_stride_dan_matriks_risiko.md) serta Lampiran D dan E Panduan Mahasiswa

---

## 1.1 Daftar Persyaratan Keamanan Terukur (SR-01 sampai SR-12)
Penyusunan persyaratan keamanan berikut mengacu pada format Lampiran E Panduan Mahasiswa. Setiap persyaratan dirumuskan secara spesifik agar dapat diuji status keberhasilannya (lulus atau gagal) pada Siklus 2 dan Siklus 3.

| ID | Uraian Persyaratan Keamanan | Ancaman Terkait | Acuan OWASP MASVS v2.1 | Metode Verifikasi |
| :--- | :--- | :--- | :--- | :--- |
| SR-01 | Aplikasi Android versi rilis wajib mengirim seluruh permintaan API melalui HTTPS/TLS dan menolak lalu lintas HTTP tidak terenkripsi (`cleartextTrafficPermitted="false"`). | T-04, T-07 | MASVS-NETWORK | Eksperimen E1 menggunakan Wireshark/mitmproxy (target 0 dari 3 percobaan payload terbaca pada Kondisi B) dan analisis MobSF. |
| SR-02 | Endpoint `/api/auth/firebase-login` wajib memverifikasi tanda tangan Firebase ID Token (JWT) di server dan menolak akun berstatus `is_active=false`. Endpoint `/api/login` wajib dapat dimatikan pada mode produksi melalui `AUTH_PASSWORD_LOGIN_ENABLED=false` (respons HTTP 403). | T-02, T-11 | MASVS-AUTH | Eksperimen E2 serta pengujian otomatis `php artisan test` pada `BakeryApiTest.php`. |
| SR-03 | Seluruh endpoint khusus Superadmin (`/api/reports/summary`, `/api/reports/export`, `/api/audit-logs`, `/api/users`, serta pembuatan/pembaruan `/api/channels`) wajib menolak token milik akun `admin` dengan kode status HTTP 403. | T-01, T-11 | MASVS-AUTH | Eksperimen E2 (3 kali percobaan akses lintas peran, target 0 dari 3 berhasil) dan `php artisan test`. |
| SR-04 | Endpoint autentikasi (`/api/login` dan `/api/auth/firebase-login`) wajib membatasi permintaan maksimal 5 kali per menit (`throttle:login`), sedangkan endpoint operasional maksimal 120 kali per menit (`throttle:api`), dengan penolakan berkode HTTP 429. | T-01, T-10 | MASVS-AUTH | Eksperimen E2 dengan mengirim lebih dari 5 percobaan login gagal dalam satu menit dan memeriksa kemunculan status HTTP 429. |
| SR-05 | Token sesi Laravel Sanctum wajib memiliki masa berlaku maksimal 24 jam (`1440` menit), dihapus saat pengguna keluar (logout), dan seluruh token aktif milik akun wajib dicabut otomatis ketika akun dinonaktifkan oleh Superadmin. | T-02, T-12 | MASVS-AUTH, MASVS-STORAGE | Pemeriksaan konfigurasi `config/sanctum.php`, kode `UserController.php`, Eksperimen E2, dan `php artisan test`. |
| SR-06 | Endpoint pembuatan pesanan (`POST /api/orders`) wajib mengabaikan harga yang dikirim dari klien, menghitung harga satuan langsung dari tabel `channel_prices` di server, serta menolak `variant_id` nonaktif atau berstatus SoftDeleted dengan kode HTTP 422. | T-03 | MASVS-CODE | Eksperimen E2 dengan mengirim payload harga palsu serta varian terhapus (target 0 dari 3 diterima) dan `php artisan test`. |
| SR-07 | Seluruh proses pengubahan stok (konfirmasi, penyelesaian, pembatalan, pencatatan produksi, dan penyesuaian manual) wajib dijalankan dalam `DB::transaction()` menggunakan `lockForUpdate()`, menolak pesanan melebihi stok tersedia (HTTP 422), dan mencegah pemotongan stok ganda (idempotensi). | T-03, T-05 | MASVS-CODE | Pengujian otomatis `php artisan test` pada fungsi uji alokasi stok, idempotensi, pembatalan, dan stok tidak mencukupi. |
| SR-08 | Repositori Git dan berkas APK tidak boleh memuat berkas atau kunci rahasia (`.env`, `firebase-credentials.json`, `google-services.json`, private key, dan keystore rilis). | T-08 | MASVS-STORAGE, MASVS-CRYPTO | Eksperimen E3 menggunakan `gitleaks detect` pada keseluruhan riwayat Git (target 0 temuan rahasia) dan pemeriksaan `.gitignore`. |
| SR-09 | Token sesi di perangkat Android wajib disimpan menggunakan `EncryptedSharedPreferences` berbasis Android Keystore (AES-256-GCM) dan dihapus saat logout. Pencatatan log HTTP (`HttpLoggingInterceptor`) tidak boleh aktif pada versi rilis serta wajib menyensor header `Authorization` pada versi debug. | T-09 | MASVS-STORAGE, MASVS-CRYPTO | Eksperimen E3 (pemeriksaan penyimpanan lokal dan `adb logcat`) serta Checklist 15 Butir nomor 2, 3, dan 11. |
| SR-10 | Build rilis Android wajib mengaktifkan `isDebuggable=false`, `isMinifyEnabled=true`, `isShrinkResources=true` (R8), `android:allowBackup="false"`, izin minimal (`INTERNET`), serta mengatur `android:exported="false"` pada seluruh Activity internal selain `LoginActivity`. | T-09, T-12 | MASVS-PLATFORM, MASVS-RESILIENCE | Eksperimen E3 menggunakan `MobSF` dan `jadx` pada APK rilis serta Checklist 15 Butir nomor 4, 7, 9, dan 15. |
| SR-11 | Server wajib mencatat peristiwa keamanan dan tindakan sensitif (`login_failed`, `firebase_login_failed`, `access_denied`, `price_updated`, `stock_adjusted`, `order_cancelled`, `product_deleted`, `variant_deleted`, `report_exported`, `user_created`, dan `user_updated`) ke tabel `security_audit_logs` yang hanya dapat diakses Superadmin. | T-06 | MASVS-AUTH | Eksperimen E2 dengan memeriksa catatan log di basis data serta tampilan menu Log Keamanan di akun Superadmin, ditambah `php artisan test`. |
| SR-12 | Masukan API wajib divalidasi di sisi server; unggahan foto produk dan varian wajib dibatasi pada format gambar sah (`jpg`, `jpeg`, `png`, `webp`) dengan ukuran maksimal 2 MB serta tidak dieksekusi sebagai skrip server. | T-10 | MASVS-CODE | Pengujian `php artisan test` pada fungsi uji unggah gambar produk dan uji pengiriman berkas non-gambar (harus ditolak HTTP 422). |

---

## 1.2 Matriks Ketertelusuran dan Integrasi ke Backlog Produk
Tabel berikut memetakan hubungan antara persyaratan keamanan, berkas kode implementasi pada repositori `bombom-bakery-pbl`, nomor commit acuan, serta status pengerjaannya.

| ID | Ringkasan Kontrol | Berkas Implementasi pada Repositori | Commit Acuan | Status di Backlog |
| :--- | :--- | :--- | :--- | :--- |
| SR-01 | HTTPS rilis dan pemblokiran HTTP cleartext | `android/app/src/main/res/xml/network_security_config.xml`, `android/app/build.gradle.kts` | `61c9450`, `40427d6` | Terpasang, menunggu pembuktian E1 di Siklus 3 |
| SR-02 | Verifikasi JWT Firebase dan kontrol endpoint `/api/login` | `backend/app/Services/FirebaseAuthService.php`, `backend/app/Http/Controllers/Api/AuthController.php` | `4dab516` | Terpasang dan lulus uji otomatis |
| SR-03 | Middleware RBAC `role:superadmin` (HTTP 403) | `backend/routes/api.php`, `backend/app/Http/Middleware/EnsureRole.php` | `61c9450`, `4dab516` | Terpasang dan lulus uji otomatis |
| SR-04 | Rate limiter `throttle:login` dan `throttle:api` | `backend/routes/api.php`, `backend/app/Providers/AppServiceProvider.php` | `61c9450` | Terpasang, menunggu pembuktian E2 di Siklus 3 |
| SR-05 | Token Sanctum TTL 24 jam dan pencabutan otomatis | `backend/config/sanctum.php`, `backend/app/Http/Controllers/Api/UserController.php` | `4dab516` | Terpasang dan lulus uji otomatis |
| SR-06 | Perhitungan harga di server dan penolakan varian terhapus | `backend/app/Http/Controllers/Api/OrderController.php`, `backend/app/Models/ProductVariant.php` | `4dab516` | Terpasang dan lulus uji otomatis |
| SR-07 | Transaksi stok atomik (`lockForUpdate`) dan idempotensi | `backend/app/Services/StockService.php` | `61c9450` | Terpasang dan lulus uji otomatis |
| SR-08 | Pemblokiran berkas rahasia melalui `.gitignore` | `.gitignore`, `backend/.env.example` | `1968c6c`, `4dab516` | Terpasang, menunggu pemindaian `gitleaks` di Siklus 2 |
| SR-09 | Android Keystore AES-256-GCM dan penyensoran Logcat | `android/app/src/main/java/com/bombombakery/app/core/security/TokenManager.kt`, `android/app/src/main/java/com/bombombakery/app/core/network/ApiClient.kt` | `61c9450` | Terpasang, menunggu verifikasi MobSF dan Logcat |
| SR-10 | Hardening rilis R8, `allowBackup=false`, `exported=false` | `android/app/build.gradle.kts`, `android/app/src/main/AndroidManifest.xml` | `61c9450`, `40427d6` | Terpasang, menunggu pemindaian MobSF dan jadx |
| SR-11 | Pencatatan `SecurityAuditLog` dan tampilan Superadmin | `backend/app/Models/SecurityAuditLog.php`, seluruh Controller API, `AuditLogsAdapter.kt` | `4dab516`, `40427d6` | Terpasang dan lulus uji otomatis |
| SR-12 | Validasi masukan dan pembatasan unggah foto | `backend/app/Http/Controllers/Api/ProductController.php`, `ProductImageHelper.kt` | `4dab516`, `40427d6` | Terpasang dan lulus uji otomatis |

---

## 1.3 Kerangka Presentasi Singkat Siklus 1 (Durasi 5 Menit)
Mengacu pada target keluaran Siklus 1 di Minggu 5 (Gerbang G2), berikut pembagian 5 slide presentasi singkat untuk ketiga anggota Kelompok 3:

| Slide | Pokok Bahasan | Pembicara (Peran Siklus 1) | Alokasi Waktu | Materi yang Disampaikan |
| :--- | :--- | :--- | :--- | :--- |
| 1 | Gambaran Produk dan Insiden Cermin | Muh. Wahyu Aditya H. (Analis) | 1 menit | Arsitektur singkat Bombom Bakery serta pembelajaran dari insiden kebocoran 72.000 foto Firebase lama dan 1,1 juta pesan API pada aplikasi Tea (Juli 2025). |
| 2 | DFD, Batas Kepercayaan, dan Aset Kritis | Muh. Wahyu Aditya H. (Arsitek) | 1 menit | Diagram aliran data pada 3 batas kepercayaan (TB-1 Android, TB-2 Firebase, TB-3 Laravel dan MySQL) serta aset paling sensitif (token sesi, rahasia server, laporan keuangan, dan harga lima kanal). |
| 3 | Hasil Model Ancaman STRIDE dan Matriks 5x5 | Aisyah (Insinyur) | 1 menit | Sebaran 12 ancaman (7 Kritis, 2 Tinggi, 3 Sedang), dengan fokus pada risiko tertinggi: penyadapan HTTP (T-07), kebocoran rahasia repositori (T-08), dan pelanggaran hak akses Admin ke Superadmin (T-11). |
| 4 | Daftar 12 Persyaratan Keamanan dan Backlog | Aisyah (Insinyur) | 1 menit | Pemetaan SR-01 sampai SR-12 beserta lokasinya pada berkas kode Android dan Laravel. |
| 5 | Rencana Verifikasi dan Pengujian Siklus Lanjutan | Andi Sulistiani Kamil (Penguji) | 1 menit | Rencana pembuktian setiap persyaratan melalui pemindaian statis (gitleaks, MobSF) dan 3 eksperimen wajib (E1, E2, dan E3) pada Siklus 2 dan 3. |

---

## 1.4 Status Kelengkapan Gerbang G1 dan G2
- Analisis Insiden Cermin (2 sampai 3 halaman) dengan 6 sumber referensi: selesai pada [01_insiden_cermin_dan_kotak_kasus.md](01_insiden_cermin_dan_kotak_kasus.md).
- Kotak Kasus 1 halaman beserta diagram jalur serangan dan 5 pertanyaan diskusi: selesai pada [01_insiden_cermin_dan_kotak_kasus.md](01_insiden_cermin_dan_kotak_kasus.md).
- DFD produk, 3 batas kepercayaan, dan 8 aset kritis: selesai pada [02_dfd_dan_inventaris_aset.md](02_dfd_dan_inventaris_aset.md).
- Tabel ancaman STRIDE (12 ancaman) dan Matriks Risiko 5x5: selesai pada [03_stride_dan_matriks_risiko.md](03_stride_dan_matriks_risiko.md).
- Daftar 12 persyaratan keamanan terukur (SR-01 sampai SR-12) dan pemetaan backlog: selesai pada dokumen ini.
- Review rancangan silang antar grup di kelas: dijadwalkan mengikuti sesi kelas.
