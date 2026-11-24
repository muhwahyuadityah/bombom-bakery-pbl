# User Flow

## 1. Alur umum

Buka aplikasi → Login → Dashboard → pilih modul sesuai pekerjaan.

## 2. Persiapan katalog dan stok

1. Admin/Superadmin membuka Produk.
2. Membuat atau memperbarui produk.
3. Mengelola varian.
4. Mengatur harga per kanal.
5. Admin membuka Stok Produksi.
6. Memilih varian dan memasukkan jumlah hasil produksi.
7. Sistem menambah stok fisik dan mencatat riwayat.

## 3. Alur pesanan

1. Admin menerima pesanan dari salah satu kanal.
2. Admin membuka form pesanan.
3. Memilih kanal.
4. Menambahkan produk/varian dan kuantitas.
5. Sistem mengambil harga default kanal.
6. Sistem menghitung subtotal dan total.
7. Pesanan disimpan dengan status menunggu konfirmasi.
8. Ketika dikonfirmasi, sistem memeriksa stok tersedia.
9. Jika cukup, sistem mengalokasikan stok.
10. Admin memperbarui status menjadi diproses dan siap.
11. Ketika selesai, sistem mengurangi stok fisik dan melepas alokasi.
12. Riwayat stok dan transaksi diperbarui.

## 4. Alur pembatalan

- Pesanan yang belum dikonfirmasi: batalkan tanpa perubahan stok.
- Pesanan yang sudah dikonfirmasi tetapi belum selesai: batalkan dan lepaskan alokasi.
- Pesanan selesai: jangan membatalkan secara langsung; gunakan proses koreksi/retur yang perlu dirancang dengan audit trail.

## 5. Alur pemantauan pemilik

Login Superadmin → Dashboard → pantau pesanan, penjualan, dan stok → buka laporan → pilih periode → ekspor Excel.

## 6. Catatan navigasi

Menu utama yang direncanakan:
- Dashboard
- Pesanan
- Produk
- Stok
- Keuangan
- Laporan
- Pengaturan

Susunan akhir dapat disesuaikan dengan hasil wireframe dan ukuran layar Android.
