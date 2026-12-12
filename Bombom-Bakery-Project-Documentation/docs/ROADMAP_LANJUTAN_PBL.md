# Roadmap Lanjutan — Bombom Bakery PBL (Mobile + Keamanan Informasi)

Dokumen ini memetakan kondisi repositori saat ini (`https://github.com/muhwahyuadityah/bombom-bakery-pbl`) serta tahapan terstruktur dari kondisi sekarang hingga project tuntas untuk **MK Pemrograman Mobile** dan **MK Keamanan Informasi** ([PPT PBL Keamanan.pptx](file:///d:/PBL/Mobile/Project-Bakery/PPT%20PBL%20Keamanan.pptx)).

---

## 1. Audit Kondisi Git Saat Ini (`origin/main`)

### A. Yang Sudah Masuk di GitHub (`3 Commit`)
Semua commit sejauh ini tercatat atas nama `muhwahyuadityah <muhwahyuadityah@gmail.com>`:
1. `4b2f51a` — `feat: initial baseline docs, stitch mockups, and laravel api backend`
2. `f200564` — `chore: initialize android studio project`
3. `61c9450` — `feat: complete modular Android app and Laravel 13 API for Bombom Bakery PBL`

### B. Perubahan Lokal yang Belum Di-Commit (Kerja 26 Nov)
Saat ini seluruh pembaruan besar berada di working tree lokal dan **belum di-commit**:
* **Integrasi Firebase Auth + MySQL:** `FirebaseAuthService.php`, `config/firebase.php`, `composer.json` / `composer.lock`, `.env.example`, migrasi `add_firebase_uid_to_users_table`, `AuthController` (`firebaseLogin`), `UserController` (sinkronisasi user ke Firebase), serta SDK Firebase Auth di Android (`LoginActivity`, `LoginViewModel`, `AuthRepository`, `AuthApi`, `build.gradle.kts`).
* **Perbaikan Ekspor Excel `.xlsx`:** `ReportRepository.kt` (`Dispatchers.IO`), `ReportsFragment.kt` (`MediaStore` / `FileProvider`), dan unit/feature test OpenSpout di `BakeryApiTest.php`.
* **Revisi UI/UX Pilihan A & Branding:** `colors.xml`, `values-night/colors.xml`, `themes.xml`, layout & drawable bulat, `CapsuleNotifier.kt`, `MotionSupport.kt`, logo & SplashScreen Bombom Bakery.
* **Foto Produk & Harga Asli Roti Bombom:** migrasi `image_path` + `SoftDeletes`, `ProductController.php`, `DatabaseSeeder.php`, `ProductImageHelper.kt`, Coil `3.2.0`.
* **UX Pemesanan Instan ala GoFood & Sinkronisasi Produk:** Dashboard bersih (Top 10 terlaris + `Habis` terkunci), `AllMenuActivity`, `CreateOrderActivity` (keranjang + `MenuPickerBottomSheet`), hapus tombol `+` di `OrdersFragment`, tombol hapus produk/varian (`SoftDeletes`).
* **Dokumen Pendukung Lokal:** `HANDOFF_REVISI_UI_FIREBASE.md`, `design ui.jpeg`, serta `PPT PBL Keamanan.pptx`.

### C. Catatan Penting Repositori & Keamanan Git
* **File Rahasia Aman:** `.env`, `google-services.json`, `firebase-credentials.json`, dan `backend/storage/app/firebase/` sudah terblokir oleh `.gitignore` sehingga tidak ikut terunggah.
* **Foto Produk Lokal Belum Terlacak Git:** Folder `backend/storage/app/public/products/` ikut terabaikan oleh `.gitignore` bawaan `storage/app/`. Jika rekan tim atau dosen melakukan `git clone` di komputer baru, foto hasil crop perlu disediakan di folder aset seeder (atau disalin ke `storage/app/public/products/`) agar `db:seed` memunculkan gambar.
* **Bukti Kontribusi Commit (PPT Slide 4 & 15):** Baru ada 3 commit dari 1 akun. Untuk kebutuhan penilaian MK Keamanan Informasi, commit selanjutnya sebaiknya dipecah per topik/fitur dan melibatkan akun Git seluruh anggota kelompok sesuai pembagian peran (*Arsitek, Insinyur, Penguji, Analis*).

---

## 2. Pemetaan Pencapaian Saat Ini vs Tujuan Akhir

| Area | Status Sekarang | Yang Masih Harus Diselesaikan |
| :--- | :--- | :--- |
| **Fitur & UX Mobile** | Seluruh alur inti + Firebase Auth + `.xlsx` + foto produk + pesan instan dari Dashboard sudah berjalan & lolos build debug/release. | UAT langsung di HP fisik (IP LAN), cek `Dark Mode` & font `1.3x` pada layar baru, update dokumen teknis (`CHANGELOG.md`, `DATABASE_DESIGN.md`, `TESTING_PLAN.md`). |
| **Keamanan Siklus 1 (*Merancang Aman*)** | Baru ada dokumen arsitektur/bisnis dasar. | Susun artefak formal: **Insiden Cermin**, **DFD & Aset**, **STRIDE**, **Matriks Risiko 5×5**, dan **≥10 Persyaratan Keamanan** (G1–G2). |
| **Keamanan Siklus 2 (*Membangun Aman*)** | Kontrol inti sudah ada (`.gitignore` rahasia, RBAC `superadmin`, `EncryptedSharedPreferences`, rate limiter `5/mnt` login & `120/mnt` API, server-side pricing, atomic stock lock, `SecurityAuditLog`, release R8 `cleartextTrafficPermitted="false"`). | Tutup celah audit log aksi kritis & validasi order item nonaktif/dihapus, atur `SANCTUM` token `expiration`, jalankan scan **`gitleaks`** & **`MobSF`**, tandatangani **RoE** lab (G3–G4). |
| **Keamanan Siklus 3 (*Menguji & Membuktikan*)** | Belum dijalankan. | Eksekusi **Checklist 15 Butir**, eksperimen **Kondisi A vs Kondisi B (minimal 3× ulang)** untuk **E1, E2, E3**, uji silang antar grup, simulasi insiden, susun **`Security Case`**, & **Demo 8 menit** (G5–G6). |

---

## 3. Tahapan Lanjutan Sampai Project Selesai

### Fase 0 — Rapikan Git & Reproducibility Tim
1. **Commit Bertahap dari Kerja Lokal:** Pecah perubahan saat ini menjadi commit yang rapi (mis. `chore(security): ignore firebase secrets`, `feat(auth): integrate firebase auth bridge with mysql`, `fix(reports): stream xlsx download on IO dispatcher`, `feat(ui): apply buttercream-espresso theme and instant order flow`).
2. **Aset Foto Seed Reproducible:** Simpan salinan bersih 10 foto varian roti ke lokasi yang terlacak Git (mis. `backend/database/seeders/assets/products/`) dan sesuaikan `DatabaseSeeder.php` agar menyalin ke `storage/app/public/products/` saat seed dijalankan di mesin baru.
3. **Akses Repositori & Kebersihan File:** Pastikan `PPT PBL Keamanan.pptx` / file mentah tidak perlu ikut ter-commit bila bukan bagian kode, dan beri akses baca repo ke dosen pengampu.

### Fase 1 — Finalisasi MK Pemrograman Mobile (UAT & Dokumentasi)
1. **Uji Lapangan di HP Fisik (LAN):**
   * Jalankan `php artisan serve --host=0.0.0.0 --port=8000`, atur Server URL di layar login Debug APK.
   * Uji langsung: pilih foto dari galeri HP fisik, buat pesanan dari Dashboard & `Semua Menu`, tambah varian lewat popup `+ Menu Lain`, selesaikan order, ekspor & buka `.xlsx` di HP, hapus produk/varian (`SoftDeletes`), dan uji tampilan kartu stok `0` (`Habis` + terkunci).
2. **Uji Aksesibilitas Layar Baru:** Cek `Dark Mode` dan skala font `1.3x` pada `AllMenuActivity`, `MenuPickerBottomSheet`, serta horizontal card di `Dashboard` & `Produk`.
3. **Pembaruan Dokumen Mobile:** Perbarui `CHANGELOG.md`, `DATABASE_DESIGN.md` (kolom `firebase_uid`, `image_path`, `deleted_at`), dan centang hasil `TESTING_PLAN.md`.

### Fase 2 — Keamanan Siklus 1: Dokumen Desain Aman (G1–G2)
Buat dokumen khusus folder keamanan (mis. `docs/security/`):
1. **Insiden Cermin:** Analisis 1 kasus nyata kebocoran data aplikasi UMKM/POS (mis. kredensial bocor di repo publik atau API tanpa RBAC/TLS).
2. **DFD & Inventaris Aset:** Petakan aliran data Android ↔ Firebase Auth ↔ Laravel API ↔ MySQL & aset kritis (token Sanctum, Firebase Service Account, data transaksi & laporan keuangan, stok).
3. **Model Ancaman STRIDE & Matriks Risiko 5×5:** Petakan minimal ancaman *Spoofing, Tampering, Repudiation, Information Disclosure, Denial of Service, Elevation of Privilege*.
4. **≥10 Persyaratan Keamanan Terukur** + daftar kontrol yang memetakannya ke kode.

### Fase 3 — Keamanan Siklus 2: Hardening Akhir & Static Analysis (G3–G4)
1. **Hardening Kode Tambahan (Penting untuk Pembuktian E2 & Audit):**
   * Tambah pencatatan `SecurityAuditLog` pada aksi sensitif: ubah harga (`ProductController::updateChannelPrices`), hapus produk/varian (`destroyProduct`/`destroyVariant`), koreksi stok manual (`InventoryController::adjust`), dan pembatalan pesanan (`OrderController::cancel`).
   * Perketat `OrderController::store` agar menolak `variant_id` yang nonaktif (`is_active = false`), produk induknya nonaktif, atau sudah `SoftDeleted` (melindungi dari manipulasi payload API).
   * Atur `expiration` token di `backend/config/sanctum.php` (mis. `1440` menit) dan tambahkan switch `.env` untuk menonaktifkan fallback `/api/login` di mode production agar login wajib lewat Firebase Auth.
   * Tambah tampilan baca **`SecurityAuditLog`** di akun `Superadmin` Android (berguna untuk verifikasi demo dosen).
2. **Pemindaian Otomatis:**
   * Jalankan **`gitleaks detect`** pada seluruh riwayat commit Git (memastikan 0 secret bocor sejak commit pertama).
   * Jalankan **`MobSF`** pada APK `app-debug.apk` & `app-release.apk`, dokumentasikan temuannya, dan perbaiki temuan *High/Warning* yang relevan.
3. **Tandatangani RoE (*Rules of Engagement*):** Tetapkan lingkup uji hanya pada server lokal lab terisolasi dengan akun & data dummy (tanpa menyentuh project Firebase production / server publik).

### Fase 4 — Keamanan Siklus 3: Eksperimen Lab Kondisi A vs B & Uji Silang (G5–G6)
Siapkan environment uji lab terisolasi dan jalankan **minimal 3× pengulangan per eksperimen**:
1. **E1 — Data dalam Perjalanan (Wireshark di Lab):**
   * *Kondisi A (Tanpa TLS):* Build debug HTTP (`10.0.2.2` / IP lab) -> tangkap trafik dengan Wireshark -> buktikan payload JSON/header terlihat.
   * *Kondisi B (Dengan HTTPS/TLS):* Siapkan HTTPS lokal di lab (Apache/Nginx/Caddy self-signed/mkcert CA di emulator) + build Release (`cleartextTrafficPermitted="false"`) -> ulangi 3× -> buktikan payload terenkripsi (`0/3` terbaca).
2. **E2 — Autentikasi & Otorisasi (ACL & Server Integrity):**
   * *Kondisi A (Commit/Simulasi Tanpa Kontrol):* Akses endpoint laporan/user pakai akun `admin` atau kirim harga palsu saat create order -> buktikan celah berhasil.
   * *Kondisi B (Kontrol Aktif):* Jalankan 3× serangan yang sama -> `admin` ditolak `403`, brute-force login kena `429` (`5/menit`), harga palsu diabaikan server (`0/3` berhasil), dan tercatat di `security_audit_logs`.
3. **E3 — Rahasia Tersimpan (`gitleaks` + Dekompilasi APK):**
   * *Kondisi A:* Contoh token/rahasia tidak terenkripsi atau debuggable.
   * *Kondisi B:* Uji 3× inspeksi repo & ekstraksi APK release (`SharedPreferences` terenkripsi AES-256-GCM lewat Android Keystore, R8 minify aktif, `firebase-credentials.json` tidak ada di repo/APK -> `0/3` rahasia terbaca).
4. **Checklist 15 Butir, Uji Silang Grup Lain, & Simulasi Insiden:** Catat skenario respon bila kredensial/token bocor (nonaktifkan user -> token Sanctum terhapus otomatis + rotasi kunci).

### Fase 5 — Paket Final & Presentasi (Minggu 15–16)
1. Susun dokumen final **`Security Case`** (`Klaim` -> `Argumen` -> `Bukti E1–E3 (0/3)` -> `Sisa Risiko`).
2. Pastikan konfigurasi Release APK final (HTTPS API URL & keystore release di luar Git), serta lulus ulang `php artisan test` & `gradlew testDebugUnitTest assembleRelease`.
3. Siapkan materi **Presentasi 8 Menit + Demo Live Sebelum vs Sesudah** dan rapikan logbook masing-masing anggota tim.
