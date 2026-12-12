# Database Design — Bombom Bakery Management System (MySQL + Firebase Auth)

Dokumen ini mendokumentasikan skema database **aktual** yang berjalan pada backend **Laravel 13 + MySQL (`bombom_bakery`)**, dipadukan dengan **Firebase Authentication** sebagai penyedia identitas login (JWT).

> **Catatan Arsitektur:** Proposal awal sempat merancang Firebase Realtime Database (JSON). Mengikuti arahan dosen untuk backend Laravel serta kebutuhan transaksi stok atomik dan kontrol keamanan server-side, penyimpanan data dipindahkan ke **MySQL relasional** sementara **Firebase Authentication** tetap digunakan untuk autentikasi pengguna.

---

## 1. Diagram Relasi Entitas (ERD)

```mermaid
erDiagram
    users ||--o{ personal_access_tokens : "issues"
    users ||--o{ orders : "creates/updates"
    users ||--o{ stock_histories : "records"
    users ||--o{ expenses : "records"
    users ||--o{ security_audit_logs : "generates"

    sales_channels ||--o{ channel_prices : "defines"
    sales_channels ||--o{ orders : "originates"

    products ||--o{ product_variants : "has"
    product_variants ||--o{ channel_prices : "priced_in"
    product_variants ||--o{ order_items : "referenced_by"
    product_variants ||--o{ stock_histories : "tracks"

    orders ||--o{ order_items : "contains"
```

---

## 2. Daftar Tabel Inti (10 Tabel Aplikasi + Sanctum)

### 1) `users`
Menyimpan profil internal, pemetaan identitas Firebase, dan peran RBAC.

| Kolom | Tipe | Keterangan |
| :--- | :--- | :--- |
| `id` | `BIGINT UNSIGNED PK` | Primary key |
| `firebase_uid` | `VARCHAR(128) NULL UNIQUE` | UID dari Firebase Authentication (sinkron saat login / buat admin) |
| `name` | `VARCHAR(255)` | Nama staf / pemilik |
| `email` | `VARCHAR(255) UNIQUE` | Email login (case-insensitive di query) |
| `password` | `VARCHAR(255)` | Hash Bcrypt (`BCRYPT_ROUNDS=12`) |
| `role` | `VARCHAR(20)` | `superadmin` atau `admin` (default: `admin`) |
| `is_active` | `BOOLEAN` | Status aktif akun; nonaktif otomatis mencabut token Sanctum |
| `created_at`, `updated_at` | `TIMESTAMP` | Jejak waktu |

### 2) `sales_channels`
Kanal penjualan aktif (`outlet`, `whatsapp`, `gofood`, `grabfood`, `shopeefood`, `other`).

| Kolom | Tipe | Keterangan |
| :--- | :--- | :--- |
| `id` | `BIGINT UNSIGNED PK` | Primary key |
| `code` | `VARCHAR(40) UNIQUE` | Kode kanal (`outlet`, `gofood`, dll.) |
| `name` | `VARCHAR(80)` | Nama tampilan kanal |
| `is_active` | `BOOLEAN` | Status aktif kanal |
| `created_at`, `updated_at` | `TIMESTAMP` | Jejak waktu |

### 3) `products`
Katalog produk induk (contoh: *Roti Bombom*). Mendukung `SoftDeletes`.

| Kolom | Tipe | Keterangan |
| :--- | :--- | :--- |
| `id` | `BIGINT UNSIGNED PK` | Primary key |
| `name` | `VARCHAR(120)` | Nama produk |
| `category` | `VARCHAR(80)` | Kategori (mis. `Roti Manis`) |
| `image_path` | `VARCHAR(255) NULL` | Path relatif di disk `public` (`products/...`) |
| `is_active` | `BOOLEAN` | Status aktif katalog |
| `deleted_at` | `TIMESTAMP NULL` | Soft delete agar riwayat order lama tetap utuh |
| `created_at`, `updated_at` | `TIMESTAMP` | Jejak waktu |

### 4) `product_variants`
Varian rasa produk sekaligus penyimpan angka stok 3 nilai (`available = physical_stock - reserved_stock`). Mendukung `SoftDeletes`.

| Kolom | Tipe | Keterangan |
| :--- | :--- | :--- |
| `id` | `BIGINT UNSIGNED PK` | Primary key |
| `product_id` | `BIGINT UNSIGNED FK` | Relasi ke `products.id` (`CASCADE`) |
| `sku` | `VARCHAR(60) NULL UNIQUE` | Kode SKU (mis. `BBM-WHT-ALM`) |
| `name` | `VARCHAR(120)` | Nama varian (mis. `White Almond`, `Coklat Keju`) |
| `image_path` | `VARCHAR(255) NULL` | Path foto varian (`products/variants/...`) |
| `physical_stock` | `INT UNSIGNED` | Jumlah stok fisik di outlet (default `0`) |
| `reserved_stock` | `INT UNSIGNED` | Jumlah stok teralokasi oleh pesanan `confirmed` (default `0`) |
| `minimum_stock` | `INT UNSIGNED` | Ambang peringatan stok menipis (default `5`) |
| `is_active` | `BOOLEAN` | Status aktif varian |
| `deleted_at` | `TIMESTAMP NULL` | Soft delete (ditolak saat pembuatan pesanan baru) |
| `created_at`, `updated_at` | `TIMESTAMP` | Jejak waktu |

### 5) `channel_prices`
Harga jual eksplisit per varian dan per kanal (tidak dihitung dengan rumus hardcoded).

| Kolom | Tipe | Keterangan |
| :--- | :--- | :--- |
| `id` | `BIGINT UNSIGNED PK` | Primary key |
| `variant_id` | `BIGINT UNSIGNED FK` | Relasi ke `product_variants.id` (`CASCADE`) |
| `channel_id` | `BIGINT UNSIGNED FK` | Relasi ke `sales_channels.id` (`CASCADE`) |
| `price` | `INT UNSIGNED` | Harga satuan (Rupiah), mis. `16000` / `18000` / `+5000` Ojol |
| `created_at`, `updated_at` | `TIMESTAMP` | Jejak waktu |
| *Constraint* | `UNIQUE(variant_id, channel_id)` | Satu harga per pasangan varian-kanal |

### 6) `orders`
Header pesanan operasional dengan tepat 4 status (`pending`, `confirmed`, `completed`, `cancelled`).

| Kolom | Tipe | Keterangan |
| :--- | :--- | :--- |
| `id` | `BIGINT UNSIGNED PK` | Primary key |
| `order_number` | `VARCHAR(40) UNIQUE` | Nomor pesanan (`BB-YYYYMMDD-XXXX`) |
| `channel_id` | `BIGINT UNSIGNED FK` | Relasi ke `sales_channels.id` (`RESTRICT`) |
| `customer_name` | `VARCHAR(120) NULL` | Nama pelanggan (opsional) |
| `customer_contact` | `VARCHAR(80) NULL` | Kontak pelanggan (opsional) |
| `status` | `VARCHAR(20) INDEX` | `pending`, `confirmed`, `completed`, `cancelled` |
| `payment_method` | `VARCHAR(30)` | `cash`, `transfer`, `qris`, `platform` |
| `total_amount` | `INT UNSIGNED` | Total Rupiah dihitung 100% di server |
| `notes` | `TEXT NULL` | Catatan pesanan |
| `stock_allocated` | `BOOLEAN` | Flag idempotensi alokasi `reserved_stock` |
| `stock_deducted` | `BOOLEAN` | Flag idempotensi pemotongan `physical_stock` |
| `created_by` | `BIGINT UNSIGNED FK` | Relasi ke `users.id` (`RESTRICT`) |
| `updated_by` | `BIGINT UNSIGNED FK NULL` | Relasi ke `users.id` (`SET NULL`) |
| `confirmed_at`, `completed_at`, `cancelled_at` | `TIMESTAMP NULL` | Waktu transisi status |
| `created_at`, `updated_at` | `TIMESTAMP` | Jejak waktu |

### 7) `order_items`
Baris item pesanan dengan snapshot nama & harga agar histori tidak berubah saat katalog diedit/dihapus.

| Kolom | Tipe | Keterangan |
| :--- | :--- | :--- |
| `id` | `BIGINT UNSIGNED PK` | Primary key |
| `order_id` | `BIGINT UNSIGNED FK` | Relasi ke `orders.id` (`CASCADE`) |
| `variant_id` | `BIGINT UNSIGNED FK NULL` | Relasi ke `product_variants.id` (`SET NULL`) |
| `product_name_snapshot` | `VARCHAR(120)` | Snapshot nama produk saat transaksi |
| `variant_name_snapshot` | `VARCHAR(120)` | Snapshot nama varian saat transaksi |
| `quantity` | `INT UNSIGNED` | Kuantitas dibeli |
| `unit_price` | `INT UNSIGNED` | Snapshot harga satuan dari `channel_prices` |
| `line_total` | `INT UNSIGNED` | `quantity * unit_price` (dihitung server) |
| `created_at`, `updated_at` | `TIMESTAMP` | Jejak waktu |

### 8) `stock_histories`
Audit trail setiap pergerakan stok fisik maupun alokasi.

| Kolom | Tipe | Keterangan |
| :--- | :--- | :--- |
| `id` | `BIGINT UNSIGNED PK` | Primary key |
| `variant_id` | `BIGINT UNSIGNED FK` | Relasi ke `product_variants.id` (`CASCADE`) |
| `type` | `VARCHAR(40) INDEX` | `production_in`, `order_reserved`, `order_completed_out`, `reservation_released`, `adjustment` |
| `quantity_change` | `INT` | Selisih perubahan (positif/negatif) |
| `physical_before`, `physical_after` | `INT` | Stok fisik sebelum & sesudah |
| `reserved_before`, `reserved_after` | `INT` | Stok dipesan sebelum & sesudah |
| `reference_type`, `reference_id` | `VARCHAR(40) / BIGINT` | Referensi sumber (mis. `order` + `order_id`) |
| `note` | `VARCHAR(255) NULL` | Catatan produksi/koreksi |
| `created_by` | `BIGINT UNSIGNED FK` | Relasi ke `users.id` (`RESTRICT`) |
| `created_at`, `updated_at` | `TIMESTAMP` | Jejak waktu |

### 9) `expenses`
Pencatatan pengeluaran operasional harian.

| Kolom | Tipe | Keterangan |
| :--- | :--- | :--- |
| `id` | `BIGINT UNSIGNED PK` | Primary key |
| `category` | `VARCHAR(80)` | Kategori biaya (Bahan Baku, Kemasan, Operasional, dll.) |
| `description` | `VARCHAR(255)` | Rincian pengeluaran |
| `amount` | `INT UNSIGNED` | Nominal pengeluaran (Rupiah) |
| `expense_date` | `DATE INDEX` | Tanggal pengeluaran |
| `created_by` | `BIGINT UNSIGNED FK` | Relasi ke `users.id` (`RESTRICT`) |
| `created_at`, `updated_at` | `TIMESTAMP` | Jejak waktu |

### 10) `security_audit_logs`
Log keamanan untuk pemantauan Superadmin & bukti audit PBL Keamanan Informasi.

| Kolom | Tipe | Keterangan |
| :--- | :--- | :--- |
| `id` | `BIGINT UNSIGNED PK` | Primary key |
| `user_id` | `BIGINT UNSIGNED FK NULL` | Aktor (jika terautentikasi, `SET NULL`) |
| `email` | `VARCHAR(160) NULL` | Email target/aktor |
| `event` | `VARCHAR(60) INDEX` | `firebase_login_success`, `firebase_login_failed`, `login_failed`, `access_denied`, `price_updated`, `stock_adjusted`, `order_cancelled`, `product_deleted`, `variant_deleted`, `report_exported`, `user_created`, `user_updated`, `logout`, `password_login_disabled`, dll. |
| `ip_address` | `VARCHAR(45) NULL` | Alamat IP klien |
| `user_agent` | `VARCHAR(255) NULL` | User-Agent klien |
| `path` | `VARCHAR(255) NULL` | Path endpoint API |
| `details` | `JSON NULL` | Metadata tambahan terstruktur |
| `created_at` | `TIMESTAMP` | Waktu kejadian |

### 11) `personal_access_tokens` *(Laravel Sanctum)*
Menyimpan hash SHA-256 Bearer Token sesi API Android dengan masa berlaku default **`1440` menit (24 jam)** (`SANCTUM_TOKEN_EXPIRATION`).

---

## 3. Jaminan Integritas & Keamanan Database

1. **Atomic Transaction & Row Locking:** Konfirmasi, penyelesaian, pembatalan pesanan, dan penyesuaian stok berjalan di dalam `DB::transaction()` dengan `lockForUpdate()` pada baris `product_variants` sehingga mencegah *race condition* dan stok minus.
2. **Idempotensi Status:** Kolom `stock_allocated` dan `stock_deducted` memastikan stok tidak pernah dialokasikan atau dipotong dua kali akibat klik ganda atau retry jaringan.
3. **Server-Side Pricing:** Harga di `order_items` selalu diambil dari `channel_prices` di server; nilai harga dari payload klien diabaikan.
4. **SoftDeletes Protection:** Menghapus produk/varian hanya mengisi `deleted_at`; `OrderController::store` menolak `variant_id` yang sudah di-soft-delete (`whereNull('deleted_at')`), sementara histori pesanan lama tetap aman terbaca lewat kolom snapshot.
