# Siklus 1: Data Flow Diagram (DFD), Batas Kepercayaan, dan Inventaris Aset

**Mata Kuliah:** Keamanan Informasi (PBL Terintegrasi)  
**Proyek:** Bombom Bakery Management System  
**Kelompok:** Kelompok 3, Program Studi Teknik Komputer dan Jaringan, Jurusan Teknik Informatika dan Komputer, Politeknik Negeri Ujung Pandang  
**Gerbang Evaluasi:** G1 (Siklus 1: Merancang Aman)

---

## 1.1 Tujuan Pemetaan
Dokumen ini memetakan pergerakan data pada Bombom Bakery Management System, menetapkan batas kepercayaan (trust boundary) antar zona sistem, serta mendaftar aset informasi yang perlu dilindungi beserta tingkat risikonya terhadap operasional mitra UMKM Bombom Bakery. Penomoran elemen dalam dokumen ini (`E`, `P`, `DS`, `DF`, `TB`, dan `A`) digunakan secara konsisten sebagai rujukan pada dokumen model ancaman STRIDE dan persyaratan keamanan.

---

## 1.2 Data Flow Diagram (DFD Level 1) dan Batas Kepercayaan

```mermaid
flowchart TB
    E1["E1: Superadmin (Pemilik Bombom Bakery)"]
    E2["E2: Admin (Staf Outlet, 6 Orang)"]

    subgraph TB1["TB-1: Zona Perangkat Android Pengguna"]
        P1["P1: Aplikasi Android\n(Kotlin, Material 3, Retrofit, Coil)"]
        DS1[("DS1: Android Keystore\nEncryptedSharedPreferences\n(Token Sanctum, Peran, URL Server)")]
        DS2[("DS2: Penyimpanan Perangkat\n(Galeri Foto dan Folder Downloads .xlsx)")]
        P1 <-->|"DF-03: Simpan, baca, dan hapus token sesi"| DS1
        P1 <-->|"DF-09: Baca foto galeri dan simpan berkas .xlsx"| DS2
    end

    subgraph TB2["TB-2: Zona Layanan Identitas Eksternal"]
        E3["E3: Google Firebase Authentication\n(Autentikasi Email/Password dan Penerbit JWT)"]
    end

    subgraph TB3["TB-3: Zona Server Backend dan Basis Data Internal"]
        P2["P2: Modul Autentikasi, RBAC, dan Rate Limit\n(AuthController, FirebaseAuthService,\nEnsureRole, throttle)"]
        P3["P3: Modul Operasional dan Stok Atomik\n(OrderController, StockService,\nProductController, ExpenseController)"]
        P4["P4: Modul Laporan, Ekspor Excel, dan User\n(ReportController, OpenSpout,\nUserController - Khusus Superadmin)"]
        DS3[("DS3: Basis Data MySQL bombom_bakery\n(users, personal_access_tokens, orders,\nchannel_prices, stock_histories, expenses, security_audit_logs)")]
        DS4[("DS4: Sistem Berkas dan Rahasia Server\n(storage/app/public/products, .env,\nfirebase-credentials.json)")]

        P2 <-->|"DF-05: Verifikasi akun, token, dan catat audit log"| DS3
        P2 -.->|"DF-06: Baca kredensial service account"| DS4
        P3 <-->|"DF-07: Transaksi pesanan, harga kanal, row lock stok"| DS3
        P3 <-->|"DF-08: Simpan dan sajikan foto produk"| DS4
        P4 <-->|"DF-10: Query laporan, manajemen user, baca audit log"| DS3
    end

    E1 -->|"DF-01: Login, pantau laporan, kelola admin"| P1
    E2 -->|"DF-01: Login, input pesanan, produksi, pengeluaran"| P1
    P1 <-->|"DF-02: Kredensial login dan Firebase ID Token (HTTPS)"| E3
    P1 <-->|"DF-04: Permintaan API dan Bearer Token\n(Debug: HTTP LAN / Release: HTTPS)"| P2
    P2 -->|"Lolos autentikasi dan peran operasional"| P3
    P2 -->|"Lolos autentikasi dan role:superadmin"| P4
    P2 <-->|"DF-04b: Verifikasi tanda tangan JWT Firebase (HTTPS)"| E3
    P4 -.->|"Sinkronisasi tambah/nonaktifkan akun (HTTPS)"| E3
```

---

## 1.3 Katalog Aliran Data

| Kode | Sumber dan Tujuan | Jenis Data yang Mengalir | Protokol / Mekanisme | Batas Kepercayaan |
| :--- | :--- | :--- | :--- | :--- |
| DF-01 | E1/E2 ke P1 | Email, kata sandi, data pesanan, jumlah produksi, pengeluaran, permintaan ekspor laporan | Antarmuka layar sentuh Android | Pengguna ke TB-1 |
| DF-02 | P1 dengan E3 | Email dan kata sandi (keluar) serta Firebase ID Token berbentuk JWT (masuk) | HTTPS melalui Firebase Auth SDK | TB-1 dengan TB-2 |
| DF-03 | P1 dengan DS1 | Token sesi Sanctum, nama peran (`admin` atau `superadmin`), alamat URL server | Android Keystore (AES-256-GCM) | Internal TB-1 |
| DF-04 | P1 dengan P2, P3, P4 | Firebase ID Token saat login, header `Authorization: Bearer`, payload JSON transaksi, serta berkas biner `.xlsx` | Kondisi A (Debug): HTTP LAN. Kondisi B (Release): HTTPS/TLS | TB-1 dengan TB-3 |
| DF-04b | P2 dan P4 dengan E3 | Permintaan verifikasi JWT Firebase dan sinkronisasi pembuatan atau penonaktifan akun staf | HTTPS (server-to-server) | TB-3 dengan TB-2 |
| DF-05 | P2 dengan DS3 | Pemeriksaan data `users` (`firebase_uid`, `role`, `is_active`), penyimpanan `personal_access_tokens`, dan pencatatan `security_audit_logs` | Koneksi TCP MySQL lokal (port 3306) | Internal TB-3 |
| DF-06 | DS4 ke P2 | Pembacaan variabel lingkungan `.env` (`APP_KEY`, kredensial database) dan berkas `firebase-credentials.json` | Akses sistem berkas lokal server | Internal TB-3 |
| DF-07 | P3 dengan DS3 | Pembacaan `channel_prices`, penyimpanan `orders` dan `order_items`, penguncian baris (`lockForUpdate`) pada `product_variants`, `stock_histories`, dan `expenses` | Transaksi MySQL (ACID) | Internal TB-3 |
| DF-08 | P3 dengan DS4 | Unggahan foto produk/varian (JPEG, PNG, atau WebP maksimal 2 MB) dan penyajian jalur `/storage/products/` | Sistem berkas lokal dan HTTP/HTTPS statis | Internal TB-3 serta TB-3 ke TB-1 |
| DF-09 | P1 dengan DS2 | Pembacaan gambar dari galeri perangkat untuk dikompresi serta penyimpanan berkas `.xlsx` 4 lembar kerja ke folder Downloads | ContentResolver, MediaStore, FileProvider | Internal TB-1 |
| DF-10 | P4 dengan DS3 | Perhitungan ringkasan omzet, daftar pesanan selesai, pengeluaran, riwayat stok, manajemen akun `users`, dan pembacaan `security_audit_logs` | Koneksi TCP MySQL lokal (port 3306) | Internal TB-3 |

---

## 1.4 Penjelasan Batas Kepercayaan (Trust Boundary)

| Kode | Zona Batas Kepercayaan | Penjelasan dan Titik Rawan |
| :--- | :--- | :--- |
| TB-1 | Perangkat Android Pengguna | Perangkat berada di tangan staf atau pemilik sehingga di luar pengawasan fisik server. Risiko utama meliputi kehilangan perangkat, akses penyimpanan lokal, kebocoran log sistem (Logcat), serta pembongkaran berkas APK untuk membaca kode sumber. Segala masukan dari zona ini tidak boleh langsung dipercaya tanpa validasi ulang di server. |
| TB-2 | Layanan Identitas Eksternal (Google Firebase Auth) | Layanan autentikasi dikelola pihak ketiga. Aplikasi backend tidak boleh hanya memercayai alamat email yang dikirim klien, melainkan harus memverifikasi keabsahan tanda tangan JWT Firebase melalui `FirebaseAuthService` pada koneksi HTTPS. |
| TB-3 | Server Backend Laravel dan Basis Data MySQL | Zona terpercaya yang menjadi pusat penegakan kebijakan keamanan dan integritas data, mencakup validasi token Sanctum, pembatasan laju permintaan (`throttle`), pemeriksaan peran (`role:superadmin`), perhitungan harga resmi lima saluran, penguncian baris stok, serta penyimpanan berkas konfigurasi rahasia. |

---

## 1.5 Inventaris Aset Kritis
Klasifikasi tingkat kepentingan aset dinilai berdasarkan tiga aspek keamanan informasi, yaitu Kerahasiaan (C), Keutuhan (I), dan Ketersediaan (A), dengan tingkatan Rendah, Sedang, Tinggi, dan Kritis.

| ID Aset | Nama Aset | Lokasi (DS / DF) | C | I | A | Pemilik Aset | Dampak Operasional dan Bisnis Apabila Terganggu |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| A-01 | Token Sesi Sanctum dan Firebase ID Token | DS1, DF-02, DF-04, DS3 | Kritis | Kritis | Tinggi | Pengguna dan Sistem | Pihak luar yang memperoleh token dapat masuk sebagai Superadmin atau Admin tanpa mengetahui kata sandi pengguna. |
| A-02 | Berkas Rahasia Server dan Repositori (`.env`, `APP_KEY`, `firebase-credentials.json`, `google-services.json`, Keystore Release) | DS4 dan Lingkungan Pengembangan | Kritis | Kritis | Tinggi | Pengembang dan Pemilik | Kebocoran berkas rahasia ke GitHub atau APK memungkinkan pengambilalihan akun Firebase, akses basis data, atau penandatanganan APK tiruan. |
| A-03 | Data Laporan Keuangan, Omzet, dan Berkas Ekspor `.xlsx` | DS3, DF-04, DS2 | Tinggi | Kritis | Sedang | Superadmin (Pemilik) | Informasi pendapatan dan pengeluaran usaha bocor kepada pihak tidak berhak; perubahan data laporan mengakibatkan kesalahan pengambilan keputusan usaha. |
| A-04 | Harga Lima Saluran Penjualan dan Transaksi Pesanan | DS3 (`channel_prices`, `orders`), DF-07 | Sedang | Kritis | Tinggi | Pemilik dan Staf Outlet | Perubahan harga pesanan secara tidak sah (price tampering) menyebabkan selisih penerimaan uang dan kerugian langsung bagi outlet. |
| A-05 | Data Stok Tiga Angka dan Riwayat Mutasi Stok | DS3 (`product_variants`, `stock_histories`) | Sedang | Kritis | Tinggi | Operasional Outlet | Ketidaksesuaian stok fisik dan stok dipesan mengakibatkan overselling, pesanan batal, atau manipulasi jumlah stok tanpa jejak. |
| A-06 | Data Akun Pengguna dan Hak Akses (`users`) | DS3 dan E3 (Firebase) | Tinggi | Kritis | Tinggi | Superadmin (Pemilik) | Mantan staf yang sudah keluar masih dapat mengakses sistem, atau pengguna berhak rendah dapat menaikkan hak akses menjadi Superadmin. |
| A-07 | Catatan Log Keamanan (`security_audit_logs`) | DS3 | Tinggi | Kritis | Sedang | Superadmin (Pemilik) | Upaya login paksa, pelanggaran hak akses, atau koreksi stok yang mencurigakan tidak dapat ditelusuri sehingga menyulitkan investigasi insiden. |
| A-08 | Katalog Produk, Sepuluh Varian Roti Bombom, dan Foto Produk | DS3, DS4, DF-08 | Rendah | Tinggi | Tinggi | Operasional Outlet | Penghapusan permanen merusak keterkaitan riwayat transaksi lama; unggahan berkas berbahaya yang menyamar sebagai foto berpotensi mengganggu server. |
