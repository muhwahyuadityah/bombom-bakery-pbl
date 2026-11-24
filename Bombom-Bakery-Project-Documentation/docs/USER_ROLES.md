# User Roles and Access

## 1. Superadmin

Representasi: pemilik usaha.

Hak akses:
- Melihat dashboard dan seluruh ringkasan.
- Melihat, membuat, mengubah, dan mengelola pesanan.
- Mengelola produk, kategori, varian, dan harga.
- Melihat dan mengelola stok serta riwayat.
- Melihat dan mengelola pencatatan keuangan.
- Melihat dan mengekspor laporan.
- Membuat, menonaktifkan, dan mengelola akun Admin.
- Mengelola pengaturan sistem.

## 2. Admin

Representasi: staf operasional yang diberi akun.

Hak akses awal:
- Melihat dashboard.
- Mengelola produk dan varian sesuai kewenangan.
- Mencatat hasil produksi.
- Membuat dan mengelola pesanan.
- Memperbarui status pesanan.
- Melihat stok dan riwayat.
- Melakukan penyesuaian stok jika diizinkan.
- Mencatat pengeluaran.
- Melihat dan mengekspor laporan sesuai kebijakan.

## 3. Keamanan

- Tidak ada pendaftaran publik untuk Superadmin.
- Pembuatan akun Admin dilakukan oleh Superadmin atau proses provisioning tepercaya.
- Role disimpan pada data yang tidak dapat diubah sendiri oleh pengguna.
- Firebase Security Rules harus memvalidasi akses.
- Menyembunyikan menu pada UI bukan pengganti otorisasi backend.
- Catat pengguna yang membuat atau mengubah data penting.

## 4. Catatan

Pembagian hak akses rinci untuk perubahan harga, koreksi transaksi selesai, dan penyesuaian stok perlu dikonfirmasi sebelum implementasi final.
