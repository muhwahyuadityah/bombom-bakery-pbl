# Siklus 1: Model Ancaman STRIDE dan Matriks Risiko 5x5

**Mata Kuliah:** Keamanan Informasi (PBL Terintegrasi)  
**Proyek:** Bombom Bakery Management System  
**Kelompok:** Kelompok 3, Program Studi Teknik Komputer dan Jaringan, Jurusan Teknik Informatika dan Komputer, Politeknik Negeri Ujung Pandang  
**Dokumen Rujukan:** [02_dfd_dan_inventaris_aset.md](02_dfd_dan_inventaris_aset.md) serta Lampiran A dan D Panduan Mahasiswa PBL Keamanan Informasi

---

## 1.1 Dasar Penilaian Risiko 5x5
Setiap ancaman dievaluasi pada kondisi sebelum kontrol keamanan diterapkan (Risiko Inheren / Kondisi A) mengacu pada Lampiran A Panduan Mahasiswa dengan perhitungan:

$$\text{Skor Risiko} = \text{Kemungkinan (1 sampai 5)} \times \text{Dampak (1 sampai 5)}$$

Pengelompokan tingkat risiko mengikuti rentang berikut:
- Skor 1 sampai 4: Rendah
- Skor 5 sampai 9: Sedang
- Skor 10 sampai 14: Tinggi
- Skor 15 sampai 25: Kritis

| Nilai | Kriteria Kemungkinan (L) | Kriteria Dampak (I) |
| :--- | :--- | :--- |
| 1 | Sangat jarang: membutuhkan keahlian yang sangat tinggi | Sangat kecil: tanpa data pribadi, gangguan kurang dari 1 jam |
| 2 | Jarang: membutuhkan keahlian khusus | Kecil: memengaruhi data internal terbatas |
| 3 | Mungkin: teknik serangan dikenal secara luas | Sedang: memengaruhi data pribadi atau operasional sebagian pengguna |
| 4 | Sering: alat bantu pengujian tersedia bebas (misalnya Wireshark, Postman, jadx) | Besar: kebocoran data sensitif/keuangan atau pengambilalihan akun/perangkat |
| 5 | Hampir pasti: dapat dilakukan dengan mudah oleh siapa saja | Sangat besar: kebocoran rahasia secara massal atau kendali penuh sistem |

---

## 1.2 Identifikasi Ancaman Berdasarkan STRIDE

| ID | Kategori STRIDE | Elemen DFD dan Aset | Uraian Skenario Ancaman (Kondisi A) | OWASP Mobile Top 10 (2024) | L | I | Skor dan Tingkat Risiko | Rujukan Mitigasi dan Uji |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| T-01 | Spoofing | DF-04, P2, A-01 | Pengiriman percobaan login secara berulang (brute-force) pada endpoint `/api/login` atau `/api/auth/firebase-login` untuk menebak kata sandi akun Superadmin atau Admin. | M3 | 4 | 4 | 16 (Kritis) | SR-03, SR-04 (Uji E2) |
| T-02 | Spoofing | DF-04, P2, A-06 | Mantan staf yang akunnya telah dinonaktifkan masih dapat masuk menggunakan token sesi lama yang belum dicabut, atau klien memalsukan identitas tanpa pemeriksaan tanda tangan JWT Firebase di server. | M3 | 3 | 4 | 12 (Tinggi) | SR-02, SR-05 (Uji E2) |
| T-03 | Tampering | DF-04, P3, A-04 | Pengubahan payload JSON pada permintaan `POST /api/orders`, misalnya mengirim harga satuan lebih rendah, kuantitas negatif, atau memesan `variant_id` yang nonaktif maupun sudah dihapus (SoftDeletes). | M4 | 4 | 4 | 16 (Kritis) | SR-06, SR-07 (Uji E2) |
| T-04 | Tampering | DF-04 (TB-1 dan TB-3), A-01, A-04 | Serangan Man-in-the-Middle pada jaringan lokal berbasis HTTP tidak terenkripsi untuk memodifikasi data permintaan atau respons API saat transit. | M5 | 4 | 4 | 16 (Kritis) | SR-01 (Uji E1) |
| T-05 | Tampering | P3, DS3, A-05 | Konfirmasi atau penyelesaian pesanan yang terjadi bersamaan dari dua perangkat (race condition) atau permintaan ganda sehingga stok fisik dan stok dipesan menjadi tidak konsisten hingga bernilai negatif. | M4 | 3 | 3 | 9 (Sedang) | SR-07 (Uji API) |
| T-06 | Repudiation | P2, P3, P4, DS3, A-07 | Perubahan harga saluran, koreksi stok fisik, pembatalan pesanan, penghapusan produk, atau percobaan akses tidak sah dilakukan tanpa catatan log sehingga pelakunya dapat menyangkal tindakan tersebut. | M3, M8 | 4 | 3 | 12 (Tinggi) | SR-11 (Uji E2) |
| T-07 | Information Disclosure | DF-04 (TB-1 dan TB-3), A-01, A-03 | Penyadapan lalu lintas HTTP tanpa enkripsi TLS pada jaringan LAN menggunakan Wireshark atau mitmproxy sehingga token `Bearer`, kredensial login, serta data omzet dan laporan terbaca dalam bentuk teks polos. | M5 | 5 | 4 | 20 (Kritis) | SR-01 (Uji E1) |
| T-08 | Information Disclosure | DS4, Repositori Git, A-02 | Berkas sensitif seperti `.env`, `firebase-credentials.json`, `google-services.json`, atau keystore rilis tidak sengaja masuk ke riwayat commit Git maupun tertanam langsung di dalam kode. | M1 | 4 | 5 | 20 (Kritis) | SR-08 (Uji E3 / gitleaks) |
| T-09 | Information Disclosure | P1, DS1 (TB-1), A-01 | Pengambilan token sesi dari perangkat Android melalui penyimpanan `SharedPreferences` tanpa enkripsi, cadangan aplikasi (`allowBackup="true"`), pencetakan header pada Logcat, atau dekompilasi APK menggunakan `jadx` tanpa obfuscation. | M7, M9 | 4 | 4 | 16 (Kritis) | SR-09, SR-10 (Uji E3 / MobSF) |
| T-10 | Denial of Service | DF-04, DF-08, P2, P3, A-08 | Pengiriman permintaan API secara berlebihan pada endpoint login atau operasional, serta pengunggahan berkas berukuran besar atau bukan format gambar pada fitur unggah foto produk. | M4, M8 | 3 | 3 | 9 (Sedang) | SR-04, SR-12 (Uji E2) |
| T-11 | Elevation of Privilege | DF-04, P2, P4, A-03, A-06 | Pengguna dengan peran `admin` mengirimkan permintaan langsung menggunakan token miliknya ke endpoint khusus `superadmin`, yaitu `/api/reports/summary`, `/api/reports/export`, `/api/users`, `/api/audit-logs`, dan pengaturan saluran penjualan. | M3 | 4 | 4 | 16 (Kritis) | SR-02, SR-03 (Uji E2) |
| T-12 | Elevation of Privilege | P1, DS1 (TB-1), A-01, A-06 | Pemanggilan komponen Activity internal Android oleh aplikasi pihak ketiga apabila berstatus `exported="true"`, atau pemakaian token sesi tanpa batas waktu kedaluwarsa. | M8, M3 | 3 | 3 | 9 (Sedang) | SR-05, SR-10 (Checklist 15 Butir) |

---

## 1.3 Peta Matriks Risiko 5x5 (Kondisi A)

| Kemungkinan (L) / Dampak (I) | 1 (Sangat Kecil) | 2 (Kecil) | 3 (Sedang) | 4 (Besar) | 5 (Sangat Besar) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 5 (Hampir Pasti) | - | - | - | T-07 (20, Kritis) | - |
| 4 (Sering) | - | - | T-06 (12, Tinggi) | T-01, T-03, T-04, T-09, T-11 (16, Kritis) | T-08 (20, Kritis) |
| 3 (Mungkin) | - | - | T-05, T-10, T-12 (9, Sedang) | T-02 (12, Tinggi) | - |
| 2 (Jarang) | - | - | - | - | - |
| 1 (Sangat Jarang) | - | - | - | - | - |

### Ringkasan Sebaran Risiko Awal
Berdasarkan pemetaan di atas, terdapat 12 ancaman yang teridentifikasi pada Kondisi A dengan rincian:
- Tingkat Kritis (skor 15 sampai 25): 7 ancaman (T-07 dan T-08 dengan skor 20; T-01, T-03, T-04, T-09, dan T-11 dengan skor 16).
- Tingkat Tinggi (skor 10 sampai 14): 2 ancaman (T-02 dan T-06 dengan skor 12).
- Tingkat Sedang (skor 5 sampai 9): 3 ancaman (T-05, T-10, dan T-12 dengan skor 9).
- Tingkat Rendah (skor 1 sampai 4): 0 ancaman.

Mengacu pada ketentuan tugas besar, seluruh ancaman pada kategori Sedang ke atas diprioritaskan penanganannya melalui persyaratan keamanan terukur pada tahap berikutnya.

---

## 1.4 Rencana Penurunan Risiko (Kondisi A ke Kondisi B)
Tabel berikut merangkum target penurunan risiko setelah seluruh kontrol keamanan diaktifkan pada Kondisi B dan dibuktikan melalui eksperimen di Siklus 3:

| Kelompok Ancaman | Risiko Awal (Kondisi A) | Kontrol Keamanan yang Diterapkan (Kondisi B) | Perkiraan Risiko Residual | Metode Pembuktian |
| :--- | :--- | :--- | :--- | :--- |
| T-04, T-07 (Penyadapan dan manipulasi lalu lintas HTTP) | 16 sampai 20 (Kritis) | Komunikasi HTTPS/TLS penuh serta `cleartextTrafficPermitted="false"` pada konfigurasi rilis Android | 4 (Rendah), dengan asumsi sertifikat TLS valid | Eksperimen E1 (Wireshark / mitmproxy) |
| T-01, T-02, T-03, T-06, T-10, T-11 (Autentikasi, RBAC, harga, rate limit, dan audit log) | 9 sampai 16 (Sedang hingga Kritis) | Verifikasi JWT Firebase di server, middleware `role:superadmin` (HTTP 403), `throttle:login` (HTTP 429), perhitungan harga di server, `lockForUpdate`, `SecurityAuditLog`, serta token TTL 24 jam dan pencabutan otomatis | 3 sampai 4 (Rendah), dengan sisa risiko apabila staf membagikan kata sandi secara lisan | Eksperimen E2 (Uji API, ACL, dan audit log) |
| T-08, T-09, T-12 (Rahasia repositori dan penyimpanan APK) | 9 sampai 20 (Sedang hingga Kritis) | Pemblokiran rahasia melalui `.gitignore`, Android Keystore AES-256-GCM, `allowBackup="false"`, `exported="false"`, R8 minify, serta penyensoran header `Authorization` pada Logcat | 4 sampai 6 (Rendah hingga Sedang), dengan sisa risiko jika perangkat hilang dalam kondisi layar tidak terkunci | Eksperimen E3 (gitleaks, MobSF, jadx) |
