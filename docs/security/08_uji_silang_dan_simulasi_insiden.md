# Siklus 3: Panduan Uji Silang Antar Grup dan Simulasi Respons Insiden (UU PDP)

**Mata Kuliah:** Keamanan Informasi (PBL Terintegrasi)  
**Proyek:** Bombom Bakery Management System  
**Kelompok:** Kelompok 3, Program Studi Teknik Komputer dan Jaringan, Jurusan Teknik Informatika dan Komputer, Politeknik Negeri Ujung Pandang  
**Tahapan:** Minggu 13 (Uji Silang) dan Minggu 14 (Simulasi Insiden)

---

## 3.1 Panduan dan Formulir Laporan Uji Silang Antar Grup (Minggu 13)

### 3.1.1 Protokol Pelaksanaan Uji Silang
Pada sesi uji silang di kelas, Kelompok 3 bertukar peran dengan satu grup pasangan: kelompok pasangan menguji Bombom Bakery Management System, dan Kelompok 3 menguji produk milik grup pasangan. Seluruh pengujian wajib mematuhi Lembar Kesepakatan Uji (RoE) pada [06_roe_dan_rencana_eksperimen.md](06_roe_dan_rencana_eksperimen.md):
1. Menandatangani RoE bersama pemilik produk, penguji, dan dosen sebelum mengirim permintaan pertama.
2. Menggunakan jaringan lab lokal terisolasi serta akun dummy (`admin@bombombakery.id` dan `owner@bombombakery.id`) pada basis data dummy.
3. Dilarang menyerang server Firebase publik, repositori milik pihak lain, atau jaringan umum kampus.
4. Setiap temuan wajib disertai langkah reproduksi, bukti (tangkapan layar atau potongan log dengan sensor 4 karakter pertama bila berupa token), tingkat risiko 5x5, dan klasifikasi status (`TERKONFIRMASI`, `INDIKASI`, atau `POSITIF PALSU`).

### 3.1.2 Formulir Laporan Temuan Uji Silang (Siap Diisi Saat Sesi Kelas)

| Kode Temuan | Komponen / Endpoint Diuji | Deskripsi Singkat Temuan | Langkah Reproduksi | Skor Risiko 5x5 (L x I) | Status Verifikasi | Tindakan Perbaikan / Commit |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| XS-01 | `[Isi saat sesi uji silang]` | `[Uraian temuan dari grup penguji]` | `[Langkah 1, 2, 3]` | `[Skor]` | `[TERKONFIRMASI / INDIKASI / POSITIF PALSU]` | `[Nomor commit atau alasan penerimaan risiko]` |
| XS-02 | `[Isi saat sesi uji silang]` | `[Uraian temuan dari grup penguji]` | `[Langkah 1, 2, 3]` | `[Skor]` | `[TERKONFIRMASI / INDIKASI / POSITIF PALSU]` | `[Nomor commit atau alasan penerimaan risiko]` |

*Catatan: Apabila grup penguji tidak menemukan celah berisiko Sedang ke atas, seluruh skenario yang dicoba tetap dicatat dalam tabel di atas dengan status pengujian lengkap sebagai bukti bahwa pengujian telah dilaksanakan.*

---

## 3.2 Simulasi dan Rencana Respons Insiden Keamanan (Minggu 14)

Simulasi insiden dirancang untuk menguji kesiapan operasional Bombom Bakery apabila terjadi pelanggaran keamanan di luar dugaan. Dua skenario insiden yang paling relevan dengan arsitektur Bombom Bakery disusun lengkap melalui empat tahap respons insiden (Deteksi, Penahanan, Pemulihan, dan Komunikasi) beserta kepatuhan terhadap **Undang-Undang Nomor 27 Tahun 2022 tentang Pelindungan Data Pribadi (UU PDP)**.

---

### Skenario 1: Perangkat HP Staf Hilang atau Mantan Staf Menyalahgunakan Akun

**Gambaran Skenario:** Seorang staf outlet yang baru mengundurkan diri (atau perangkat HP kasir hilang di luar toko) masih terpasang aplikasi Bombom Bakery dan mencoba membuka data omzet atau mengubah stok dari luar jam kerja.

#### Tahap 1: Deteksi
- Pemilik (Superadmin) membuka menu **Log Keamanan Terbaru** pada layar Akun Android (`GET /api/audit-logs`) atau memeriksa tabel `security_audit_logs` di basis data.
- Indikator anomali yang diperiksa: munculnya event `access_denied` (HTTP 403), `stock_adjusted`, `order_cancelled`, atau `login_success` dari alamat IP dan waktu di luar jadwal shift outlet.

#### Tahap 2: Penahanan (Containment)
1. Pemilik masuk ke menu **Kelola Akun Admin** dan segera mengubah status akun staf tersebut menjadi **Nonaktif** (`PATCH /api/users/{id}` dengan `is_active = false`).
2. Di server Laravel (`UserController.php`), perubahan status tersebut secara otomatis **menghapus seluruh token Sanctum aktif** milik akun terkait pada tabel `personal_access_tokens` dan menyinkronkan status nonaktif ke Firebase Authentication.
3. Dalam hitungan detik, perangkat yang hilang atau akun mantan staf langsung menerima respons `HTTP 401` dan dipaksa keluar (logout) oleh `TokenManager.notifyUnauthorized()`.

#### Tahap 3: Pemulihan (Recovery)
1. Pemilik memeriksa tab **Riwayat Mutasi Stok** dan daftar pesanan pada rentang waktu kejadian untuk memastikan tidak ada pesanan fiktif atau koreksi stok tidak sah.
2. Apabila terdapat selisih stok akibat penyalahgunaan, pemilik melakukan penyesuaian ulang melalui fitur **Koreksi Stok Manual** disertai alasan audit yang tercatat permanen pada `stock_histories` dan `security_audit_logs`.
3. Untuk perangkat baru atau staf pengganti, pemilik menerbitkan akun baru dengan email dan kata sandi unik (tidak membagikan satu akun untuk banyak orang).

#### Tahap 4: Komunikasi dan Kepatuhan UU PDP
- Pemilik menginformasikan kepada seluruh staf outlet aktif mengenai penonaktifan akun dan mengingatkan kebijakan kunci layar PIN/biometrik perangkat.
- Apabila data pribadi pelanggan (nama dan nomor kontak pelanggan yang tersimpan pada pesanan) atau data pribadi staf terbukti diakses pihak tidak berwenang, pengelola usaha menyiapkan pemberitahuan tertulis sesuai **Pasal 46 UU Nomor 27 Tahun 2022 (UU PDP)** dalam batas waktu **paling lambat 3 x 24 jam** sejak insiden diketahui.

---

### Skenario 2: Berkas Kredensial Firebase (`firebase-credentials.json`) atau `.env` Bocor ke Pihak Luar

**Gambaran Skenario:** Salah satu pengembang tidak sengaja menyalin berkas `firebase-credentials.json` atau `.env` ke layanan berbagi berkas publik, sehingga pihak luar memperoleh kunci *service account* Firebase atau `APP_KEY` Laravel.

#### Tahap 1: Deteksi
- Pemindaian berkala `gitleaks detect` mendeteksi kecocokan kunci privat, atau ditemukan lonjakan event `firebase_login_unregistered`, `user_created`, dan `login_failed` pada `security_audit_logs` maupun log aktivitas Google Cloud / Firebase Console.

#### Tahap 2: Penahanan (Containment)
1. **Cabut kunci segera:** Masuk ke Google Cloud IAM / Firebase Console, hapus (*revoke*) kunci *private key* pada Service Account yang bocor sehingga berkas `firebase-credentials.json` lama langsung tidak berlaku.
2. **Hentikan sesi aktif massal:** Hapus seluruh token pada tabel `personal_access_tokens` di MySQL (`TRUNCATE TABLE personal_access_tokens;`) dan pastikan `AUTH_PASSWORD_LOGIN_ENABLED=false` pada produksi.
3. **Bersihkan paparan:** Hapus berkas yang terunggah di lokasi publik; apabila pernah masuk ke riwayat Git, lakukan rotasi kunci terlebih dahulu lalu bersihkan riwayat sensitif (catatan: rotasi kunci selalu lebih utama daripada sekadar menghapus commit karena kunci yang sudah pernah publik harus dianggap telah disalin).

#### Tahap 3: Pemulihan (Recovery)
1. Terbitkan pasangan kunci Service Account Firebase baru dan pasang secara aman di server (`backend/storage/app/firebase/firebase-credentials.json` dengan hak akses baca terbatas untuk pengguna web server).
2. Rotasi kredensial yang terdampak pada berkas `.env` (`APP_KEY`, kata sandi basis data MySQL) dan jalankan `php artisan config:clear`.
3. Audit tabel `users` dan daftar pengguna di Firebase Console untuk memastikan tidak ada akun Superadmin tambahan yang dibuat penyerang.
4. Minta seluruh staf dan pemilik melakukan login ulang melalui Firebase Authentication.
5. Jalankan `gitleaks detect --source .` dan `php artisan test` untuk memastikan sistem kembali bersih dan normal.

#### Tahap 4: Komunikasi dan Kewajiban Pemberitahuan Menurut UU PDP (Pasal 46)
Mengacu pada **Pasal 46 ayat (1) dan (2) UU Nomor 27 Tahun 2022 tentang Pelindungan Data Pribadi**, apabila kegagalan pelindungan data pribadi benar-benar terjadi dan menyangkut data pribadi yang tersimpan di sistem (seperti nama, email staf, serta nama dan kontak pemesan), pengendali data pribadi (pemilik Bombom Bakery) wajib menyampaikan **pemberitahuan secara tertulis paling lambat 3 x 24 jam** kepada:
1. **Subjek Data Pribadi** yang terdampak (staf dan/atau pelanggan yang datanya terekspos).
2. **Lembaga Pelindungan Data Pribadi** yang berwenang.

Pemberitahuan tertulis tersebut sekurang-kurangnya memuat tiga informasi wajib sesuai Pasal 46 ayat (2) UU PDP:
1. **Data Pribadi yang terungkap:** rincian jenis data yang terdampak (misalnya nama, alamat email akun, atau nomor kontak pemesan).
2. **Kapan dan bagaimana Data Pribadi terungkap:** waktu perkiraan terjadinya kebocoran serta penyebab teknis yang telah diverifikasi.
3. **Upaya penanganan dan pemulihan:** langkah konkret yang sudah dijalankan (pencabutan kunci Firebase, penghapusan seluruh token sesi aktif, rotasi kredensial server, dan penguatan pemantauan audit log) beserta saran bagi pihak terdampak (misalnya penggantian kata sandi).
