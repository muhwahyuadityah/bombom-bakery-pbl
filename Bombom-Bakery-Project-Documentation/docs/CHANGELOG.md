# Changelog

Catat perubahan keputusan, kebutuhan, desain, dan implementasi di sini.

## Baseline — 2026-11-18

- Nama proyek ditetapkan: Bombom Bakery Management System.
- Aplikasi internal Android.
- Stack: Kotlin, XML, Firebase Authentication, Firebase Realtime Database.
- Mockup awal menggunakan HTML/CSS.
- Role hanya Superadmin dan Admin.
- Semua pesanan dari semua kanal dicatat manual ke aplikasi.
- Stok fisik dikurangi ketika pesanan selesai (complete).
- Pesanan terkonfirmasi mengalokasikan stok.
- Admin mencatat stok hasil produksi.
- Inventory hanya produk jadi, bukan bahan baku.
- Harga dapat berbeda berdasarkan kanal.
- Keuangan hanya mencatat nilai penjualan dan pengeluaran.
- Tidak ada HPP, laba bersih, komisi, atau settlement pada versi awal.
- Laporan diekspor ke Excel `.xlsx`.
- Identitas visual mengacu pada logo Bombom Bakery dan palet Warm Bakery.

## Revisi Arsitektur & Aturan Bisnis — 2026-11-19

- **Backend:** Beralih dari Firebase Authentication & Firebase Realtime Database ke **Laravel REST API + MySQL + Laravel Sanctum** (mengikuti arahan dosen & memudahkan pembuktian kontrol server-side pada PBL Keamanan Informasi).
- **Status Pesanan:** Disederhanakan dari 6 status menjadi **4 status**: `Menunggu`, `Dikonfirmasi` (alokasi stok), `Selesai` (kurangi stok fisik & lepas alokasi), `Dibatalkan` (lepas alokasi jika sudah dikonfirmasi).
- **Hak Akses Role:** `Admin` dapat mengubah harga katalog per kanal dan mencatat pengeluaran operasional; **Laporan Keuangan & Ekspor Excel** hanya dapat diakses oleh `Superadmin`.
- **Integrasi PBL Keamanan Informasi:** Tim beranggotakan 3 orang dengan 1 anggota merangkap peran Analis Risiko & Dokumentasi secara bergantian per siklus. Seluruh artefak pengembangan disatukan dalam 1 monorepo Git.

## Format pencatatan perubahan

Untuk setiap perubahan, catat:
- Tanggal.
- Keputusan sebelumnya.
- Keputusan baru.
- Alasan.
- Dokumen/fitur terdampak.
- Persetujuan pengguna.
