# Siklus 1: Analisis Insiden Cermin dan Kotak Kasus

**Mata Kuliah:** Keamanan Informasi (PBL Terintegrasi)  
**Proyek:** Bombom Bakery Management System  
**Kelompok:** Kelompok 3, Program Studi Teknik Komputer dan Jaringan, Jurusan Teknik Informatika dan Komputer, Politeknik Negeri Ujung Pandang  

| Nama Anggota | NIM | Peran Siklus 1 | Peran Siklus 2 | Peran Siklus 3 |
| :--- | :--- | :--- | :--- | :--- |
| Muh. Wahyu Aditya H. | 47124070 | Arsitek dan Analis | Penguji dan Insinyur | Insinyur dan Arsitek |
| Aisyah | 47124071 | Insinyur | Analis | Penguji |
| Andi Sulistiani Kamil | 47124055 | Penguji | Arsitek | Analis |

---

## Bagian 1: Analisis Insiden Cermin

### 1.1 Gambaran Umum Insiden
Pada bulan Juli 2025, aplikasi mobile bernama Tea yang bergerak di bidang layanan verifikasi dan keselamatan kencan mengalami dua kejadian kebocoran data dalam waktu berdekatan. Saat insiden berlangsung, jumlah pengguna aplikasi tersebut diperkirakan telah mencapai sekitar 4 juta pengguna dan sempat menempati peringkat teratas kategori aplikasi gratis di Apple App Store. Untuk mencegah akun palsu, aplikasi Tea mengharuskan pengguna baru mengunggah foto swafoto beserta dokumen identitas resmi seperti SIM atau paspor.

Kejadian pada aplikasi Tea dipilih sebagai studi kasus pembanding bagi Bombom Bakery Management System karena keduanya memiliki kemiripan arsitektur teknis. Kedua aplikasi berjalan di perangkat mobile, memanfaatkan layanan Google Firebase, berkomunikasi dengan layanan API backend, serta mengelola berkas gambar dan data internal yang tidak boleh diakses secara sembarangan oleh pihak luar.

### 1.2 Kronologi Kejadian
Berdasarkan pemberitaan sejumlah media teknologi dan laporan peneliti keamanan, rangkaian peristiwa kebocoran data pada aplikasi Tea berlangsung sebagai berikut:

| Waktu | Rangkaian Peristiwa |
| :--- | :--- |
| Sebelum Februari 2024 | Pengembang menyimpan berkas gambar verifikasi pengguna dan lampiran percakapan pada sebuah bucket Google Firebase Storage. Sistem penyimpanan tersebut kemudian menjadi sistem arsip lama (legacy), namun tidak dinonaktifkan dan dibiarkan tanpa aturan pembatasan akses. |
| Pertengahan Juli 2025 | Jumlah unduhan aplikasi Tea meningkat pesat hingga menembus sekitar 4 juta pengguna. Popularitas tersebut memicu perhatian dari komunitas daring, termasuk pihak yang mencari celah teknis pada infrastruktur aplikasi. |
| 24 Juli 2025 | Sejumlah pengguna pada forum publik (4chan) mulai menelusuri konfigurasi jaringan serta endpoint layanan cloud yang terhubung dengan aplikasi Tea. |
| 25 Juli 2025 | Ditemukan bucket Firebase Storage milik Tea yang dapat dibaca langsung melalui internet tanpa autentikasi. Media investigasi 404 Media memverifikasi bahwa sekitar 72.000 berkas gambar terekspos, terdiri atas kurang lebih 13.000 foto verifikasi dan kartu identitas serta sekitar 59.000 gambar dari unggahan, komentar, dan pesan langsung. Berkas yang bocor segera diunduh massal dan disebarkan ke forum serta situs torrent. |
| 27 hingga 28 Juli 2025 | Pengelola Tea menyampaikan pernyataan resmi yang mengakui adanya akses tidak sah terhadap sistem penyimpanan arsip bagi pengguna yang mendaftar sebelum Februari 2024. Tidak lama berselang, peneliti keamanan independen Kasra Rahjerdi yang bekerja sama dengan 404 Media mengungkap celah kedua yang terpisah, yakni kelemahan endpoint API yang memungkinkan pengambilan lebih dari 1,1 juta pesan pribadi (direct message) sejak awal 2023. |
| Akhir Juli 2025 | Pengelola Tea menunjuk pihak keamanan siber eksternal untuk menangani insiden, menutup akses penyimpanan serta endpoint bermasalah, dan menonaktifkan sementara fitur pesan langsung. Insiden ini turut memicu penyelidikan dari otoritas perlindungan konsumen dan tuntutan hukum terkait privasi data. |

### 1.3 Jalur Serangan
Pada kedua kebocoran tersebut, pihak luar tidak perlu mengeksploitasi kerentanan perangkat lunak yang rumit. Akses tidak sah berhasil dilakukan melalui enumerasi konfigurasi aplikasi mobile dan pengiriman permintaan langsung ke layanan cloud serta endpoint API.

```mermaid
flowchart TD
    A["Pihak Eksternal / Penyerang"] --> B["1. Inspeksi konfigurasi Firebase dan lalu lintas API aplikasi mobile"]
    B --> C1["2a. Akses ke bucket Firebase Storage lama tanpa security rules"]
    B --> C2["2b. Permintaan ke endpoint API pesan tanpa pemeriksaan hak akses"]
    C1 --> D1["Pengunduhan langsung berkas tanpa token autentikasi"]
    C2 --> D2["Pengambilan data percakapan milik pengguna lain"]
    D1 --> E1["Kebocoran sekitar 72.000 gambar (13.000 foto identitas dan 59.000 lampiran)"]
    D2 --> E2["Kebocoran lebih dari 1,1 juta pesan pribadi dan nomor telepon"]
    E1 --> F["Penyebaran data ke publik, pelanggaran privasi, dan dampak hukum"]
    E2 --> F
```

### 1.4 Analisis Akar Masalah
Ditinjau berdasarkan kerangka OWASP Mobile Top 10 (2024) dan OWASP MASVS v2.1, terdapat empat faktor teknis yang menjadi penyebab utama insiden Tea:

1. **Kesalahan konfigurasi layanan cloud (OWASP M8: Security Misconfiguration, CWE-732).** Bucket Firebase Storage dibiarkan dalam status dapat dibaca publik tanpa aturan yang memeriksa status autentikasi pengguna. Pengembang berasumsi bahwa alamat penyimpanan yang tidak dipublikasikan tidak akan diketahui pihak luar, padahal alamat layanan cloud pada aplikasi mobile dapat diketahui melalui analisis paket aplikasi atau pemantauan trafik jaringan.
2. **Kelemahan otorisasi di sisi server (OWASP M3: Insecure Authentication/Authorization, CWE-284).** Pada kebocoran kedua, server API tidak memverifikasi secara ketat apakah akun yang mengirim permintaan memang memiliki hak akses atas data pesan yang diminta. Perlindungan akses yang hanya bergantung pada antarmuka aplikasi mudah dilewati ketika permintaan dikirim langsung ke endpoint API.
3. **Pengelolaan sistem lama yang tidak tuntas (OWASP M9: Insecure Data Storage).** Data verifikasi dari periode sebelum Februari 2024 tetap tersimpan pada sistem lama tanpa penghapusan berkala maupun pembaruan aturan keamanan. Aset lama yang terabaikan menjadi titik masuk yang paling mudah dimanfaatkan.
4. **Minimnya deteksi anomali dan pencatatan akses.** Pengambilan puluhan ribu berkas gambar dan jutaan data pesan tidak memicu peringatan dini di sistem internal. Pengelola baru mengetahui kebocoran setelah berkas tersebar luas di internet.

### 1.5 Tiga Pelajaran untuk Bombom Bakery Management System
Hasil analisis kasus Tea dijadikan dasar perancangan kendali keamanan pada Bombom Bakery Management System melalui tiga penerapan utama berikut:

1. **Penegakan otorisasi dan aturan bisnis dilakukan di server Laravel, bukan di antarmuka Android.** Pada Bombom Bakery terdapat perbedaan hak akses antara akun staf (Admin) dan pemilik (Superadmin). Apabila pembatasan hanya dilakukan dengan menyembunyikan tombol di aplikasi Android, pengguna yang memiliki token Admin tetap dapat meminta data laporan keuangan atau daftar pengguna secara langsung melalui endpoint `/api/reports/summary`, `/api/reports/export`, atau `/api/users`. Oleh karena itu, pemeriksaan peran wajib dipasang melalui middleware `auth:sanctum` dan `role:superadmin` di berkas `backend/routes/api.php` agar permintaan tidak sah langsung ditolak dengan kode status HTTP 403. Selain itu, perhitungan harga jual lima saluran penjualan selalu dihitung di server berdasarkan tabel `channel_prices`, bukan menerima nilai harga dari aplikasi klien.
2. **Penutupan jalur akses lama dan perlindungan berkas kredensial Firebase.** Agar tidak mengulangi kesalahan sistem lama pada kasus Tea, endpoint login kata sandi lama (`/api/login`) disediakan opsi penonaktifan di lingkungan produksi melalui variabel `AUTH_PASSWORD_LOGIN_ENABLED=false` pada berkas konfigurasi lingkungan, sehingga autentikasi produksi wajib melalui verifikasi token Firebase. Seluruh berkas sensitif seperti `.env`, `google-services.json`, `firebase-credentials.json`, dan berkas keystore rilis diblokir melalui `.gitignore` agar tidak masuk ke repositori GitHub. Pada aplikasi Android versi rilis, lalu lintas HTTP tidak terenkripsi dimatikan melalui pengaturan `cleartextTrafficPermitted="false"`.
3. **Pencatatan peristiwa keamanan (audit logging) untuk deteksi dini.** Pengambilan data tidak sah atau percobaan penyalahgunaan fitur harus meninggalkan jejak yang dapat diawasi pemilik usaha. Pada backend Bombom Bakery, peristiwa sensitif seperti kegagalan login, penolakan token Firebase, akses ditolak (HTTP 403), perubahan harga saluran, koreksi stok manual, pembatalan pesanan, penghapusan produk atau varian, ekspor laporan Excel, dan perubahan data pengguna dicatat ke tabel `security_audit_logs`. Catatan tersebut ditampilkan pada menu Log Keamanan di akun Superadmin agar pemilik dapat memantau aktivitas mencurigakan.

### 1.6 Daftar Referensi
1. 404 Media. (2025, 25 dan 28 Juli). Laporan investigasi kebocoran 72.000 gambar pada bucket Firebase Storage aplikasi Tea serta temuan kerentanan kedua yang mengekspos lebih dari 1,1 juta pesan pribadi bersama peneliti keamanan Kasra Rahjerdi. Diakses melalui 404media.co.
2. TechCrunch. (2025, Juli). Pemberitaan dua insiden kebocoran data beruntun aplikasi Tea yang mencakup penyimpanan Firebase lama dan penghentian sementara fitur pesan langsung. Diakses melalui techcrunch.com.
3. The Guardian. (2025, Juli). Laporan perkembangan lonjakan pengguna aplikasi Tea, pengunduhan massal foto verifikasi di forum 4chan, dan dampak privasi bagi pengguna terdampak. Diakses melalui theguardian.com.
4. Forbes. (2025, Juli). Analisis teknis kesalahan konfigurasi bucket Google Firebase tanpa autentikasi dan aturan keamanan pada insiden kebocoran data aplikasi Tea. Diakses melalui forbes.com.
5. Business Insider. (2025, Juli). Kronologi kebocoran data aplikasi Tea serta pernyataan resmi pengembang terkait sistem arsip data pengguna sebelum Februari 2024. Diakses melalui businessinsider.com.
6. OWASP Foundation. (2024). OWASP Mobile Application Security Verification Standard (MASVS) v2.1 dan OWASP Mobile Top 10 (2024): M3 (Insecure Authentication/Authorization), M8 (Security Misconfiguration), dan M9 (Insecure Data Storage). Diakses melalui mas.owasp.org.

---

## Bagian 2: Kotak Kasus (Ringkasan Satu Halaman)

### Judul Kasus: Kebocoran Data pada Aplikasi Mobile Tea (Juli 2025)
**Penyusun:** Kelompok 3 (Bombom Bakery Management System)

#### Ringkasan
Pada Juli 2025, aplikasi mobile Tea yang memiliki sekitar 4 juta pengguna mengalami dua kebocoran data dalam kurun waktu beberapa hari. Kebocoran pertama berasal dari bucket Google Firebase Storage sistem lama yang terbuka tanpa aturan akses, menyebabkan sekitar 72.000 berkas gambar (termasuk 13.000 foto verifikasi dan kartu identitas) dapat diunduh bebas. Kebocoran kedua berasal dari celah otorisasi endpoint API yang membuka akses terhadap lebih dari 1,1 juta pesan pribadi pengguna. Kasus ini relevan dengan Bombom Bakery karena sama-sama menggunakan aplikasi mobile, layanan Firebase, dan REST API.

#### Garis Waktu Singkat
- **Sebelum Februari 2024:** Berkas gambar verifikasi dan lampiran disimpan di bucket Firebase Storage tanpa aturan pembatasan akses.
- **Pertengahan Juli 2025:** Aplikasi Tea mencapai puncak unduhan di App Store (~4 juta pengguna).
- **25 Juli 2025:** Bucket Firebase terbuka ditemukan di forum publik; 404 Media memverifikasi paparan sekitar 72.000 gambar.
- **27 hingga 28 Juli 2025:** Peneliti keamanan mengungkap celah API kedua yang mengekspos lebih dari 1,1 juta pesan pribadi; fitur pesan langsung dimatikan sementara.

#### Diagram Jalur Serangan
```mermaid
flowchart LR
    P["Pihak Luar"] -->|"Analisis konfigurasi aplikasi"| S1["Firebase Storage Lama (Akses Publik)"]
    P -->|"Permintaan API tanpa otorisasi"| S2["Endpoint API Pesan"]
    S1 --> R1["72.000 Gambar dan Foto ID Bocor"]
    S2 --> R2["1,1 Juta Pesan Pribadi Bocor"]
```

#### Tiga Pelajaran Utama untuk Bombom Bakery
1. Otorisasi peran (Admin dan Superadmin), validasi harga lima kanal, dan penguncian stok harus diperiksa sepenuhnya di server Laravel, bukan hanya di tampilan Android.
2. Konfigurasi rahasia Firebase dan `.env` wajib dijaga di luar repositori Git, endpoint login lama harus dapat dimatikan pada produksi, dan komunikasi versi rilis wajib memakai HTTPS.
3. Setiap upaya login gagal, akses ditolak (HTTP 403), dan perubahan data sensitif harus dicatat ke `security_audit_logs` agar anomali dapat dideteksi sejak awal.

#### Lima Pertanyaan Diskusi
1. Mengapa menyembunyikan tombol menu di antarmuka aplikasi Android atau mengandalkan alamat URL penyimpanan yang tidak dipublikasikan tidak cukup untuk melindungi data di server?
2. Apa risiko yang muncul apabila endpoint atau sistem penyimpanan lama (legacy) tetap dibiarkan aktif setelah aplikasi mengalami pembaruan arsitektur?
3. Apabila berkas kredensial Firebase atau token sesi Superadmin pada Bombom Bakery bocor ke pihak luar, aset bisnis apa saja yang paling terdampak?
4. Bagaimana peran pembatasan laju permintaan (rate limiting) dan pencatatan log keamanan (audit log) dalam membantu pemilik usaha mendeteksi penyalahgunaan sistem?
5. Berdasarkan Undang-Undang Perlindungan Data Pribadi (UU PDP) di Indonesia, langkah pelaporan dan penanganan apa saja yang wajib dilakukan pengelola sistem jika data pribadi pengguna atau karyawan mengalami kebocoran?
