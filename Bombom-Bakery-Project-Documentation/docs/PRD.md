# Product Requirements Document (PRD)

## 1. Product vision

Aplikasi internal Android untuk memusatkan pencatatan pesanan dan stok produk jadi Bombom Bakery, menjaga konsistensi persediaan, dan membantu pemilik memantau operasional.

## 2. Pengguna

### Superadmin
Pemilik usaha. Memiliki akses penuh untuk melihat dan mengelola seluruh data, termasuk akun Admin, produk, harga, pesanan, stok, pengeluaran, laporan, dan pengaturan.

### Admin
Pengguna operasional. Dapat mengelola produk/varian, mencatat stok produksi, membuat dan memperbarui pesanan, melakukan tindakan stok sesuai kewenangan, mencatat pengeluaran, serta melihat/mengekspor laporan sesuai kebijakan.

## 3. Fitur fungsional

### Prioritas 1 — Core

- FR-01 Authentication: login/logout dengan akun terdaftar.
- FR-02 Role access: tampilan dan izin sesuai role; keamanan juga ditegakkan melalui Firebase Security Rules.
- FR-03 Dashboard: ringkasan pesanan, status, penjualan hari ini, stok menipis/habis.
- FR-04 Product management: CRUD produk/kategori/varian secara dinamis; produk yang pernah dipakai transaksi dinonaktifkan, bukan dihapus permanen.
- FR-05 Channel pricing: harga tiap varian dapat berbeda berdasarkan kanal.
- FR-06 Inventory: stok fisik, stok dipesan, stok tersedia, batas minimum, dan riwayat.
- FR-07 Production stock: Admin mencatat hasil produksi sebagai penambahan stok.
- FR-08 Order entry: pencatatan manual pesanan dari semua kanal.
- FR-09 Order status: menunggu konfirmasi, dikonfirmasi, diproses, siap, selesai, dibatalkan.
- FR-10 Stock allocation: alokasi stok ketika pesanan dikonfirmasi.
- FR-11 Stock deduction: pengurangan stok fisik ketika pesanan selesai, tepat satu kali.

### Prioritas 2 — Supporting

- FR-12 Financial records: pencatatan penjualan dan pengeluaran.
- FR-13 Reports: ringkasan dan rincian penjualan, kanal, produk terjual, pengeluaran, dan riwayat stok.
- FR-14 Excel export: ekspor `.xlsx` dengan filter periode.
- FR-15 Cloud sync: sinkronisasi data ant perangkat melalui Firebase.

## 4. Data pesanan

Setiap pesanan setidaknya menyimpan:
- ID/nomor pesanan.
- Tanggal dan waktu.
- Kanal penjualan.
- Nama pelanggan (opsional).
- Item produk dan varian.
- Kuantitas.
- Harga satuan saat transaksi.
- Diskon (jika ada).
- Total.
- Metode pembayaran.
- Status.
- Pengguna pembuat dan waktu pembaruan.
- Catatan (opsional).

Simpan snapshot nama produk, varian, dan harga pada item transaksi agar riwayat tidak berubah ketika katalog diperbarui.

## 5. Kanal penjualan

Kanal awal:
- Outlet.
- WhatsApp.
- GoFood.
- GrabFood.
- ShopeeFood.
- Lainnya.

Kanal sebaiknya dapat dikelola melalui pengaturan, bukan ditanam permanen dalam kode.

## 6. Harga

Harga default diambil dari varian dan kanal penjualan. Jika perubahan harga manual diizinkan, batasi berdasarkan role dan simpan informasi harga aktual dalam transaksi. Kebijakan final tentang siapa yang boleh mengubah harga transaksi dicatat di `OPEN_QUESTIONS.md`.

## 7. Kebutuhan nonfungsional

- Usability: alur input cepat dan mudah dipahami.
- Security: autentikasi dan otorisasi berbasis role.
- Data integrity: transaksi stok konsisten dan tidak ganda.
- Performance: daftar dan ringkasan dimuat secara wajar.
- Sync: data diperbarui ant perangkat melalui Firebase.
- Maintainability: kode modular dan terdokumentasi.
- Responsiveness: mockup menyesuaikan ukuran layar.

## 8. Kriteria penerimaan

- Pengguna dapat login sesuai role.
- Produk dan varian dapat ditambahkan serta dinonaktifkan.
- Harga kanal dapat diatur.
- Admin dapat mencatat hasil produksi.
- Pesanan dari semua kanal dapat dimasukkan.
- Sistem menolak konfirmasi jika stok tersedia tidak cukup.
- Konfirmasi mengalokasikan stok tanpa mengurangi stok fisik.
- Status selesai mengurangi stok fisik dan melepaskan alokasi satu kali.
- Pembatalan sebelum selesai melepaskan alokasi.
- Data dapat diakses dari perangkat lain saat online.
- Laporan dapat difilter dan diekspor ke Excel.

## 9. Di luar cakupan

Aplikasi pelanggan, API delivery/POS, bahan baku, HPP, laba bersih, settlement/komisi, payroll, jadwal karyawan, dan optimasi produksi.
