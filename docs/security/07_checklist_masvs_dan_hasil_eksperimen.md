# Siklus 3: Checklist Dasar 15 Butir OWASP MASVS dan Hasil Eksperimen Keamanan

**Mata Kuliah:** Keamanan Informasi (PBL Terintegrasi)  
**Proyek:** Bombom Bakery Management System  
**Kelompok:** Kelompok 3, Program Studi Teknik Komputer dan Jaringan, Jurusan Teknik Informatika dan Komputer, Politeknik Negeri Ujung Pandang  
**Gerbang Evaluasi:** G5 (Siklus 3: Menguji dan Membuktikan)  
**Peran Siklus 3:** Muh. Wahyu Aditya H. (Insinyur dan Arsitek), Aisyah (Penguji), Andi Sulistiani Kamil (Analis)  
**Acuan:** Lampiran C dan Lampiran D Panduan Mahasiswa PBL Keamanan Informasi

---

## 3.1 Hasil Assessment Checklist Dasar 15 Butir (OWASP MASVS v2.1 / Mobile Top 10 2024)

Seluruh 15 butir pemeriksaan pada Lampiran D telah dievaluasi menggunakan `gitleaks 8.30.1`, `composer audit`, `aapt2`, `jadx 1.5.7`, Wireshark/`tshark 4.6.10`, serta pengujian otomatis `php artisan test`. Status klasifikasi temuan mengikuti aturan panduan (AMAN, TERKONFIRMASI DAN DIPERBAIKI, POSITIF PALSU, atau TIDAK BERLAKU).

| No | Butir Pemeriksaan (Lampiran D) | MASVS v2.1 | Top 10 (2024) | Metode / Alat Uji | Hasil Pemeriksaan Aktual | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | Kunci atau kata sandi tertanam di kode atau riwayat Git | CRYPTO, STORAGE | M1 | `gitleaks 8.30.1`, `jadx 1.5.7` | 11 commit Git dipindai dengan 0 kebocoran (`no leaks found`). Dekompilasi APK rilis menunjukkan 0 kunci privat dan 0 kata sandi seed. Satu string `google_auth_service_accounts` diverifikasi sebagai konstanta SDK Google Play Services (Positif Palsu). | AMAN (1 indikasi berstatus POSITIF PALSU) |
| 2 | Data sensitif tersimpan tanpa perlindungan | STORAGE | M9 | Inspeksi `TokenManager.kt`, `jadx` | Token sesi Sanctum, nama, email, dan peran disimpan pada `EncryptedSharedPreferences` (`bombom_secure_prefs`) menggunakan Android Keystore MasterKey AES256-GCM dan AES256-SIV. | AMAN |
| 3 | Data sensitif di Logcat | STORAGE | M9 | Inspeksi `ApiClient.kt`, `jadx` | `HttpLoggingInterceptor` hanya aktif saat `BuildConfig.DEBUG` dengan level `BASIC` dan menyensor header `Authorization` (`redactHeader`). Pada build rilis, interceptor tidak dipasang dan kelas jaringan ter-obfuscate R8. | AMAN |
| 4 | Pengaturan `allowBackup` | STORAGE | M9 | `aapt2 dump xmltree`, `jadx` | Pada manifest terkompilasi APK Debug maupun Rilis tercatat `android:allowBackup="false"`, mencegah ekstraksi data aplikasi melalui `adb backup`. | AMAN |
| 5 | Lalu lintas cleartext | NETWORK | M5 | `jadx`, `tshark`, Eksperimen E1 | Pada APK Debug memang `cleartextTrafficPermitted="true"` (kebutuhan uji LAN lab). Pada APK Rilis terverifikasi `cleartextTrafficPermitted="false"` dan URL terkunci ke HTTPS. | AMAN PADA RILIS (risiko debug diterima khusus lab) |
| 6 | Validasi sertifikat TLS | NETWORK | M5 | Inspeksi `ApiClient.kt`, `network_security_config.xml` | Aplikasi Android menggunakan `OkHttpClient` standar tanpa `TrustManager` atau `HostnameVerifier` kustom yang membypass validasi sertifikat TLS sistem Android. | AMAN |
| 7 | Komponen exported tanpa perlindungan | PLATFORM | M8 | `aapt2 dump xmltree` pada APK Rilis | Hanya `LoginActivity` yang berstatus `exported="true"` (wajib sebagai launcher utama). Lima Activity internal (`MainActivity`, `CreateOrderActivity`, `AllMenuActivity`, `OrderDetailActivity`, `AccountActivity`) dan `FileProvider` seluruhnya berstatus `exported="false"`. | AMAN |
| 8 | Konfigurasi WebView | PLATFORM | M4 | Inspeksi kode sumber dan manifest | Aplikasi Bombom Bakery tidak menggunakan komponen `WebView` pada seluruh layar. | TIDAK BERLAKU |
| 9 | Izin (permission) berlebihan | PRIVACY | M6 | `aapt2 dump badging` pada APK Rilis | Aplikasi hanya mendeklarasikan `INTERNET` ditambah izin internal standar SDK (`ACCESS_NETWORK_STATE`, `READ_GSERVICES`, `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`). Tidak ada izin berbahaya (lokasi, kontak, kamera, SMS, penyimpanan luas). | AMAN |
| 10 | Otorisasi di server dan aturan basis data tertutup | AUTH | M3 | Eksperimen E2, `php artisan test` | Seluruh endpoint Superadmin dilindungi `auth:sanctum` dan `role:superadmin` (menolak `admin` dengan HTTP 403, 0/12 permintaan lolos). Harga dihitung di server dan varian terhapus ditolak HTTP 422. | AMAN |
| 11 | Token disimpan aman dan dihapus saat logout | AUTH, STORAGE | M3 | Inspeksi `TokenManager.kt`, `AuthController.php`, Eksperimen E2.4 | Token disimpan di `EncryptedSharedPreferences`, dihapus di perangkat (`clearSession()`) serta di server saat logout, memiliki masa berlaku 24 jam (`1440` menit), dan dicabut otomatis saat akun dinonaktifkan (HTTP 401 pada 3/3 uji). | AMAN |
| 12 | Validasi input | CODE | M4 | Inspeksi Controller API, `php artisan test` | Seluruh endpoint memakai Laravel Request Validation ketat (tipe data, rentang kuantitas `min:1,max:10000`, `Rule::exists()->whereNull('deleted_at')`, dan validasi berkas gambar `jpg/jpeg/png/webp` maks 2 MB). Query memakai Eloquent ORM terparameterisasi. | AMAN |
| 13 | Dependensi usang | CODE | M2 | `composer audit` (Sebelum dan Sesudah) | Pada pemeriksaan awal Siklus 2 ditemukan **24 advisory kerentanan pada 7 paket** (2 High, 18 Medium, 4 Low). Seluruh 44 paket telah diperbarui (`composer update`) sehingga pemeriksaan ulang menghasilkan **0 kerentanan** dan `php artisan test` lulus 11/11. | TERKONFIRMASI DAN DIPERBAIKI |
| 14 | Kriptografi lemah | CRYPTO | M10 | Inspeksi `TokenManager.kt`, `AuthController.php` | Penyimpanan token lokal memakai AES-256-GCM/AES-256-SIV melalui Android Keystore; kata sandi backend memakai hashing Laravel (`bcrypt`/Argon) dan verifikasi identitas memakai tanda tangan JWT RSA/Firebase. Tidak ditemukan MD5, SHA-1, atau DES untuk data sensitif. | AMAN |
| 15 | Build rilis: `debuggable=false` dan minify | RESILIENCE | M7 | `aapt2`, `jadx 1.5.7`, Eksperimen E3 | Pada `app-release-unsigned.apk` terverifikasi `debuggable=false`, R8 minify dan shrinkResources aktif (ukuran turun dari 11,60 MB menjadi 3,29 MB; kelas terbaca di `com/bombombakery/app` turun dari 204 menjadi 8 kelas entry point manifest). | AMAN |

---

## 3.2 Lembar Hasil Eksperimen E1: Data dalam Perjalanan (HTTP dibandingkan HTTPS/TLS)

- **ID dan Judul:** E1: Penyadapan Kredensial, Token Sesi, dan Payload Laporan pada Jaringan Lab
- **Persyaratan yang Diuji:** SR-01 (HTTPS pada rilis dan `cleartextTrafficPermitted="false"`)
- **Hipotesis:** Tanpa enkripsi TLS (Kondisi A, HTTP port 8000), kata sandi login, header `Authorization: Bearer`, dan respons JSON laporan dapat dibaca polos pada tangkapan paket jaringan. Dengan enkripsi HTTPS/TLS (Kondisi B, port 8443 menggunakan sertifikat OpenSSL X.509) dan pengaturan rilis `cleartextTrafficPermitted="false"`, tidak ada kredensial maupun payload yang terbaca (0/3).
- **Bukti Mentah:** [e1_http_vs_tls_results.txt](evidence/e1_http_vs_tls_results.txt) dan berkas capture Wireshark [e1_http_vs_tls_sample.pcap](evidence/e1_http_vs_tls_sample.pcap) (diverifikasi langsung dengan `tshark 4.6.10`).

### Tabel Perbandingan Hasil E1 (3 Kali Pengulangan per Kondisi)

| Pengulangan | Kondisi A: HTTP Cleartext (Port 8000) | Kondisi B: HTTPS/TLS 1.3 (Port 8443) |
| :--- | :--- | :--- |
| Percobaan 1 | HTTP `200/200`, ukuran wire 1.409 byte. Kata sandi terbaca: **Ya**. Header Bearer (`1|1p****`) terbaca: **Ya**. JSON laporan terbaca: **Ya**. | HTTPS `200/200`, ukuran wire 10.749 byte (TLSv1.3 Handshake dan Application Data). Kata sandi terbaca: **Tidak**. Header Bearer (`4|1Z****`) terbaca: **Tidak**. JSON laporan terbaca: **Tidak**. |
| Percobaan 2 | HTTP `200/200`, ukuran wire 1.409 byte. Kata sandi terbaca: **Ya**. Header Bearer (`2|YQ****`) terbaca: **Ya**. JSON laporan terbaca: **Ya**. | HTTPS `200/200`, ukuran wire 10.749 byte (TLSv1.3 Application Data). Kata sandi terbaca: **Tidak**. Header Bearer (`5|R7****`) terbaca: **Tidak**. JSON laporan terbaca: **Tidak**. |
| Percobaan 3 | HTTP `200/200`, ukuran wire 1.409 byte. Kata sandi terbaca: **Ya**. Header Bearer (`3|Ni****`) terbaca: **Ya**. JSON laporan terbaca: **Ya**. | HTTPS `200/200`, ukuran wire 10.749 byte (TLSv1.3 Application Data). Kata sandi terbaca: **Tidak**. Header Bearer (`6|GC****`) terbaca: **Tidak**. JSON laporan terbaca: **Tidak**. |
| **Total Terbaca** | **3 dari 3 percobaan (100% bocor polos)** | **0 dari 3 percobaan (0% terbaca; seluruhnya terenkripsi TLSv1.3)** |

### Verifikasi Paket dengan Wireshark (`tshark`)
- Filter `http` pada `e1_http_vs_tls_sample.pcap` langsung menampilkan 6 frame teks polos `POST /api/login HTTP/1.1` (JSON) dan `GET /api/reports/summary HTTP/1.1`.
- Filter `tls` menampilkan rangkaian `TLSv1.2 Client Hello` dan `TLSv1.3 Server Hello, Change Cipher Spec, Application Data` tanpa isi teks yang dapat dibaca.
- **Kesimpulan E1:** Hipotesis **diterima**. Keterbatasan eksperimen adalah penggunaan sertifikat *self-signed* lokal pada jaringan lab terisolasi; pada lingkungan produksi cloud wajib digunakan sertifikat CA terpercaya (seperti Let's Encrypt) agar aplikasi Android rilis menerima koneksi tanpa pengecualian sertifikat.

---

## 3.3 Lembar Hasil Eksperimen E2: Autentikasi, Otorisasi (RBAC), Rate Limiting, Harga Server-Side, dan Audit Log

- **ID dan Judul:** E2: Pengujian Eskalasi Hak Akses, Brute-Force Login, Manipulasi Payload Pesanan, dan Pencabutan Sesi
- **Persyaratan yang Diuji:** SR-02, SR-03, SR-04, SR-05, SR-06, SR-11
- **Hipotesis:** Pada Kondisi A (tanpa kontrol RBAC, rate limit, validasi varian terhapus, atau pencabutan token), akses lintas peran, percobaan login tanpa batas, dan manipulasi payload dapat berhasil. Pada Kondisi B (branch `main` commit `10e8830` dengan seluruh kontrol aktif), seluruh percobaan tidak sah ditolak server (`403`, `429`, `422`, `401`), harga palsu diabaikan, dan seluruh kejadian terekam pada `security_audit_logs`.
- **Bukti Mentah:** [e2_api_rbac_ratelimit_results.txt](evidence/e2_api_rbac_ratelimit_results.txt).

### Tabel Perbandingan Hasil E2 (3 Kali Pengulangan per Sub-Skenario)

| Sub-Skenario Uji | Kondisi A (Tanpa Kontrol / Baseline Sebelum Hardening) | Kondisi B (Commit `10e8830`, Kontrol Aktif, 3x Ulang) | Hasil Kondisi B |
| :--- | :--- | :--- | :--- |
| **E2.1 Eskalasi RBAC:** Token `admin` mengakses `/api/reports/summary`, `/api/reports/export`, `/api/users`, `/api/audit-logs` | Tanpa middleware `role:superadmin`, permintaan dilayani (`HTTP 200`, 3/3 berhasil). | Percobaan 1, 2, dan 3: seluruh 4 endpoint selalu menolak dengan **`HTTP 403`** (total 12 dari 12 permintaan ditolak). | **0/3 berhasil** (12 entri `access_denied` tercatat) |
| **E2.2 Brute-Force Login:** 7 kali `POST /api/login` kata sandi salah dalam 1 menit | Tanpa `throttle:login`, seluruh 7 percobaan tetap diproses server (`401` terus-menerus, 0/3 diblokir `429`). | Percobaan 1, 2, dan 3: urutan kode respons identik `[401, 401, 401, 401, 401, 429, 429]`. Selalu diblokir tepat pada percobaan ke-6. | **3/3 terblokir di percobaan ke-6** (15 entri `login_failed` tercatat) |
| **E2.3 Manipulasi Harga & Varian SoftDeleted:** Kirim `unit_price: 100` (GoFood White Almond resmi Rp23.000) dan pesan `variant_id` terhapus (Susu Keju ID 10) | Tanpa validasi server-side/SoftDeletes (baseline `61c9450` belum memiliki `SoftDeletes`), harga/varian tidak sah berisiko lolos. | Percobaan 1, 2, dan 3: harga palsu Rp100 diabaikan dan server selalu menghitung total resmi **Rp23.000** (`HTTP 201`); pemesanan varian terhapus selalu ditolak **`HTTP 422`**. | **0/3 manipulasi harga berhasil; 0/3 varian terhapus lolos** |
| **E2.4 Pencabutan Token Staf Nonaktif:** Superadmin menonaktifkan staf uji lalu token lama dipakai mengakses `/api/me` | Tanpa auto-revoke dan batas TTL (`sanctum.expiration=null` di baseline `61c9450`), token lama tetap valid (`HTTP 200`). | Percobaan 1, 2, dan 3: `/api/me` sebelum nonaktif `HTTP 200`, setelah dinonaktifkan selalu ditolak **`HTTP 401`**. | **0/3 token lama tetap berlaku** (100% dicabut otomatis) |

### Verifikasi Jejak `security_audit_logs` (`GET /api/audit-logs` oleh Superadmin)
Setelah rangkaian E2 dijalankan, endpoint `/api/audit-logs` mengembalikan **45 entri audit nyata** dengan rincian: `access_denied` (12), `login_failed` (15), `login_success` (11), `user_created` (3), `user_updated` (3), dan `variant_deleted` (1).
- **Kesimpulan E2:** Hipotesis **diterima**. Keterbatasan eksperimen adalah pengujian dilakukan terhadap satu instans server lokal pada basis data dummy terisolasi; pada kondisi produksi dengan beberapa server (*load balancer*), cache rate limiter perlu menggunakan penyimpanan terpusat seperti Redis.

---

## 3.4 Lembar Hasil Eksperimen E3: Rahasia Tersimpan pada Repositori Git dan Berkas APK

- **ID dan Judul:** E3: Pemindaian Rahasia Riwayat Git (`gitleaks`) serta Dekompilasi APK Debug dibandingkan APK Rilis (`aapt2` dan `jadx`)
- **Persyaratan yang Diuji:** SR-08, SR-09, SR-10
- **Hipotesis:** Pada Kondisi A (berkas dummy mengandung pola kunci di folder uji lab dan APK Debug tanpa minify), `gitleaks` mendeteksi kebocoran dan `jadx` membaca seluruh 204 kelas sumber beserta flag `debuggable=true`. Pada Kondisi B (repositori Git aktual dengan `.gitignore` rahasia serta APK Rilis dengan R8 minify dan Android Keystore), ditemukan 0 kebocoran rahasia di Git dan APK rilis, `debuggable=false`, serta kode ter-obfuscate.
- **Bukti Mentah:** [e3_secrets_apk_results.txt](evidence/e3_secrets_apk_results.txt), [gitleaks_scan.txt](evidence/gitleaks_scan.txt), [aapt2_release_manifest.txt](evidence/aapt2_release_manifest.txt), dan [jadx_apk_comparison.txt](evidence/jadx_apk_comparison.txt).

### Tabel Perbandingan Hasil E3 (3 Kali Pengulangan per Kondisi)

| Pengulangan | Kondisi A (Folder Dummy Lab & `app-debug.apk`) | Kondisi B (Repo Git Aktual & `app-release-unsigned.apk`) |
| :--- | :--- | :--- |
| Percobaan 1 | `gitleaks` mendeteksi 1 pola kunci dummy (`github-pat`, exit code 1). `app-debug.apk`: `debuggable=true`, 204 kelas terbaca utuh di `jadx`, `cleartext=true`, URL `http://10.0.2.2:8000` terbaca. | `gitleaks` memindai 11 commit Git: **0 rahasia bocor** (exit code 0). `app-release-unsigned.apk`: `debuggable=false`, `allowBackup=false`, hanya 8 kelas entry point manifest terbaca (R8 aktif), `cleartext=false`, 0 rahasia nyata. |
| Percobaan 2 | `gitleaks` mendeteksi 1 pola kunci dummy (`github-pat`, exit code 1). `app-debug.apk`: `debuggable=true`, 204 kelas terbaca utuh, `cleartext=true`. | `gitleaks` memindai 11 commit Git: **0 rahasia bocor** (exit code 0). `app-release-unsigned.apk`: `debuggable=false`, `allowBackup=false`, 8 kelas entry point manifest, `cleartext=false`, 0 rahasia nyata. |
| Percobaan 3 | `gitleaks` mendeteksi 1 pola kunci dummy (`github-pat`, exit code 1). `app-debug.apk`: `debuggable=true`, 204 kelas terbaca utuh, `cleartext=true`. | `gitleaks` memindai 11 commit Git: **0 rahasia bocor** (exit code 0). `app-release-unsigned.apk`: `debuggable=false`, `allowBackup=false`, 8 kelas entry point manifest, `cleartext=false`, 0 rahasia nyata. |
| **Ringkasan** | **3/3 deteksi positif pada sampel bocor; 3/3 Debug APK debuggable & tidak ter-minify** | **0/3 rahasia bocor di Git; 0/3 Release APK debuggable; 0/3 rahasia nyata di APK** |

- **Verifikasi Indikasi Temuan:** Pada pencarian kata kunci `service_account` di hasil dekompilasi `app-release-unsigned.apk`, ditemukan 1 kecocokan pada `defpackage/cs0.java` (`"google_auth_service_accounts"`). Pemeriksaan manual memastikan baris tersebut merupakan konstanta nama fitur internal pustaka Google Play Services, bukan kredensial milik Bombom Bakery, sehingga ditetapkan berstatus **Positif Palsu**.
- **Kesimpulan E3:** Hipotesis **diterima**. Keterbatasan eksperimen adalah analisis dilakukan secara statis tanpa pembongkaran memori dinamis pada perangkat *rooted* (misalnya dengan Frida), yang dicatat sebagai risiko residual pada dokumen Security Case.
