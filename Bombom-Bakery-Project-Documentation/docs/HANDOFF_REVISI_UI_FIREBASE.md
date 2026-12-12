# Handoff Blueprint — Revisi Total UI/UX, Firebase Auth + MySQL, & Fix Ekspor Excel

Dokumen ini adalah ringkasan final hasil diskusi & desain yang sudah disetujui bersama untuk dilanjutkan langsung pada sesi **New Chat** agar konteks bersih dan eksekusi terarah.

---

## 1. Konteks Project & Aturan Inti (Tetap Berlaku)

* **Tujuan Project:** **Bombom Bakery Management System** — integrasi 2 mata kuliah PBL:
  1. **PBL Aplikasi Mobile** (Android Kotlin + XML + Material 3 + ViewBinding, mengikuti RPP + saran dosen backend Laravel).
  2. **PBL Keamanan Informasi** (RBAC, autentikasi & enkripsi token, rate limiting, atomic transaction, security audit log, hardening APK).
* **Workspace & Repository:**
  * Root: `d:\PBL\Mobile\Project-Bakery`
  * Backend: `d:\PBL\Mobile\Project-Bakery\backend` (Laravel `^13.17`, Sanctum `^4.0`, OpenSpout `^5.15`, PHP `8.5.12`)
  * Android: `d:\PBL\Mobile\Project-Bakery\android` (AGP `9.3.3`, Kotlin, XML, ViewBinding, `compileSdk = 37`, `minSdk = 26`, `targetSdk = 37`)
  * GitHub Remote: `https://github.com/muhwahyuadityah/bombom-bakery-pbl.git` *(user lebih suka menjalankan `git add / commit / push` sendiri)*
* **Skills Aktif yang Harus Dipakai:**
  * `ponytail`: menjaga setiap file Android tetap **modular, kecil, terpisah rapi per fitur/tanggung jawab** (dilarang menumpuk logika di satu file), tanpa over-engineering.
  * `impeccable`: gunakan prinsip dari `android.md`, `layout.md`, `animate.md`, `audit.native.md` (hierarki jelas, touch target >= 48dp, edge-to-edge window insets, motion mulus + respect Reduce Motion, kontras WCAG AA).
  * `context7`: rujuk dokumentasi terbaru Laravel 13, `kreait/laravel-firebase`, Firebase Android SDK, AndroidX `core-splashscreen`, dan Material 3 bila perlu.
* **Aturan Bisnis & Scope (Tidak Boleh Dilanggar):**
  * **Role:** `superadmin` (Pemilik: akses penuh termasuk Rekap Keuangan, ekspor `.xlsx`, kelola akun Admin) dan `admin` (Operasional: pesanan, katalog & harga multi-kanal, stok & produksi, catat pengeluaran; dilarang melihat rekap keuangan/ekspor/kelola user).
  * **4 Status Pesanan Saja:** `pending` (Menunggu), `confirmed` (Dikonfirmasi — alokasi `reserved_stock`), `completed` (Selesai — potong `physical_stock` & lepas alokasi secara idempotent), `cancelled` (Dibatalkan — lepas alokasi jika sempat dikonfirmasi).
  * **Aturan Stok 3 Angka:** `available_stock = physical_stock - reserved_stock` (wajib atomic DB transaction + row lock, tidak boleh minus).
  * **Tanpa Scope Creep:** Tidak ada klaim "Laba Kotor"/HPP, tidak ada cetak thermal/scan QR/ongkir/upload bukti bayar di MVP, harga tiap kanal eksplisit per produk dari DB (bukan rumus `+20%` hardcoded).

---

## 2. Keputusan Desain UI/UX Final (Sudah Disetujui User)

### A. Arah Visual: **Pilihan A (`Soft Buttercream + Espresso Hero`) + Gradasi Hangat**
Menggabungkan **struktur bulat, modern, & mengalir** dari [design ui.jpeg](file:///d:/PBL/Mobile/Project-Bakery/design%20ui.jpeg) dengan **palet lembut dari logo resmi** [logo bakery.jpeg](file:///d:/PBL/Mobile/Project-Bakery/Bombom-Bakery-Project-Documentation/design/assets/logo%20bakery.jpeg):

* **Kanvas & Permukaan:**
  * Background utama: `#FFFBF2` (*Soft Buttercream*) dengan wash gradasi sangat halus di header atas `#FFEAD0 -> #FFFBF2`
  * Kartu utama: `#FFFFFF` dengan sudut membulat `24dp`–`28dp`, **zero border (`strokeWidth = 0dp`)**, shadow cokelat lembut
  * Container/tray dalam & filled input tonal: `#F7E5CA` / `#F5E6D3` (*Warm Wheat*), **tanpa garis kotak tepi**
* **Permukaan Kontras Espresso Logo (Hero Card, Segmented Container, Floating Bottom Bar):**
  * Gradasi hangat espresso cokelat: `#573416 -> #351D0A` (solid `#4A2B11`)
  * Teks di atas espresso: `#FFF8E7` & `#FFE5B4`
* **Aksen Utama & Sorotan:**
  * Honey Gold Pill / Highlight: `#FED33C` (teks di atasnya `#3B200B`)
  * Caramel Bake CTA Gradient: `#F79E1B -> #E57D00` (solid `#F28C00`, teks `#FFFFFF`)
* **Tipografi Teks:** Primary `#3B200B`, Secondary `#7D5A3C`, serta `fontFeatureSettings="tnum"` untuk seluruh angka & nominal Rupiah.

### B. Struktur Komponen Modern & UX Mengalir (*No Rigid Boxes*)
1. **Dashboard:**
   * Header bersih + foto logo bulat + tombol notifikasi bulat.
   * **Espresso Hero Card** (`#573416 -> #351D0A`) dengan ringkasan kondisi shift/omzet hari ini + tombol pill `#FED33C`.
   * **Carousel Horizontal Geser (`Stok & Menu Cepat`)** dengan kartu `22dp`–`24dp` untuk varian kritis/populer.
   * **4 Tombol Aksi Cepat Bulat (`56dp` lingkaran penuh):** `Pesanan`, `Produksi`, `Harga`, `Biaya`.
   * **Floating Pill Bottom Navigation (`26dp`–`28dp` corner radius)** bernuansa espresso `#4A2B11` dengan item aktif kuning madu `#FED33C`.
2. **Pesanan & Buat/Detail Pesanan:**
   * **Strip Pill Tanggal Horizontal** (`MIN 23`, `SEN 24`, ...) + **Segmented Pill Tab mulus** (`Menunggu | Konfirmasi | Selesai`, dengan pill filter tambahan `Semua / Batal` yang rapi).
   * Kartu pesanan bulat ringkas (3 info inti saja: waktu/kanal pill + pelanggan/ringkas 1 baris + total & status pill).
   * Buat Pesanan: fokus cepat ke kanal + picker dengan stepper bulat halus; field kontak/catatan opsional ringkas.
   * Detail Pesanan: 3–4 step progress bar visual + banner status alokasi + tombol aksi bulat tegas.
3. **Stok & Produk & Laporan:**
   * Menyederhanakan informasi agar mitra tidak kewalahan: 3 kotak angka tonal lembut tanpa border kaku, harga produk di daftar cukup tampil harga utama + badge jumlah kanal (detail di bottom sheet), serta Laporan memisahkan **Rekap Penjualan (Superadmin)** dan **Pengeluaran** lewat segmented pill bersih.
4. **Motion & Kontinuitas (`impeccable` `animate.md`):**
   * Transisi tab/fragment `150–300ms` (horizontal shared-axis / crossfade), animasi tekan taktil `0.96f -> 1.0f` (`100–150ms`) pada tombol bulat & stepper, dan hormati *Reduce Motion* Android.
5. **App Branding, Splash Screen, & Notifikasi Modern:**
   * Ganti `ic_launcher` & `ic_launcher_round` di `res/mipmap-*` dari icon robot Android bawaan ke **logo resmi Bombom Bakery** + pasang **Splash Screen Android 12+ (`androidx.core:core-splashscreen`)** berlatar `#FFFBF2`.
   * Ganti popup `Toast` bawaan (yang memunculkan badge Android) dengan **Notifikasi Kapsul Melayang Modern** di dalam aplikasi memakai **logo Bombom Bakery**, auto-dismiss halus, non-intrusif (`modern & clean`).

---

## 3. Arsitektur Hybrid Database: Firebase Authentication + MySQL (Opsi 1)

Sesuai [RPP Aplikasi Mobile fix.docx](file:///d:/PBL/Mobile/Project-Bakery/RPP%20Aplikasi%20Mobile%20fix.docx) dan saran dosen untuk backend Laravel:

* **Firebase (Khusus Autentikasi & Identitas):**
  * **Android:** Integrasi **Firebase Authentication (`firebase-auth`)** untuk login email & password + fitur reset password. Mendapatkan **Firebase ID Token (JWT)** dan mengirimkannya ke backend Laravel.
  * **Backend Laravel (Opsi 1):** Menggunakan **Firebase Admin SDK (`kreait/laravel-firebase`)** dengan Service Account (`firebase-credentials.json`, diletakkan aman dan di-`.gitignore`).
    * Endpoint login/verifikasi (`POST /api/auth/firebase-login` atau middleware verifikasi token): memvalidasi Firebase ID Token → cocokkan `firebase_uid` / email pada tabel `users` MySQL → cek `is_active` → catat `SecurityAuditLog` → kembalikan profil + role (`superadmin`/`admin`) & token sesi.
    * Saat Superadmin membuat / mengaktifkan / menonaktifkan Admin di Android (`UserController`), Laravel menyinkronkan perubahan ke **Firebase Auth** dan **MySQL** sekaligus.
* **MySQL via Laravel 13 (Khusus Data Operasional, Transaksi, Keamanan, & Laporan):**
  * Menyimpan tabel: `users` (+ kolom `firebase_uid`), `sales_channels`, `products`, `product_variants`, `channel_prices`, `orders`, `order_items`, `stock_histories`, `expenses`, `security_audit_logs`.
  * Konfigurasi `.env` Laravel diarahkan ke **MySQL** (menggunakan MySQL lokal XAMPP/Laragon bila server MySQL dijalankan) atau fallback test SQLite in-memory untuk PHPUnit.

---

## 4. Perbaikan Wajib & Checklist Pekerjaan di Chat Baru

1. **Fix Ekspor Laporan `.xlsx`:**
   * Penyebab error `"Terjadi kesalahan."` sebelumnya sudah teridentifikasi: `ReportRepository.downloadExcel()` membaca `@Streaming` `ResponseBody` di Main Thread (`NetworkOnMainThreadException`).
   * **Perbaikan:** Pindahkan download ke `withContext(Dispatchers.IO)`, simpan ke `Downloads` (`MediaStore`) atau `FileProvider` lalu buka/bagikan Excel, dan tambahkan **tes PHPUnit khusus `GET /api/reports/export`** untuk verifikasi file `.xlsx` OpenSpout dari Laravel.
2. **Setup Firebase (Butuh Kredensial dari User di Awal Eksekusi):**
   * User menyediakan `google-services.json` (untuk `android/app/`) dan `firebase-credentials.json` Service Account (untuk `backend/storage/app/firebase/`, dipastikan masuk `.gitignore`).
3. **Migrasi Backend + Pengisian Auth Bridge Firebase + Switch MySQL:**
   * Tambah kolom `firebase_uid` di `users`, pasang `kreait/laravel-firebase`, sesuaikan `AuthController` & `UserController`, tambah test PHPUnit ekspor `.xlsx` & audit log.
4. **Revisi Total UI/UX Android (Modular per Fitur):**
   * Update `colors.xml`, `themes.xml`, drawables bulat/gradasi, custom **Capsule Notification** + **App Icon & Splash Screen Bombom Bakery**.
   * Redesign seluruh layar (`Login`, `Main`, `Dashboard`, `Orders`, `CreateOrder`, `OrderDetail`, `Inventory`, `Products`, `Reports`, `Account`) agar bulat, elegan, minim kepadatan teks, dan animasi mulus.
5. **Verifikasi Akhir & Bahan Demo PBL Keamanan Informasi:**
   * Build `testDebugUnitTest`, `assembleDebug`, uji build **Release (`minifyEnabled = true`)**, PHPUnit full pass, cek visual langsung di emulator/HP + audit `impeccable` `audit.native.md`, serta siapkan rangkuman poin keamanan untuk presentasi PBL.
