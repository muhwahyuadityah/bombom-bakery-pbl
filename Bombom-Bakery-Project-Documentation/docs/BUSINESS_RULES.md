# Business Rules

Aturan berikut merupakan acuan wajib implementasi.

## Pesanan

- BR-01: Semua pesanan dari setiap kanal dicatat ke aplikasi secara manual.
- BR-02: Setiap pesanan memiliki sumber/kanal penjualan.
- BR-03: Harga default mengikuti kanal penjualan dan varian.
- BR-04: Simpan snapshot nama produk, varian, kuantitas, dan harga pada transaksi.
- BR-05: Pesanan yang belum dikonfirmasi belum mengalokasikan stok.
- BR-06: Pesanan yang dikonfirmasi harus mengalokasikan stok.
- BR-07: Sistem harus menolak konfirmasi jika stok tersedia tidak cukup.
- BR-08: Status pesanan mengikuti alur yang diizinkan.
- BR-09: Pesanan dibatalkan sebelum selesai harus melepaskan alokasi.
- BR-10: Pesanan selesai tidak boleh diproses selesai dua kali.

## Stok

- BR-11: Sistem mengelola produk jadi, bukan bahan baku.
- BR-12: Admin mencatat penambahan stok hasil produksi.
- BR-13: Stok fisik tidak berkurang saat pesanan dibuat, dikonfirmasi, atau diproses.
- BR-14: Stok fisik berkurang ketika pesanan menjadi selesai.
- BR-15: Stok tersedia = stok fisik - stok dipesan.
- BR-16: Stok tersedia tidak boleh negatif.
- BR-17: Setiap perubahan stok memiliki riwayat dan referensi sumber perubahan.
- BR-18: Perubahan stok harus aman terhadap operasi bersamaan dari beberapa perangkat.
- BR-19: Penyelesaian pesanan harus atomik/idempoten: kurangi stok fisik dan lepaskan alokasi tepat satu kali.

## Data dan pengguna

- BR-20: Produk yang telah digunakan pada transaksi tidak dihapus permanen; nonaktifkan.
- BR-21: Setiap perubahan penting menyimpan pengguna dan waktu.
- BR-22: Hak akses mengikuti role Superadmin/Admin.
- BR-23: Data disinkronkan melalui Firebase saat terhubung internet.

## Keuangan

- BR-24: Catat nilai penjualan dan pengeluaran.
- BR-25: Pembayaran online dicatat sebesar nilai penjualan; komisi dan settlement tidak termasuk versi awal.
- BR-26: Jangan menyebut selisih penjualan dan pengeluaran sebagai laba atau saldo kas aktual.
- BR-27: Tidak ada perhitungan HPP atau laba bersih pada versi awal.

## Model stok

Misalnya:
- Stok fisik = 20.
- Pesanan terkonfirmasi = 8.
- Stok dipesan = 8.
- Stok tersedia = 12.

Ketika pesanan selesai:
- Stok fisik menjadi 12.
- Stok dipesan menjadi 0.
- Stok tersedia tetap 12.

Ketika pesanan dibatalkan sebelum selesai:
- Stok fisik tetap 20.
- Stok dipesan menjadi 0.
- Stok tersedia kembali 20.
