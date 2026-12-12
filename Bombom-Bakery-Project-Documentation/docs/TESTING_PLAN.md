# Testing Plan & Status Verifikasi — Bombom Bakery

Dokumen ini mencatat rencana pengujian fungsional (MK Aplikasi Mobile) serta status ketercapaiannya antara **tes otomatis** (PHPUnit & Android Unit Test/Build) dan **UAT langsung di perangkat fisik**.

**Status Pengujian Otomatis Terakhir (2026-12-04):**
- Backend Laravel (`php artisan test`): **LULUS 11/11 test (122 assertions)** (`backend/tests/Feature/BakeryApiTest.php`).
- Android Unit Test & Build (`gradlew testDebugUnitTest assembleDebug assembleRelease`): **BUILD SUCCESSFUL** (termasuk `lintVitalRelease` & `minifyReleaseWithR8`).

---

## 1. Authentication, Role (RBAC), & Keamanan Sesi

| Skenario | Tes Otomatis | UAT HP Fisik | Catatan |
| :--- | :---: | :---: | :--- |
| Login Superadmin via Firebase Auth → token Sanctum | Lulus | [ ] | Teruji di `test_firebase_login_bridge_and_user_sync_enforce_rbac_and_audit_logs` |
| Login Admin & verifikasi peran `/api/me` | Lulus | [ ] | Menu Laporan Keuangan & Kelola Admin tersembunyi di UI Admin |
| Login salah / token Firebase tidak valid ditolak (`401`) + masuk Audit Log | Lulus | [ ] | Rate limit `5/menit` aktif di `throttle:login` |
| Logout menghapus token server & `EncryptedSharedPreferences` | Lulus | [ ] | Tercatat event `logout` |
| Admin mengakses Laporan / Ekspor / Kelola User / Audit Log ditolak (`403`) | Lulus | [ ] | Tercatat event `access_denied` |
| Superadmin tidak bisa menonaktifkan atau mengubah peran sendiri (`422`) | Lulus | [ ] | Teruji di `BakeryApiTest` |
| Switch `AUTH_PASSWORD_LOGIN_ENABLED=false` memblokir `/api/login` (`403`) | Lulus | [ ] | Untuk mode produksi wajib Firebase Auth |
| Masa berlaku token Sanctum (`1440` menit) aktif | Lulus | [ ] | Dikonfigurasi di `config/sanctum.php` |

## 2. Product, Variant, Foto, & Harga Multi-Kanal

| Skenario | Tes Otomatis | UAT HP Fisik | Catatan |
| :--- | :---: | :---: | :--- |
| Tambah & ubah produk dan varian | Lulus | [ ] | Termasuk 10 varian resmi Roti Bombom hasil seed |
| Upload foto produk & varian (`jpg/jpeg/png/webp`, maks 2 MB) | Lulus | [ ] | Teruji via `Storage::fake('public')`; cek pilih galeri di HP fisik |
| Atur harga eksplisit per kanal (Outlet, WA, GoFood, GrabFood, ShopeeFood) | Lulus | [ ] | Tercatat di `security_audit_logs` (`price_updated`) |
| Hapus produk/varian memakai `SoftDeletes` & menjaga riwayat pesanan lama | Lulus | [ ] | Varian terhapus tidak bisa dipesan baru (`422`) |

## 3. Production Stock & Penyesuaian Manual

| Skenario | Tes Otomatis | UAT HP Fisik | Catatan |
| :--- | :---: | :---: | :--- |
| Admin menambah stok hasil produksi (`production_in`) | Lulus | [ ] | Stok fisik bertambah & tercatat di `stock_histories` |
| Koreksi stok manual dengan alasan wajib (`adjustment`) | Lulus | [ ] | Tercatat di `stock_histories` & `security_audit_logs` (`stock_adjusted`) |
| Validasi input tidak valid (nol, negatif, kosong) ditolak (`422`) | Lulus | [ ] | Validasi server + UI |

## 4. Order Management & Alokasi Stok Atomik (4 Status)

| Skenario | Tes Otomatis | UAT HP Fisik | Catatan |
| :--- | :---: | :---: | :--- |
| Buat pesanan dari Dashboard (Top 10), `Semua Menu`, dan popup `+ Menu Lain` | Lulus (API) | [ ] | Verifikasi UX keranjang & kartu stok `0` (`Habis` terkunci) di HP |
| Harga satuan & total pesanan dihitung 100% di server sesuai kanal | Lulus | [ ] | Snapshot nama & harga tersimpan di `order_items` |
| Konfirmasi pesanan: `fisik 20 → dipesan 8, tersedia 12` | Lulus | [ ] | Atomic transaction + row lock (`lockForUpdate`) |
| Selesaikan pesanan: `fisik 12, dipesan 0, tersedia 12` | Lulus | [ ] | Idempotensi: klik selesai 2× ditolak (`422`), stok hanya terpotong sekali |
| Batalkan pesanan terkonfirmasi: alokasi dilepas kembali (`reserved=0`) | Lulus | [ ] | Tercatat di `stock_histories` & `security_audit_logs` (`order_cancelled`) |
| Pesanan melebihi stok tersedia ditolak saat konfirmasi (`422`) | Lulus | [ ] | Mencegah stok negatif |

## 5. Keuangan, Laporan, Ekspor `.xlsx`, & Audit Log

| Skenario | Tes Otomatis | UAT HP Fisik | Catatan |
| :--- | :---: | :---: | :--- |
| Catat pengeluaran operasional & filter periode | Lulus | [ ] | Dapat diakses Admin & Superadmin |
| Ringkasan penjualan per kanal & varian terlaris (Superadmin only) | Lulus | [ ] | `GET /api/reports/summary` |
| Ekspor `.xlsx` (4 sheet: Ringkasan, Pesanan Selesai, Pengeluaran, Riwayat Stok) | Lulus | [ ] | Diverifikasi OpenSpout Reader + download `Dispatchers.IO`; cek buka file di HP |
| Panel **Log Keamanan Terbaru** tampil di Akun Superadmin & bisa Muat Ulang | Lulus (API & Build) | [ ] | Cek tampilan di HP fisik setelah memicu aksi/403 |

## 6. Aksesibilitas, Multi-Device, & Jaringan (UAT Lapangan)

| Skenario | Tes Otomatis | UAT HP Fisik | Catatan |
| :--- | :---: | :---: | :--- |
| Sinkronisasi antarperangkat (HP Admin & HP Superadmin di LAN) | - | [ ] | Jalankan `php artisan serve --host=0.0.0.0 --port=8000` |
| Penanganan koneksi terputus / server mati (tidak tampil sukses palsu) | - | [ ] | Pesan error kapsul tampil jelas |
| Uji `Dark Mode` & skala font `1.3x` pada layar utama + `Semua Menu` + `AccountActivity` | - | [ ] | Pastikan tidak ada teks terpotong/tumpang tindih |
| Evaluasi & tanggapan langsung dari mitra **Bombom Bakery** | - | [ ] | Bahan wajib Poster, Video PjBL, & Laporan Akhir |

---

## 7. Kriteria Rilis

Tidak boleh ada bug kritis pada autentikasi, otorisasi, transaksi stok, dan penyimpanan pesanan. Seluruh tes otomatis saat ini **100% lulus**; setelah kotak UAT HP fisik & uji mitra di atas dicentang, aplikasi dinyatakan siap rilis penuh untuk MK Aplikasi Mobile dan siap masuk ke tahap eksperimen MK Keamanan Informasi.
