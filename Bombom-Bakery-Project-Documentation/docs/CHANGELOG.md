# Changelog

Catat perubahan keputusan, kebutuhan, desain, dan implementasi di sini.

## Baseline — 2026-11-18

- Nama proyek ditetapkan: Bombom Bakery Management System.
- Aplikasi internal Android.
- Stack awal: Kotlin, XML, Firebase Authentication, Firebase Realtime Database.
- Mockup awal menggunakan HTML/CSS.
- Role hanya Superadmin dan Admin.
- Semua pesanan dari semua kanal dicatat manual ke aplikasi.
- Stok fisik dikurangi ketika pesanan selesai (`completed`).
- Pesanan terkonfirmasi mengalokasikan stok.
- Admin mencatat stok hasil produksi.
- Inventory hanya produk jadi, bukan bahan baku.
- Harga dapat berbeda berdasarkan kanal.
- Keuangan hanya mencatat nilai penjualan dan pengeluaran (tanpa HPP/laba bersih di MVP).
- Laporan diekspor ke Excel `.xlsx`.
- Identitas visual mengacu pada logo Bombom Bakery dan palet Warm Bakery.

## Revisi Arsitektur & Aturan Bisnis — 2026-11-19

- **Backend:** Beralih dari Firebase Realtime Database ke **Laravel 13 REST API + MySQL + Laravel Sanctum** (mengikuti arahan dosen & memudahkan pembuktian kontrol server-side pada PBL Keamanan Informasi).
- **Status Pesanan:** Disederhanakan dari 6 status menjadi **4 status**: `pending` (Menunggu), `confirmed` (Dikonfirmasi), `completed` (Selesai), `cancelled` (Dibatalkan).
- **Hak Akses Role:** `Admin` dapat mengubah harga katalog per kanal dan mencatat pengeluaran operasional; **Laporan Keuangan, Ekspor Excel, Kelola Admin, & Log Keamanan** hanya dapat diakses oleh `Superadmin`.
- **Integrasi PBL Keamanan Informasi:** Tim beranggotakan 3 orang (Muh Wahyu Aditya H, Andi Sulistiani Kamil, Aisyah) dengan Wahyu merangkap peran ganda per siklus; seluruh artefak pengembangan disatukan dalam 1 monorepo Git.

## Integrasi Hybrid Firebase Auth + MySQL, UI Pilihan A, & UX Pemesanan — 2026-11-26

- **Keputusan sebelumnya:** Login hanya memakai Laravel email/password lokal; UI memakai kartu kotak standar; belum ada foto produk asli; ekspor `.xlsx` memicu `NetworkOnMainThreadException`.
- **Keputusan baru:**
  - **Hybrid Auth + DB:** Android memakai **Firebase Authentication** (ID Token JWT) yang diverifikasi Laravel via `kreait/laravel-firebase` (`POST /api/auth/firebase-login`) dan disinkronkan ke tabel `users` MySQL (`firebase_uid`). Pembuatan/penonaktifan Admin oleh Superadmin tersinkron otomatis ke Firebase Auth & MySQL.
  - **Fix Ekspor `.xlsx`:** Streaming download dipindahkan ke `Dispatchers.IO` (`ReportRepository.kt`), disimpan via `MediaStore` / `FileProvider`, dan diverifikasi oleh PHPUnit OpenSpout workbook test.
  - **Desain UI Pilihan A (*Soft Buttercream + Espresso Hero*):** Background `#FFFBF2`, hero card espresso `#573416 -> #351D0A`, aksen honey gold `#FED33C`, floating pill bottom navigation, Splash Screen Android 12+, icon launcher logo Bombom Bakery, dan notifikasi kapsul (`CapsuleNotifier.kt`).
  - **Katalog & Foto Asli Roti Bombom:** Seed 10 varian resmi Roti Bombom + foto asli, harga kanal nyata (1 rasa Rp16.000 / 2 rasa Rp18.000; GoFood/GrabFood/ShopeeFood +Rp5.000; WhatsApp = Outlet), serta `SoftDeletes` produk & varian.
  - **UX Pemesanan Ringkas ala GoFood:** Dashboard bersih (Top 10 terlaris + badge `Habis` terkunci), halaman `Semua Menu` (search & filter), `Pesanan Baru` model keranjang + popup `+ Menu Lain`, dan tombol `+` di tab Pesanan dihapus.
- **Alasan:** Menyelaraskan RPP (Firebase) + saran dosen (Laravel MySQL), memperbaiki bug ekspor, dan membuat operasional kasir secepat mungkin di outlet.
- **Dokumen/fitur terdampak:** `backend/` (Auth, User, Product, Report, Seeder), `android/` (seluruh layar UI & repository), `HANDOFF_REVISI_UI_FIREBASE.md`.

## Hardening Keamanan Kondisi B & Audit Log Superadmin — 2026-12-04

- **Keputusan sebelumnya:** Token Sanctum tanpa batas kedaluwarsa (`expiration = null`), audit log baru mencatat login/logout/RBAC/user, rule `exists` order belum memfilter `deleted_at`, fallback `/api/login` selalu aktif, dan foto seed hanya ada di `storage/app/public/` (diabaikan `.gitignore`).
- **Keputusan baru:**
  - Mengatur masa berlaku token Sanctum default `1440` menit (24 jam) via `SANCTUM_TOKEN_EXPIRATION`.
  - Menambahkan switch `.env` `AUTH_PASSWORD_LOGIN_ENABLED` agar endpoint fallback `/api/login` dapat dimatikan di mode produksi (wajib Firebase Auth).
  - Memperketat validasi `OrderController::store` dengan `whereNull('deleted_at')` agar varian `SoftDeleted` ditolak (`422`).
  - Melengkapi pencatatan `SecurityAuditLog` pada aksi sensitif (`price_updated`, `stock_adjusted`, `order_cancelled`, `product_deleted`, `variant_deleted`, `report_exported`) dan menambahkan panel **Log Keamanan Terbaru** khusus Superadmin di `AccountActivity` Android.
  - Menyalin 11 foto produk seeder ke `backend/database/seeders/assets/products/` (terlacak Git) dengan auto-sync di `DatabaseSeeder.php`.
- **Verifikasi:** PHPUnit lulus `11/11` (122 assertions); Android lulus `testDebugUnitTest`, `assembleDebug`, `lintVitalRelease`, dan `assembleRelease` (R8 minify).
- **Dokumen/fitur terdampak:** `backend/config/sanctum.php`, `backend/config/auth.php`, controllers API, `DatabaseSeeder.php`, `AccountActivity` Android, `DATABASE_DESIGN.md`, `TESTING_PLAN.md`.

---

## Format pencatatan perubahan

Untuk setiap perubahan berikutnya, catat:
- Tanggal.
- Keputusan sebelumnya.
- Keputusan baru.
- Alasan.
- Dokumen/fitur terdampak.
- Persetujuan pengguna.
