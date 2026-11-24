# Testing Plan

## 1. Authentication dan role

- Login dengan akun Superadmin.
- Login dengan akun Admin.
- Login dengan kredensial salah.
- Logout.
- Uji akses langsung ke data yang tidak diizinkan.
- Pastikan pengguna tidak dapat mengubah role sendiri.

## 2. Product management

- Tambah produk.
- Ubah produk.
- Tambah varian.
- Ubah varian.
- Atur harga per kanal.
- Nonaktifkan produk.
- Pastikan produk yang memiliki riwayat transaksi tidak dihapus permanen.

## 3. Production stock

- Admin menambah stok hasil produksi.
- Periksa stok fisik bertambah sesuai kuantitas.
- Periksa riwayat stok.
- Uji input nol, negatif, kosong, dan nilai tidak valid.

## 4. Order management

- Buat pesanan dari setiap kanal.
- Pastikan harga default sesuai kanal.
- Uji diskon dan perhitungan total.
- Uji perubahan status yang tidak valid.
- Pastikan snapshot produk dan harga tersimpan.

## 5. Stock allocation and deduction

Skenario dasar:
- Stok fisik 20.
- Konfirmasi pesanan 8.
- Ekspektasi: fisik 20, dipesan 8, tersedia 12.
- Selesaikan pesanan.
- Ekspektasi: fisik 12, dipesan 0, tersedia 12.

Skenario pembatalan:
- Stok fisik 20.
- Konfirmasi pesanan 8.
- Batalkan sebelum selesai.
- Ekspektasi: fisik 20, dipesan 0, tersedia 20.

Skenario stok tidak cukup:
- Stok fisik 10.
- Stok dipesan 7.
- Pesanan baru meminta 5.
- Ekspektasi: konfirmasi ditolak karena stok tersedia hanya 3.

Skenario idempotensi:
- Coba jalankan penyelesaian pesanan yang sama dua kali.
- Ekspektasi: stok hanya berkurang satu kali.

Skenario concurrency:
- Dua perangkat mencoba mengalokasikan stok yang sama secara bersamaan.
- Ekspektasi: total alokasi tidak melebihi stok fisik.

## 6. Finance and reports

- Catat penjualan.
- Catat pengeluaran.
- Filter periode.
- Periksa total per kanal.
- Periksa rincian produk terjual.
- Ekspor `.xlsx`.
- Cocokkan hasil ekspor dengan data aplikasi.

## 7. Multi-device and network

- Perubahan dari perangkat A terlihat pada perangkat B.
- Uji koneksi terputus.
- Uji kegagalan simpan.
- Pastikan UI tidak menyatakan sukses jika data belum berhasil disimpan.
- Uji konflik perubahan.

## 8. Kriteria rilis

Tidak boleh ada bug kritis pada autentikasi, otorisasi, transaksi stok, dan penyimpanan pesanan. Seluruh skenario inti harus lulus sebelum aplikasi dianggap siap digunakan.
