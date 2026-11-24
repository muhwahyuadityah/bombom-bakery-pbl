# Open Questions

Dokumen ini memuat detail yang belum ditetapkan secara final. AI agent harus mengidentifikasinya dan meminta konfirmasi sebelum membuat asumsi yang berdampak pada bisnis.

## 1. Pesanan dan pembayaran

- Apakah satu pesanan boleh berisi beberapa varian sekaligus? (Disarankan: ya.)
- Apakah nama pelanggan wajib atau opsional?
- Apakah metode pembayaran perlu dibatasi pada tunai, transfer, QRIS, dan pembayaran platform, atau dapat dikelola dinamis?
- Apakah pesanan dapat diedit setelah dikonfirmasi? Jika ya, bagaimana penyesuaian alokasi stok dilakukan?
- Apakah status “menunggu konfirmasi” diperlukan untuk semua kanal, atau pesanan outlet dapat langsung dikonfirmasi?

## 2. Stok dan produksi

- Apakah stok dicatat per varian saja atau juga per lokasi penyimpanan?
- Siapa yang boleh melakukan penyesuaian stok selain pencatatan hasil produksi?
- Apakah penambahan stok produksi memerlukan persetujuan Superadmin?
- Bagaimana menangani produk rusak, hilang, atau kedaluwarsa?
- Apakah perlu pencatatan retur setelah pesanan selesai?

## 3. Hak akses

- Apakah Admin boleh mengubah harga katalog?
- Apakah Admin boleh mengubah harga khusus pada transaksi?
- Apakah Admin boleh melihat semua laporan keuangan?
- Apakah koreksi transaksi selesai hanya boleh dilakukan Superadmin?

## 4. Keuangan dan laporan

- Kategori pengeluaran awal apa saja yang akan digunakan?
- Apakah laporan memerlukan informasi nama admin yang mencatat transaksi?
- Format dan kolom Excel final perlu disepakati setelah mockup laporan.

## 5. Operasional teknis

- Minimal versi Android yang akan didukung.
- Apakah aplikasi akan dipasang melalui APK langsung atau distribusi lain?
- Berapa jumlah perangkat yang akan menggunakan aplikasi secara bersamaan?
- Apakah diperlukan foto produk?
- Apakah nomor pesanan dibuat otomatis dengan format tertentu?

## 6. Panduan untuk agent

Jangan menunda seluruh pekerjaan hanya karena pertanyaan ini belum dijawab. Agent dapat melanjutkan dokumentasi, user flow, dan mockup menggunakan asumsi yang diberi label sementara. Namun, jangan mengunci implementasi aturan yang belum disepakati tanpa konfirmasi.
