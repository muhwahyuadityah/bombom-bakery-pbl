# Siklus 2: Lembar Kesepakatan Uji (RoE) dan Rancangan Eksperimen Keamanan

**Mata Kuliah:** Keamanan Informasi (PBL Terintegrasi)  
**Proyek:** Bombom Bakery Management System  
**Kelompok:** Kelompok 3, Program Studi Teknik Komputer dan Jaringan, Jurusan Teknik Informatika dan Komputer, Politeknik Negeri Ujung Pandang  
**Gerbang Evaluasi:** G4 (Penutup Siklus 2: Membangun Aman)  
**Acuan:** Lampiran B dan Lampiran C Panduan Mahasiswa PBL Keamanan Informasi

---

## 2.1 Lembar Kesepakatan Uji / Rules of Engagement (Lampiran B)

| Komponen RoE | Keterangan Kesepakatan |
| :--- | :--- |
| Produk dan Versi / Commit | Bombom Bakery Management System (Repositori `github.com/muhwahyuadityah/bombom-bakery-pbl`). Baseline Kondisi A: commit `61c9450` dan/atau APK Debug HTTP (`app-debug.apk`). Versi Diperkuat Kondisi B: commit terbaru pada branch `main` (setelah Siklus 2) dan APK Rilis (`app-release-unsigned.apk`). |
| Pemilik Produk | Kelompok 3 (Muh. Wahyu Aditya H., Aisyah, Andi Sulistiani Kamil). |
| Grup Penguji | Pengujian mandiri oleh Kelompok 3 (Siklus 3) dan grup pasangan uji silang yang ditetapkan dosen pada jadwal kelas. |
| Ruang Lingkup Pengujian | 1. Aplikasi Android Bombom Bakery (`com.bombombakery.app`) pada perangkat uji/emulator lab. 2. Server API Laravel 13 lokal (`127.0.0.1` / alamat IP LAN laptop lab pada port `8000` untuk HTTP dan port `8443` untuk HTTPS lokal). 3. Basis data MySQL lokal (`bombom_bakery`) berisi data dummy. 4. Repositori Git lokal untuk pemindaian statis (`gitleaks`, `composer audit`, `jadx`, `aapt2`). |
| Di Luar Ruang Lingkup (Dilarang Diuji) | 1. Layanan publik dan pihak ketiga (server produksi Google/Firebase, GitHub, server kampus PNUP). 2. Jaringan umum kampus atau perangkat milik pihak lain di luar kelompok. 3. Data nyata pelanggan atau catatan keuangan riil mitra Bombom Bakery. |
| Lokasi dan Jaringan Uji | Laboratorium / jaringan lokal terisolasi (Hotspot lokal khusus pengujian atau antarmuka loopback laptop lab). |
| Periode Pelaksanaan | Siklus 3 (Minggu 11 sampai Minggu 14 / persiapan pengujian Desember 2026). |
| Akun dan Data Uji (Dummy) | Akun Superadmin dummy: `owner@bombombakery.id` (`OwnerDev123!`). Akun Admin dummy: `admin@bombombakery.id` (`AdminDev123!`). Seluruh transaksi, stok, dan pengeluaran adalah data hasil seeder dummy. |
| Ketentuan Keselamatan dan Etika | 1. Tidak ada pengujian beban massal (flooding) ke jaringan kampus. 2. Apabila ditemukan kunci/token pada saat uji, nilai kunci wajib disensor dalam laporan (hanya menampilkan 4 karakter pertama) dan segera dirotasi. 3. Hasil temuan hanya dibagikan kepada pemilik produk dan dosen pengampu. |
| Persetujuan / Tanda Tangan | Pemilik Produk: `___________________`  Penguji: `___________________`  Dosen Pengampu: `___________________` |

---

## 2.2 Rancangan Tiga Eksperimen Keamanan Wajib (Lampiran C)

Sesuai ketentuan tugas besar, setiap eksperimen membandingkan **Kondisi A (tanpa kontrol keamanan)** dan **Kondisi B (dengan kontrol keamanan aktif)** menggunakan langkah serangan yang identik dan diulang minimal **3 kali** pada setiap kondisi.

---

### 2.2.1 Eksperimen E1: Penyadapan Data dalam Perjalanan (HTTP dibandingkan HTTPS/TLS)

| Bagian | Rancangan Eksperimen E1 |
| :--- | :--- |
| ID dan Judul | E1: Penyadapan Kredensial, Token Sesi, dan Payload Transaksi pada Jaringan Lokal |
| Hipotesis | Tanpa enkripsi TLS (HTTP cleartext pada Kondisi A), header `Authorization: Bearer`, kredensial login, dan payload JSON transaksi dapat dibaca dalam bentuk teks polos menggunakan Wireshark di jaringan lab. Dengan enkripsi HTTPS/TLS serta pemblokiran cleartext pada build rilis (Kondisi B), seluruh isi paket terenkripsi dan tidak dapat dibaca (0 dari 3 percobaan terbaca). |
| Kontrol yang Diuji | Komunikasi HTTPS/TLS dan pengaturan `cleartextTrafficPermitted="false"` pada `network_security_config.xml` (Persyaratan SR-01). |
| Kondisi A (Tanpa Kontrol) | Server Laravel dijalankan melalui HTTP polos (`http://<IP-Lab>:8000/api/`) dan diakses oleh klien Debug (`app-debug.apk` dengan `cleartextTrafficPermitted="true"`) atau klien HTTP uji pada jaringan lokal. |
| Kondisi B (Dengan Kontrol) | Server lab diakses melalui proxy/server HTTPS TLS lokal (`https://<IP-Lab>:8443/api/` menggunakan sertifikat TLS lokal dari `openssl`) serta konfigurasi rilis Android (`cleartextTrafficPermitted="false"` pada `app-release-unsigned.apk`). |
| Prosedur Langkah demi Langkah | 1. Jalankan Wireshark pada antarmuka jaringan lokal/loopback lab dengan filter tangkapan `tcp.port == 8000 or tcp.port == 8443`. 2. Pada Kondisi A, kirim permintaan login (`POST /api/login`) dan pembacaan laporan (`GET /api/reports/summary`) melalui HTTP port 8000. 3. Terapkan filter tampilan `http` di Wireshark, pilih paket, lalu klik `Follow > HTTP Stream` untuk memeriksa apakah email, kata sandi, token Bearer, dan angka omzet terbaca polos. 4. Pada Kondisi B, kirim permintaan identik melalui HTTPS/TLS port 8443 dan uji upaya koneksi HTTP cleartext pada konfigurasi rilis. 5. Terapkan filter `tls` dan `Follow > TCP Stream` untuk memeriksa apakah payload atau token terbaca. 6. Ulangi langkah 2 sampai 5 sebanyak 3 kali untuk masing-masing kondisi dan simpan tangkapan layar bukti. |
| Ukuran yang Dicatat | 1. Kredensial atau token terbaca dalam teks polos (Ya/Tidak). 2. Payload JSON transaksi/omzet terbaca (Ya/Tidak). 3. Jumlah percobaan terbaca dari 3 pengulangan (`x/3`). |
| Pengulangan | Minimal 3 kali untuk Kondisi A dan 3 kali untuk Kondisi B. |
| Target Hasil | Kondisi A: 3/3 percobaan kredensial dan payload terbaca polos. Kondisi B: 0/3 percobaan terbaca (seluruh data terenkripsi TLS, dan build rilis menolak koneksi HTTP cleartext). |

---

### 2.2.2 Eksperimen E2: Pengujian Autentikasi, Otorisasi (RBAC), Rate Limiting, dan Integritas Harga Server-Side

| Bagian | Rancangan Eksperimen E2 |
| :--- | :--- |
| ID dan Judul | E2: Percobaan Eskalasi Hak Akses, Brute-Force Login, dan Manipulasi Payload Pesanan pada REST API |
| Hipotesis | Pada kondisi tanpa kontrol server-side (Kondisi A), permintaan lintas peran, percobaan login berulang tanpa batas, atau manipulasi harga dan varian terhapus dapat lolos ke sistem. Dengan kontrol aktif di backend Laravel (Kondisi B), akun `admin` ditolak dengan HTTP 403, percobaan login ke-6 dalam 1 menit ditolak dengan HTTP 429, harga palsu diabaikan server, varian terhapus ditolak HTTP 422, dan seluruh percobaan tercatat pada `security_audit_logs`. |
| Kontrol yang Diuji | Middleware `role:superadmin` (`EnsureRole.php`), `throttle:login` (`AppServiceProvider.php`), perhitungan harga server-side dan penolakan varian SoftDeleted (`OrderController.php`), switch `AUTH_PASSWORD_LOGIN_ENABLED`, dan `SecurityAuditLog` (Persyaratan SR-02, SR-03, SR-04, SR-05, SR-06, SR-11). |
| Kondisi A (Tanpa Kontrol) | Pengujian terhadap skenario tanpa kontrol (commit baseline `61c9450` sebelum hardening SoftDeletes/switch login/audit lengkap, serta perbandingan simulasi lab dengan middleware RBAC/throttle dimatikan sementara pada cabang uji terisolasi). |
| Kondisi B (Dengan Kontrol) | Branch `main` terbaru dengan seluruh kontrol aktif (commit setelah Siklus 2). |
| Prosedur Langkah demi Langkah | Skenario E2.1 (Eskalasi Hak Akses / RBAC): Login sebagai `admin@bombombakery.id` untuk memperoleh token Admin, lalu kirim permintaan `GET /api/reports/summary`, `GET /api/reports/export`, `GET /api/users`, dan `GET /api/audit-logs`. Catat kode HTTP dan periksa entri `access_denied` di `security_audit_logs`. Skenario E2.2 (Brute-Force Login): Kirim 7 permintaan `POST /api/login` berturut-turut dalam 1 menit dengan kata sandi salah untuk akun `owner@bombombakery.id`. Catat percobaan ke berapa yang mulai diblokir HTTP 429 serta entri `login_failed` pada audit log. Skenario E2.3 (Manipulasi Harga dan Varian Terhapus): Kirim `POST /api/orders` dengan menyisipkan field harga palsu (`unit_price: 100`) pada kanal GoFood, serta coba memesan `variant_id` yang telah dihapus (SoftDeleted). Periksa apakah total di server tetap memakai harga resmi GoFood (Rp21.000/Rp23.000) dan varian terhapus ditolak HTTP 422. Skenario E2.4 (Pencabutan Akses Staf Nonaktif): Nonaktifkan akun uji sementara lewat Superadmin, lalu kirim permintaan `/api/me` memakai token lama akun tersebut; pastikan langsung ditolak HTTP 401. Ulangi setiap skenario sebanyak 3 kali pada Kondisi A dan Kondisi B. |
| Ukuran yang Dicatat | 1. Jumlah akses tidak sah yang berhasil (`x/3`). 2. Kode status HTTP respons (`200`, `401`, `403`, `422`, `429`). 3. Jumlah percobaan sebelum rate limiter memblokir. 4. Apakah setiap percobaan tercatat pada `security_audit_logs` (Ya/Tidak). |
| Pengulangan | Minimal 3 kali untuk Kondisi A dan 3 kali untuk Kondisi B pada setiap sub-skenario. |
| Target Hasil | Kondisi A: eskalasi/manipulasi lolos (3/3 pada simulasi tanpa kontrol). Kondisi B: 0/3 eskalasi berhasil (ditolak HTTP 403), login ke-6 selalu diblokir HTTP 429 (3/3), harga palsu 0/3 diterapkan server, varian terhapus 0/3 lolos (HTTP 422), dan 100% percobaan tercatat di `security_audit_logs`. |

---

### 2.2.3 Eksperimen E3: Inspeksi Rahasia Tersimpan pada Repositori Git dan Berkas APK

| Bagian | Rancangan Eksperimen E3 |
| :--- | :--- |
| ID dan Judul | E3: Pencarian Rahasia Kredensial pada Riwayat Git serta Dekompilasi APK Debug dibandingkan APK Rilis |
| Hipotesis | Pada build tanpa penguatan (Kondisi A: `app-debug.apk` tanpa minify/obfuscation dan konfigurasi debug aktif), struktur lengkap 204 kelas aplikasi, URL pengembangan HTTP, dan flag `debuggable=true` mudah dibaca melalui `jadx` dan `aapt2`. Pada repositori dan build rilis yang diperkuat (Kondisi B: `.gitignore` rahasia + `app-release-unsigned.apk` dengan R8 minify dan Android Keystore), tidak ditemukan rahasia bocor pada riwayat Git (`0` temuan `gitleaks`), `debuggable=false`, `allowBackup=false`, dan kode aplikasi ter-obfuscate. |
| Kontrol yang Diuji | Pemblokiran rahasia `.gitignore`, Android Keystore `EncryptedSharedPreferences` (AES-256-GCM), R8 `isMinifyEnabled=true`, `isShrinkResources=true`, `isDebuggable=false`, dan `allowBackup="false"` (Persyaratan SR-08, SR-09, SR-10). |
| Kondisi A (Tanpa Kontrol) | Berkas `app-debug.apk` (tanpa R8 minify, `debuggable=true`, `cleartextTrafficPermitted="true"`) dan pemeriksaan sampel simulasi berkas rahasia di folder uji lokal terisolasi (di luar commit produksi) untuk membuktikan `gitleaks` mampu mendeteksi kebocoran. |
| Kondisi B (Dengan Kontrol) | Repositori Git aktual (`main`) dan berkas `app-release-unsigned.apk` (R8 minify aktif, `debuggable=false`, `allowBackup="false"`, `cleartextTrafficPermitted="false"`). |
| Prosedur Langkah demi Langkah | 1. Jalankan `gitleaks detect --source .` pada repositori Git untuk memeriksa seluruh riwayat commit (Kondisi B), dan bandingkan dengan pemindaian `gitleaks detect --no-git` pada berkas uji dummy berisi pola kunci palsu di direktori sementara lab (Kondisi A) guna memvalidasi sensitivitas detektor. 2. Jalankan `aapt2 dump badging` dan `aapt2 dump xmltree` pada `app-debug.apk` (Kondisi A) dan `app-release-unsigned.apk` (Kondisi B) untuk membandingkan flag `debuggable`, `allowBackup`, dan daftar izin. 3. Dekompilasi kedua APK menggunakan `jadx 1.5.7`, hitung jumlah kelas yang terbaca utuh di paket `com.bombombakery.app`, periksa isi `network_security_config.xml`, serta cari string kunci privat, kata sandi seed, dan URL HTTP lokal. 4. Verifikasi manual apabila ada temuan indikasi (misalnya konstanta SDK Google) untuk membedakan temuan nyata dan positif palsu. 5. Ulangi langkah 1 sampai 3 sebanyak 3 kali secara konsisten dan catat hasilnya. |
| Ukuran yang Dicatat | 1. Jumlah rahasia bocor pada riwayat Git (`gitleaks`). 2. Jumlah kelas sumber aplikasi yang terbaca utuh setelah dekompilasi `jadx`. 3. Status `debuggable`, `allowBackup`, dan `cleartextTrafficPermitted`. 4. Jumlah rahasia nyata (private key/password) ditemukan di APK (`x/3`). |
| Pengulangan | Minimal 3 kali pemeriksaan terverifikasi untuk Kondisi A dan Kondisi B. |
| Target Hasil | Kondisi A: `gitleaks` mendeteksi 3/3 pola kunci dummy di folder uji; `jadx` membaca utuh 204 kelas pada `app-debug.apk` dengan `debuggable=true` dan `cleartextTrafficPermitted="true"`. Kondisi B: `gitleaks` mencatat 0/3 rahasia bocor di seluruh riwayat Git; APK rilis menyusut menjadi 8 kelas entry point manifest dengan `debuggable=false`, `allowBackup=false`, `cleartextTrafficPermitted="false"`, dan 0/3 rahasia nyata ditemukan. |
