# Project Overview

## 1. Identitas

- Nama proyek: Bombom Bakery Management System
- Organisasi: Bombom Bakery
- Jenis solusi: aplikasi manajemen internal
- Platform: Android
- Bahasa: Kotlin
- UI Android: XML
- Backend: Firebase
- Database: Firebase Realtime Database
- Autentikasi: Firebase Authentication
- Mockup: HTML/CSS
- Ekspor laporan: Excel `.xlsx`

## 2. Profil usaha

Bombom Bakery merupakan usaha bakery rumahan yang mulai beroperasi pada 3 Agustus 2026. Produk unggulannya adalah Roti Bombom dengan beragam pilihan topping/varian. Target pelanggan meliputi ibu rumah tangga, pekerja kantoran, mahasiswa, dan masyarakat umum.

Penjualan berlangsung melalui outlet, WhatsApp, GoFood, GrabFood, ShopeeFood, dan kanal lain yang mungkin ditambahkan. Promosi dilakukan melalui media sosial.

## 3. Gambaran operasional

Operasional mencakup persiapan dan produksi roti, pengemasan, penambahan topping, pemanasan/pengukusan, pelayanan pelanggan, penerimaan pesanan, pemantauan stok, serta pencatatan penjualan.

Jumlah staf yang diketahui: enam orang, yaitu Finance, Supervisor, dua Outlet Crew, Baker, dan Manager. Namun, aplikasi versi awal hanya menggunakan dua role: Superadmin dan Admin.

## 4. Tujuan aplikasi

Memusatkan pencatatan pesanan dan pengelolaan stok produk jadi agar data lebih konsisten, operasional mudah dipantau, dan pemilik dapat melihat informasi dari perangkatnya.

## 5. Prinsip sistem

- Semua pesanan dari seluruh kanal dicatat manual.
- Aplikasi menjadi pencatatan internal terpusat, bukan pengganti POS/delivery.
- Stok yang dikelola adalah produk jadi, bukan bahan baku.
- Admin mencatat stok hasil produksi.
- Stok fisik berkurang saat pesanan selesai.
- Pesanan terkonfirmasi mengalokasikan stok agar tidak dipesan berlebihan.
- Data disinkronkan melalui Firebase saat perangkat terhubung internet.

## 6. Prioritas

Prioritas pertama: autentikasi, produk/varian, stok, pesanan, dan konsistensi stok.

Prioritas berikutnya: pencatatan keuangan, dashboard lanjutan, laporan, dan ekspor Excel.

## 7. Batasan

Tidak mencakup aplikasi pelanggan, integrasi API pihak ketiga, stok bahan baku, HPP, laba bersih, komisi/settlement platform, penggajian, penjadwalan staf, atau optimasi produksi otomatis.
