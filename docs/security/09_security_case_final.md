# Security Case: Bombom Bakery Management System

**Mata Kuliah:** Keamanan Informasi (PBL Terintegrasi: Amankan Produkmu Sendiri)  
**Institusi:** Program Studi Teknik Komputer dan Jaringan, Jurusan Teknik Informatika dan Komputer, Politeknik Negeri Ujung Pandang  
**Kelompok:** Kelompok 3  
- Muh. Wahyu Aditya H. (47124070)  
- Aisyah (47124071)  
- Andi Sulistiani Kamil (47124055)  

**Repositori Produk:** `https://github.com/muhwahyuadityah/bombom-bakery-pbl`  
**Versi Acuan:** Kondisi A (Baseline `61c9450` / APK Debug HTTP) dibandingkan dengan Kondisi B (Branch `main` commit `10e8830` dan setelahnya / APK Rilis `app-release-unsigned.apk`)

---

## 1. Ringkasan Eksekutif dan Klaim Utama

### 1.1 Konteks Operasional Produk
Bombom Bakery Management System adalah aplikasi Android operasional internal untuk mitra UMKM Bombom Bakery (6 staf operasional dan 1 pemilik) guna mencatat pesanan lintas lima saluran penjualan (Outlet Kasir, WhatsApp, GoFood, GrabFood, ShopeeFood), mengelola stok tiga angka sepuluh varian Roti Bombom, mencatat pengeluaran harian, serta menghasilkan laporan keuangan dalam format Microsoft Excel (`.xlsx`) empat lembar kerja. Sistem menerapkan arsitektur hybrid yang memadukan aplikasi Android (Kotlin, Material 3, Android Keystore), layanan autentikasi Google Firebase Authentication, serta server backend Laravel 13 REST API dan basis data MySQL (`bombom_bakery`).

### 1.2 Klaim Utama (Top-Level Claim)
> **Klaim Utama:** Bombom Bakery Management System versi diperkuat (Kondisi B) cukup aman untuk digunakan oleh pemilik (Superadmin) dan enam staf operasional (Admin) Bombom Bakery dalam pencatatan pesanan, inventaris, dan pelaporan keuangan internal apabila dijalankan melalui server produksi berbasis HTTPS/TLS dengan konfigurasi rilis yang telah ditetapkan.

Klaim utama ini tidak berdiri atas asumsi, melainkan diturunkan menjadi lima sub-klaim terukur (`SC-01` sampai `SC-05`), masing-masing didukung oleh argumen kontrol kode, bukti empiris dari eksperimen kondisi A dibandingkan kondisi B (masing-masing minimal 3 kali pengulangan), pemindaian statis, audit dependensi, serta pengakuan risiko residual secara terbuka.

---

## 2. Struktur Argumen Security Case (Sub-Klaim, Argumen, Bukti, dan Risiko Residual)

| ID | Sub-Klaim | Argumen (Kontrol yang Dipasang) | Bukti Empiris dan Verifikasi | Risiko Residual dan Tingkatnya |
| :--- | :--- | :--- | :--- | :--- |
| **SC-01** | **Kerahasiaan Data dalam Perjalanan:** Kredensial login, token `Bearer`, dan data laporan keuangan tidak dapat disadap dalam bentuk teks polos saat melintasi jaringan pada versi rilis. | Konfigurasi `android/app/src/main/res/xml/network_security_config.xml` menetapkan `cleartextTrafficPermitted="false"`, `TokenManager.getBaseUrl()` mengunci URL ke `BuildConfig.API_BASE_URL` (HTTPS) pada build rilis, dan `OkHttpClient` memakai validasi sertifikat TLS standar tanpa bypass. | **Eksperimen E1:** Kondisi A (HTTP port 8000) terbaca **3/3** percobaan (password, header Bearer, dan JSON laporan tampil polos pada `e1_http_vs_tls_sample.pcap`). Kondisi B (HTTPS/TLSv1.3 port 8443) terbaca **0/3** percobaan. Analisis `jadx` memverifikasi `cleartextTrafficPermitted="false"` pada APK rilis. | Serangan MITM dengan pemasangan sertifikat CA palsu pada perangkat yang telah di-root atau pengguna secara sadar memakai APK Debug pada Wi-Fi publik (**Rendah**, skor 4). |
| **SC-02** | **Kepatuhan Otorisasi (RBAC), Anti Brute-Force, dan Pencabutan Sesi:** Hanya pengguna terautentikasi aktif dengan peran sah yang dapat mengakses fitur sensitif, percobaan login berulang diblokir otomatis, dan akses mantan staf langsung berhenti saat dinonaktifkan. | Verifikasi JWT Firebase di server (`FirebaseAuthService.php`), middleware `auth:sanctum` dan `role:superadmin` (`EnsureRole.php`), rate limiter berlapis `throttle:login` (`5/menit` per email dan IP serta `15/menit` per IP pada `AppServiceProvider.php`), masa berlaku token 24 jam (`config/sanctum.php`), penghapusan token otomatis saat penonaktifan user (`UserController.php`), dan sakelar `AUTH_PASSWORD_LOGIN_ENABLED=false` untuk produksi. | **Eksperimen E2:** E2.1 akses lintas peran Admin ke 4 endpoint Superadmin menghasilkan **0/3** berhasil (12/12 ditolak `HTTP 403`). E2.2 uji brute-force 7 percobaan salah menghasilkan **3/3** pengulangan terblokir tepat pada percobaan ke-6 (`HTTP 429`). E2.4 penonaktifan akun menghasilkan **0/3** token lama tetap valid (`HTTP 401`). Diperkuat `php artisan test` **11/11 lulus** (122 assertions). | Berbagi akun atau kata sandi secara lisan antarstaf di outlet, atau pengambilalihan akun apabila perangkat hilang dalam kondisi layar tidak terkunci PIN (**Sedang**, skor 6). |
| **SC-03** | **Integritas Harga Lima Saluran, Stok Tiga Angka, dan Keterlacakan Audit:** Klien tidak dapat memanipulasi harga jual, memesan varian yang sudah dihapus, membuat stok bernilai negatif, maupun melakukan tindakan sensitif tanpa meninggalkan jejak audit. | Perhitungan harga 100% di sisi server mengambil tabel `channel_prices` (`OrderController.php`), validasi `Rule::exists()->whereNull('deleted_at')` dan status aktif produk/varian, transaksi stok atomik `DB::transaction()` dengan `lockForUpdate()` serta idempotensi (`StockService.php`), dan pencatatan `SecurityAuditLog` untuk 16 jenis peristiwa keamanan yang tampil pada layar Superadmin. | **Eksperimen E2.3:** Manipulasi harga Rp100 pada kanal GoFood menghasilkan **0/3** diterima (server konsisten menghitung harga resmi Rp23.000). Pemesanan varian `SoftDeleted` menghasilkan **0/3** lolos (semua ditolak `HTTP 422`). Pemeriksaan `/api/audit-logs` mengonfirmasi **45 entri audit** terekam selama uji E2 (12 `access_denied`, 15 `login_failed`, dll.). `php artisan test` lulus 11/11. | Penyalahgunaan wewenang secara sengaja oleh pemilik akun Superadmin yang sah (insider threat pada level pemilik) (**Rendah**, skor 3). |
| **SC-04** | **Perlindungan Rahasia Repositori dan Penguatan Berkas APK Rilis:** Tidak ada kredensial proyek yang bocor di riwayat Git maupun berkas APK, token di perangkat terenkripsi, dan permukaan serangan APK rilis diminimalkan. | Pemblokiran `.env`, `google-services.json`, `firebase-credentials.json`, dan keystore melalui `.gitignore`, penyimpanan sesi menggunakan Android Keystore `EncryptedSharedPreferences` (`AES256_GCM` dan `AES256_SIV`), `allowBackup="false"`, `exported="false"` pada seluruh Activity internal, izin minimal (`INTERNET`), `redactHeader("Authorization")`, serta R8 `isMinifyEnabled=true`, `isShrinkResources=true`, dan `isDebuggable=false`. | **Eksperimen E3:** Validasi detektor `gitleaks` mendeteksi **3/3** pada folder sampel dummy lab, sedangkan pemindaian seluruh 11 commit repositori Git aktual menghasilkan **0/3** rahasia bocor (`no leaks found`). Inspeksi `aapt2` dan `jadx` memverifikasi APK rilis menyusut 71,6% (11,60 MB menjadi 3,29 MB), kelas terbaca turun dari 204 menjadi 8 kelas entry point manifest, `debuggable=false`, `allowBackup=false`, dan **0/3** rahasia nyata ditemukan (1 indikasi `google_auth_service_accounts` terverifikasi **Positif Palsu**). | Ekstraksi memori dinamis (*runtime hooking* seperti Frida) pada perangkat Android yang sudah di-root, atau hilangnya berkas laporan `.xlsx` yang telah diunduh ke folder Downloads HP (**Sedang**, skor 6). |
| **SC-05** | **Kebersihan Dependensi dan Kesiapan Respons Insiden:** Pustaka backend bebas dari kerentanan publik yang diketahui saat rilis dan pemilik usaha memiliki prosedur terstruktur apabila terjadi kebocoran akun atau kunci. | Audit dependensi rutin dengan `composer audit` dan pembaruan 44 paket terdampak (commit `f7f59f3`), diikuti penyusunan prosedur respons insiden empat tahap (Deteksi, Penahanan, Pemulihan, Komunikasi) yang mengacu pada kewajiban pemberitahuan 3 x 24 jam Pasal 46 UU PDP. | **Checklist Butir #13 dan Audit Dependensi:** Temuan awal **24 advisory kerentanan pada 7 paket** (`2 High`, `18 Medium`, `4 Low` pada `composer_audit_before.txt`) berhasil diperbaiki hingga hasil audit ulang menunjukkan **0 kerentanan** (`composer_audit_after.txt`), dan pengujian regresi `php artisan test` tetap lulus **11/11**. | Munculnya kerentanan baru (*zero-day* atau CVE baru) pada pustaka pihak ketiga setelah tanggal rilis apabila pemeliharaan pembaruan rutin tidak dijalankan (**Sedang**, skor 6). |

---

## 3. Penjabaran Bukti Kunci dan Keterkaitan Siklus 1 sampai Siklus 3

### 3.1 Ketertelusuran dari Insiden Cermin hingga Pembuktian Eksperimen
Seluruh rekayasa keamanan pada proyek ini dibangun secara runtut dari tiga siklus Experiential Learning:
1. **Siklus 1 (Merancang Aman):** Studi kasus kebocoran aplikasi mobile **Tea (Juli 2025)** (sekitar 72.000 foto pada bucket Firebase lama tanpa aturan akses dan lebih dari 1,1 juta pesan pribadi melalui celah API) memberikan pelajaran inti bahwa otorisasi harus ditegakkan di server, sistem lama harus ditutup, dan anomali harus dicatat. Dari pemetaan DFD (3 batas kepercayaan dan 8 aset kritis) dihasilkan 12 ancaman STRIDE (7 Kritis, 2 Tinggi, 3 Sedang) dan 12 persyaratan keamanan terukur (`SR-01` sampai `SR-12`).
2. **Siklus 2 (Membangun Aman):** Audit terhadap tujuh area kontrol wajib mengonfirmasi mayoritas kendali telah terpasang, namun pemindaian `composer audit` mengungkap **24 advisory kerentanan nyata pada 7 paket backend**. Perbaikan dilakukan pada commit `f7f59f3` (pembaruan 44 paket hingga 0 advisory dan penambahan batas rate limit per IP pada `AppServiceProvider.php`), disertai pemindaian `gitleaks` (0 kebocoran), inspeksi `aapt2`/`jadx`, catatan 5 kompromi (*trade-off*), serta penyusunan RoE dan rancangan E1, E2, E3.
3. **Siklus 3 (Menguji dan Membuktikan):** Pengujian lapangan lab menjalankan **Checklist Dasar 15 Butir OWASP MASVS v2.1** (13 butir berstatus AMAN, 1 butir TERKONFIRMASI DAN DIPERBAIKI, 1 butir TIDAK BERLAKU karena tanpa WebView, serta 1 indikasi Positif Palsu yang diverifikasi manual) dan **3 eksperimen wajib** dengan masing-masing 3 kali pengulangan Kondisi A dibandingkan Kondisi B.

### 3.2 Ringkasan Kuantitatif Perbandingan Kondisi A dan Kondisi B

| Eksperimen | Metrik Utama yang Diukur | Kondisi A (Tanpa Kontrol) | Kondisi B (Dengan Kontrol) | Status Klaim |
| :--- | :--- | :--- | :--- | :--- |
| **E1 (Data dalam Perjalanan)** | Kredensial, token Bearer, dan JSON omzet terbaca di paket jaringan (`tshark`/Wireshark) | **3/3 terbaca polos** (HTTP port 8000, 1.409 byte/sesi) | **0/3 terbaca** (TLSv1.3 port 8443 + `cleartextTrafficPermitted=false`) | Terbukti (SC-01) |
| **E2.1 (RBAC Superadmin)** | Permintaan akun `admin` ke 4 endpoint Superadmin yang berhasil (`HTTP 200`) | **3/3 berhasil** (bila tanpa middleware `role:superadmin`) | **0/3 berhasil** (12/12 ditolak `HTTP 403`, tercatat `access_denied`) | Terbukti (SC-02) |
| **E2.2 (Rate Limit Login)** | Percobaan ke berapa brute-force login mulai diblokir (`HTTP 429`) | **Tidak diblokir** (0/3 pengulangan kena `429`) | **3/3 diblokir di percobaan ke-6** (`[401x5, 429x2]`) | Terbukti (SC-02) |
| **E2.3 (Integritas Order)** | Manipulasi harga palsu Rp100 / pemesanan varian `SoftDeleted` yang lolos | Berisiko lolos tanpa validasi server & SoftDeletes | **0/3 harga palsu diterima** (tetap Rp23.000); **0/3 varian terhapus lolos** (`422`) | Terbukti (SC-03) |
| **E2.4 (Pencabutan Token)** | Token lama tetap valid (`HTTP 200`) setelah akun staf dinonaktifkan | Tetap valid tanpa auto-revoke & tanpa TTL (`null`) | **0/3 tetap valid** (semua ditolak `HTTP 401`) | Terbukti (SC-02) |
| **E3 (Rahasia & APK)** | Kebocoran rahasia di Git (`gitleaks`) dan keterbacaan/debuggable APK (`jadx`/`aapt2`) | `gitleaks` deteksi **3/3** sampel bocor; Debug APK `debuggable=true` (204 kelas terbaca) | **0/3 rahasia bocor** pada 11 commit Git; Release APK `debuggable=false` (8 kelas entry point, 0 rahasia nyata) | Terbukti (SC-04) |
| **Audit Dependensi** | Jumlah advisory CVE/GHSA pada pustaka backend (`composer audit`) | **24 advisory pada 7 paket** (2 High, 18 Medium, 4 Low) | **0 advisory** (`No security vulnerability advisories found`) | Terbukti (SC-05) |

---

## 4. Asumsi Keamanan dan Risiko Residual (Disampaikan Secara Jujur)

Keamanan informasi tidak pernah bersifat mutlak 100%. Klaim utama di atas berlaku dengan asumsi operasional berikut, dan kelompok kami secara jujur mencatat risiko residual yang masih tersisa:

### 4.1 Asumsi Lingkungan Produksi
1. Saat Bombom Bakery masuk tahap penggunaan nyata di outlet, backend Laravel 13 di-deploy pada server cloud/VPS yang dilengkapi sertifikat TLS resmi (bukan *self-signed* lab) dan variabel lingkungan produksi mengatur `APP_DEBUG=false` serta `AUTH_PASSWORD_LOGIN_ENABLED=false`.
2. Berkas `firebase-credentials.json`, `.env`, dan *keystore* penandatanganan APK rilis dikelola secara terpisah oleh pemilik usaha/pengembang dan tidak pernah dimasukkan ke repositori Git maupun media berbagi publik.
3. Setiap perangkat HP atau tablet operasional outlet mengaktifkan kunci layar (PIN, pola, atau biometrik) dan tidak dalam kondisi *rooted*.

### 4.2 Daftar Risiko Residual dan Rencana Penanganan Lanjutan

| Kode | Risiko Residual | Skor Residual (L x I) | Alasan Diterima Saat Ini / Rencana Mitigasi Lanjutan |
| :--- | :--- | :--- | :--- |
| **RR-01** | Perangkat HP staf hilang atau dipinjam orang lain saat aplikasi masih dalam masa sesi 24 jam dan layar tidak terkunci | **6 (Sedang)** (L=2, I=3) | Masa sesi 24 jam dipertahankan demi kenyamanan kerja kasir outlet; dimitigasi melalui kebijakan wajib kunci layar HP dan fitur penonaktifan akun instan oleh Superadmin yang langsung mencabut token (`HTTP 401`). |
| **RR-02** | Berkas laporan Excel (`.xlsx`) yang sudah diunduh pemilik ke folder Downloads HP dibaca aplikasi lain atau terbagikan tidak sengaja | **6 (Sedang)** (L=2, I=3) | Berkas `.xlsx` memang harus dapat dibuka oleh Microsoft Excel/WPS Office di perangkat pemilik; dimitigasi dengan membatasi fitur ekspor hanya untuk akun Superadmin dan mencatat setiap unduhan pada `security_audit_logs` (`report_exported`). |
| **RR-03** | *Certificate Pinning* dan deteksi perangkat *rooted* / *anti-hooking* (Frida) belum dipasang pada aplikasi Android | **4 (Rendah)** (L=1, I=4) | Belum diterapkan karena ruang lingkup pengguna bersifat internal (6 staf UMKM) dan *certificate pinning* berisiko memutus layanan apabila sertifikat SSL server diperpanjang otomatis tanpa pembaruan APK. Dapat menjadi pengembangan versi 2.0. |
| **RR-04** | Pembaruan berkala dependensi pasca-rilis belum otomatis (CI/CD Dependabot belum diaktifkan) | **6 (Sedang)** (L=2, I=3) | Untuk saat ini `composer audit` dijalankan manual dan menghasilkan 0 kerentanan. Direkomendasikan mengaktifkan GitHub Dependabot Alerts sebelum penggunaan jangka panjang. |
| **RR-05** | Hasil uji silang antar grup di kelas dan implementasi server cloud produksi belum dieksekusi di luar jaringan lab | **4 (Rendah)** (L=2, I=2) | Pengujian dilakukan di jaringan lab terisolasi sesuai ketentuan RoE tugas besar; formulir uji silang telah disiapkan pada dokumen `08_uji_silang_dan_simulasi_insiden.md`. |

---

## 5. Kesimpulan Akhir
Berdasarkan rangkaian perancangan (Siklus 1), penguatan kode dan perbaikan 24 kerentanan dependensi (Siklus 2), serta pembuktian empiris melalui Checklist 15 Butir OWASP MASVS v2.1 dan tiga eksperimen wajib E1, E2, dan E3 dengan masing-masing 3 kali pengulangan (Siklus 3), seluruh ancaman berkategori Kritis dan Tinggi pada Bombom Bakery Management System telah diturunkan ke tingkat Rendah atau Sedang yang terkendali. Produk versi diperkuat telah memenuhi seluruh persyaratan keamanan `SR-01` sampai `SR-12` dan layak digunakan secara terbatas untuk operasional internal Bombom Bakery dengan tetap mematuhi asumsi deployment HTTPS produksi dan prosedur respons insiden.

---

## 6. Daftar Lampiran Lengkap dalam Repositori
1. Lampiran 1 (Siklus 1): Analisis Insiden Cermin dan Kotak Kasus 1 Halaman ([01_insiden_cermin_dan_kotak_kasus.md](01_insiden_cermin_dan_kotak_kasus.md))
2. Lampiran 2 (Siklus 1): DFD Level 1, 3 Batas Kepercayaan, dan Inventaris 8 Aset Kritis ([02_dfd_dan_inventaris_aset.md](02_dfd_dan_inventaris_aset.md))
3. Lampiran 3 (Siklus 1): Model Ancaman STRIDE (12 Ancaman) dan Matriks Risiko 5x5 ([03_stride_dan_matriks_risiko.md](03_stride_dan_matriks_risiko.md))
4. Lampiran 4 (Siklus 1): 12 Persyaratan Keamanan Terukur (`SR-01..SR-12`) dan Backlog ([04_persyaratan_keamanan_dan_backlog.md](04_persyaratan_keamanan_dan_backlog.md))
5. Lampiran 5 (Siklus 2): Audit 7 Kontrol Wajib, Hasil Scan Statis, dan 5 Catatan Kompromi ([05_audit_kontrol_dan_tradeoff.md](05_audit_kontrol_dan_tradeoff.md))
6. Lampiran 6 (Siklus 2): Lembar Kesepakatan Uji (RoE) dan Rancangan Eksperimen E1, E2, E3 ([06_roe_dan_rencana_eksperimen.md](06_roe_dan_rencana_eksperimen.md))
7. Lampiran 7 (Siklus 3): Checklist 15 Butir OWASP MASVS v2.1 dan Hasil Eksperimen E1, E2, E3 ([07_checklist_masvs_dan_hasil_eksperimen.md](07_checklist_masvs_dan_hasil_eksperimen.md))
8. Lampiran 8 (Siklus 3): Formulir Uji Silang dan Simulasi Respons Insiden UU PDP ([08_uji_silang_dan_simulasi_insiden.md](08_uji_silang_dan_simulasi_insiden.md))
9. Lampiran 9 (Bukti Mentah): Direktori [docs/security/evidence/](evidence/) berisi `composer_audit_before.txt`, `composer_audit_after.txt`, `gitleaks_scan.txt`, `gitleaks_report.json`, `aapt2_release_manifest.txt`, `jadx_apk_comparison.txt`, `e1_http_vs_tls_results.txt`, `e1_http_vs_tls_sample.pcap`, `e2_api_rbac_ratelimit_results.txt`, dan `e3_secrets_apk_results.txt`.
10. Lampiran 10 (Individu dan Etika): Catatan Penggunaan AI, Logbook Mingguan, dan Templat Refleksi ([10_catatan_ai_logbook_dan_refleksi.md](10_catatan_ai_logbook_dan_refleksi.md))
