# System Architecture

## 1. Stack

- Android native.
- Kotlin.
- XML layouts.
- Material Components.
- Firebase Authentication.
- Firebase Realtime Database.
- HTML/CSS untuk mockup.
- Pustaka ekspor `.xlsx` yang kompatibel dengan Android.

## 2. Pola arsitektur

Rekomendasi: MVVM dengan pemisahan tanggung jawab.

### Presentation
Activity/Fragment, XML, Adapter, ViewModel, UI state.

### Domain
Use case dan aturan bisnis inti seperti konfirmasi pesanan, alokasi stok, penyelesaian pesanan, pembatalan, dan penambahan stok produksi.

### Data
Repository, Firebase data source, model/DTO, mapping data.

### Shared
Validasi, format mata uang/tanggal, logging, komponen UI, dan helper ekspor.

Jangan menempatkan seluruh business logic dalam Activity atau Fragment.

## 3. Integrasi Firebase

Firebase Authentication menangani identitas pengguna. Data profil dan role disimpan dengan mekanisme yang tidak memungkinkan pengguna menaikkan hak aksesnya sendiri.

Firebase Realtime Database menyimpan data produk, varian, pesanan, stok, riwayat stok, pengeluaran, dan konfigurasi.

Firebase Security Rules harus dirancang dan diuji. Jangan mengandalkan pembatasan UI saja.

## 4. Konsistensi stok

Operasi penting:
- Konfirmasi pesanan: validasi dan alokasi stok.
- Pembatalan sebelum selesai: lepaskan alokasi.
- Penyelesaian: kurangi stok fisik dan lepaskan alokasi.
- Stok produksi: tambah stok fisik.

Gunakan transaksi atomik atau desain transaksi yang sesuai dengan kemampuan Firebase Realtime Database. Perhatikan bahwa operasi yang melibatkan beberapa lokasi data harus dirancang agar tidak menghasilkan keadaan setengah berhasil. Pertimbangkan satu node transaksi stok/order atau mekanisme idempotensi dan pemulihan yang tepat.

Jangan mengasumsikan update multi-path biasa otomatis memberikan seluruh jaminan bisnis yang dibutuhkan tanpa desain dan pengujian.

## 5. Sinkronisasi dan koneksi

Data disinkronkan melalui Firebase saat online. UI harus menunjukkan kegagalan jaringan/penyimpanan dengan jelas. Dukungan offline penuh bukan persyaratan yang sudah disepakati dan tidak boleh diklaim sebelum dibangun serta diuji.

## 6. Prinsip implementasi

- Repository pattern.
- Validasi input.
- Error handling.
- State loading/empty/error/success.
- Audit trail perubahan penting.
- Idempotensi untuk operasi penyelesaian pesanan.
- Pengujian unit untuk perhitungan dan aturan stok.
- Pengujian integrasi untuk Firebase dan multi-device.
