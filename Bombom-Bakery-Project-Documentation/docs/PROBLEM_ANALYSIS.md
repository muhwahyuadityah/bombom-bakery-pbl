# Problem Analysis

## 1. Latar belakang

Bombom Bakery melayani pelanggan melalui beberapa kanal penjualan. Setiap pesanan perlu dicatat dan diproses, sementara ketersediaan produk jadi perlu dipantau. Ketika pencatatan pesanan dan stok belum terpusat, informasi antarcatatan dapat berbeda dan menyulitkan staf memastikan produk masih tersedia.

Kondisi tersebut dapat menimbulkan pesanan yang melebihi stok tersedia, keterlambatan pelayanan, dan kesulitan pemilik memantau kondisi outlet. Data penjualan dan pengeluaran juga perlu dirangkum agar pemilik memperoleh gambaran operasional.

## 2. Identifikasi masalah

1. Pesanan berasal dari banyak kanal dan perlu dihimpun ke satu pencatatan.
2. Informasi stok dapat berbeda dari kondisi persediaan sebenarnya.
3. Perubahan stok karena produksi dan pesanan perlu dicatat konsisten.
4. Pesanan aktif dapat menggunakan stok yang sama jika tidak ada mekanisme alokasi.
5. Pemilik memerlukan akses pemantauan dari perangkat lain.
6. Rekap penjualan dan pengeluaran membutuhkan proses yang praktis.

## 3. Akar masalah

Belum adanya satu sistem internal yang menghubungkan pencatatan pesanan, alokasi stok, penambahan stok produksi, dan pemantauan persediaan. Dengan banyak kanal penjualan, proses manual yang tersebar meningkatkan risiko ketidaksesuaian data.

## 4. Dampak

- Stok yang ditampilkan tidak selalu mencerminkan ketersediaan untuk pesanan baru.
- Pesanan dapat diterima tanpa persediaan yang cukup.
- Staf membutuhkan waktu untuk memeriksa beberapa sumber informasi.
- Pemilik tidak memperoleh ringkasan operasional secara cepat.
- Rekap penjualan dan pengeluaran membutuhkan pekerjaan tambahan.

## 5. Tujuan solusi

- Memusatkan seluruh pencatatan pesanan.
- Menyediakan data produk, varian, dan harga per kanal.
- Mencatat penambahan stok hasil produksi oleh Admin.
- Mengalokasikan stok saat pesanan dikonfirmasi.
- Mengurangi stok fisik saat pesanan selesai.
- Menyediakan dashboard dan laporan.

## 6. Ruang lingkup solusi

Sistem hanya mengelola produk jadi. Seluruh pesanan dari outlet dan kanal online dimasukkan manual. Tidak ada integrasi API langsung dengan kanal eksternal pada versi awal. Keuangan dibatasi pada pencatatan nilai penjualan dan pengeluaran; tidak menghitung HPP atau laba bersih.
