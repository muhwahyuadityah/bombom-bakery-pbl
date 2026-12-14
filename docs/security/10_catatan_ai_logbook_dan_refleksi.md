# Catatan Penggunaan AI, Logbook Mingguan, dan Refleksi Individu

**Mata Kuliah:** Keamanan Informasi (PBL Terintegrasi)  
**Proyek:** Bombom Bakery Management System  
**Kelompok:** Kelompok 3, Program Studi Teknik Komputer dan Jaringan, Jurusan Teknik Informatika dan Komputer, Politeknik Negeri Ujung Pandang  
**Acuan:** Bab 10, Bab 11, dan Lampiran F Panduan Mahasiswa PBL Keamanan Informasi

---

## Bagian 1: Catatan Penggunaan AI (Ringkas per Siklus)

Sesuai Bab 11 Panduan Mahasiswa, kecerdasan buatan (AI) hanya digunakan sebagai alat bantu kerja (penyusunan struktur dokumen, perumusan skrip uji lab, dan diskusi pemahaman konsep), bukan sebagai sumber bukti. Seluruh pemindaian, perbaikan kode, dan eksperimen dijalankan langsung pada lingkungan lokal kelompok, tanpa memasukkan berkas rahasia produksi (`.env`, `firebase-credentials.json`, atau `google-services.json`) ke layanan AI publik.

### 1.1 Siklus 1 (Merancang Aman)
- **Alat Bantu yang Digunakan:** Asisten AI berbasis teks dalam lingkungan pengembangan lokal.
- **Bentuk Penggunaan:** Diskusi pemahaman struktur panduan PBL, verifikasi sumber berita insiden aplikasi mobile Tea (Juli 2025), perumusan sintaks diagram Mermaid DFD, serta penyusunan struktur tabel STRIDE, Matriks Risiko 5x5, dan daftar persyaratan `SR-01` sampai `SR-12`.
- **Verifikasi oleh Kelompok:** Kelompok memeriksa kesesuaian seluruh fakta kronologi kasus Tea dengan 6 referensi kredibel (404 Media, TechCrunch, The Guardian, Forbes, Business Insider, dan OWASP MASVS v2.1) serta mencocokkan setiap kode elemen DFD dan persyaratan keamanan dengan arsitektur nyata aplikasi Android dan backend Laravel 13 milik kelompok.

### 1.2 Siklus 2 (Membangun Aman)
- **Alat Bantu yang Digunakan:** Asisten AI untuk penelaahan kode dan penyusunan perintah pemindaian statis.
- **Bentuk Penggunaan:** Membantu meninjau 7 area kontrol wajib pada kode sumber (`TokenManager.kt`, `EnsureRole.php`, `AppServiceProvider.php`, `AndroidManifest.xml`, `build.gradle.kts`), menyusun perintah `composer audit`, `gitleaks`, `aapt2`, dan `jadx`, serta menyusun format RoE (Lampiran B) dan rencana eksperimen E1, E2, E3 (Lampiran C).
- **Verifikasi oleh Kelompok:** Seluruh bukti pada `docs/security/evidence/` dihasilkan dari eksekusi nyata di perangkat kelompok (termasuk temuan asli 24 advisory `composer audit` yang diperbaiki menjadi 0 advisory dan kelulusan 11/11 skenario `php artisan test`). Satu indikasi string `service_account` pada APK rilis diperiksa manual hingga terkonfirmasi sebagai Positif Palsu (`google_auth_service_accounts`).

### 1.3 Siklus 3 (Menguji dan Membuktikan)
- **Alat Bantu yang Digunakan:** Asisten AI untuk penyusunan skrip otomatisasi pengujian lab (`run_experiments_e1_e2_e3.py`) serta penyusunan draf struktur dokumen Checklist, Simulasi Insiden (UU PDP), dan Security Case.
- **Bentuk Penggunaan:** Membangun harness pengujian lokal terisolasi (SQLite dummy + proxy TLS OpenSSL) untuk mengeksekusi 3 kali pengulangan E1, E2, dan E3 serta merapikan struktur argumen `Security Case` (Klaim, Sub-Klaim, Argumen, Bukti, Risiko Residual).
- **Verifikasi oleh Kelompok:** Kelompok memverifikasi langsung keluaran `tshark` pada `e1_http_vs_tls_sample.pcap`, memeriksa catatan 45 entri pada `/api/audit-logs` selama E2, memeriksa keluaran 3 kali pengulangan `gitleaks` dan `aapt2`/`jadx` pada E3, serta meninjau kesesuaian pasal pemberitahuan 3 x 24 jam pada UU Nomor 27 Tahun 2022 (UU PDP).

---

## Bagian 2: Format Logbook Mingguan Kelompok 3 (Diisi Masing-Masing Anggota)

Sesuai Bab 10 Panduan Mahasiswa, setiap anggota wajib mencatat logbook mingguan sepanjang 3 sampai 5 kalimat berisi: apa yang dikerjakan, bukti (nomor commit atau tautan berkas), serta kendala yang dihadapi.

### 2.1 Logbook Muh. Wahyu Aditya H. (47124070)
- **Siklus 1 (Peran: Arsitek dan Analis):** Memetakan arsitektur hybrid Bombom Bakery ke dalam DFD Level 1, 3 batas kepercayaan, 8 aset kritis, 12 ancaman STRIDE, serta menyusun analisis insiden cermin aplikasi Tea (Juli 2025). Bukti tersimpan pada commit `83a819b` (`docs/security/01` sampai `04`). Kendala awal adalah menyelaraskan perbedaan struktur awal RPP dengan arsitektur hybrid terbaru serta membedakan risiko inheren dan residual secara objektif.
- **Siklus 2 (Peran: Penguji dan Insinyur):** Melakukan audit 7 area kontrol wajib pada kode Android dan Laravel, menjalankan `composer audit` yang menemukan 24 advisory kerentanan, memperbarui 44 paket hingga 0 kerentanan, menambahkan batas rate limit login per IP di `AppServiceProvider.php`, serta menjalankan scan `gitleaks`, `aapt2`, dan `jadx`. Bukti tersimpan pada commit `f7f59f3` dan `10e8830`. Kendala yang dihadapi adalah instalasi alat berbasis MSI yang tertahan izin UAC dan Npcap Windows, yang diatasi dengan penggunaan `jadx` portabel dan verifikasi `tshark`.
- **Siklus 3 (Peran: Insinyur dan Arsitek):** Menjalankan eksperimen nyata E1 (HTTP dibandingkan HTTPS/TLSv1.3 dengan berkas `.pcap`), E2 (RBAC 403, brute-force 429, harga server-side, pencabutan token 401, dan audit log), serta E3 (`gitleaks` dan dekompilasi APK Debug dibandingkan Rilis) masing-masing 3 kali pengulangan, lalu menyusun dokumen `Security Case`. Bukti tersimpan pada `docs/security/07` sampai `09` dan direktori `docs/security/evidence/`. Kendala yang muncul adalah konfigurasi OpenSSL lokal XAMPP yang membutuhkan parameter berkas `-config` serta pemisahan basis data uji SQLite agar tidak mengubah data demo MySQL.

### 2.2 Logbook Aisyah (47124071)
*(Catatan: Silakan tinjau dan sesuaikan kalimat dengan pengalaman pribadi Aisyah sebelum dikumpulkan.)*
- **Siklus 1 (Peran: Insinyur):** Membantu memetakan kebutuhan keamanan hasil STRIDE (SR-01 sampai SR-12) ke daftar fitur dan layar antarmuka Android Bombom Bakery, termasuk pemisahan tampilan menu Admin dan Superadmin serta validasi input pada layar pemesanan dan produk. Bukti tersimpan pada `docs/security/04_persyaratan_keamanan_dan_backlog.md` dan commit `40427d6`. Kendala awal adalah memahami hubungan antara ancaman API di server dengan desain antarmuka Android.
- **Siklus 2 (Peran: Analis):** Meninjau ulang pemetaan risiko 5x5 terhadap temuan audit kontrol kode serta mendokumentasikan lima catatan kompromi (trade-off) antara kemudahan operasional staf kasir dan pengetatan keamanan (seperti durasi token 24 jam dan pembedaan mode Debug dan Rilis). Bukti tersimpan pada `docs/security/05_audit_kontrol_dan_tradeoff.md`. Kendala yang dihadapi adalah menyusun argumentasi kompromi yang seimbang antara kebutuhan bisnis UMKM dan prinsip keamanan minimum.
- **Siklus 3 (Peran: Penguji):** Memeriksa kelengkapan Checklist Dasar 15 Butir OWASP MASVS v2.1, memverifikasi hasil 3 kali pengulangan E1, E2, dan E3 pada berkas bukti, serta menyiapkan formulir laporan uji silang antar grup sesuai RoE. Bukti tersimpan pada `docs/security/07_checklist_masvs_dan_hasil_eksperimen.md` dan `08_uji_silang_dan_simulasi_insiden.md`. Kendala yang dihadapi adalah membedakan hasil indikasi mentah alat pemindai dengan positif palsu pada hasil dekompilasi APK.

### 2.3 Logbook Andi Sulistiani Kamil (47124055)
*(Catatan: Silakan tinjau dan sesuaikan kalimat dengan pengalaman pribadi Andi Sulistiani sebelum dikumpulkan.)*
- **Siklus 1 (Peran: Penguji):** Membantu meninjau keterujian setiap persyaratan keamanan (`SR-01` sampai `SR-12`) agar masing-masing memiliki kriteria lulus/gagal dan alat verifikasi yang jelas untuk tahap pengujian, serta menyusun bahan presentasi singkat Siklus 1. Bukti tersimpan pada `docs/security/04_persyaratan_keamanan_dan_backlog.md`. Kendala awal adalah merumuskan persyaratan keamanan yang spesifik dan dapat diukur, bukan pernyataan umum.
- **Siklus 2 (Peran: Arsitek):** Menyusun Lembar Kesepakatan Uji (RoE) sesuai Lampiran B dan merancang prosedur eksperimen Kondisi A dibandingkan Kondisi B (E1, E2, dan E3) agar dapat diulang secara konsisten oleh penguji lain. Bukti tersimpan pada `docs/security/06_roe_dan_rencana_eksperimen.md`. Kendala yang dihadapi adalah menetapkan batas ruang lingkup lab terisolasi agar tidak menyentuh layanan Firebase publik.
- **Siklus 3 (Peran: Analis):** Menganalisis penurunan skor risiko dari Kondisi A ke Kondisi B berdasarkan bukti eksperimen, menyusun skenario simulasi respons insiden berdasarkan Pasal 46 UU PDP (batas 3 x 24 jam), serta membantu merangkum risiko residual pada dokumen `Security Case`. Bukti tersimpan pada `docs/security/08_uji_silang_dan_simulasi_insiden.md` dan `09_security_case_final.md`. Kendala yang dihadapi adalah memetakan kewajiban hukum UU PDP ke alur teknis penahanan dan pemulihan sistem UMKM.

---

## Bagian 3: Templat Refleksi Individu Per Siklus (Lampiran F: Apa? - Lalu Apa? - Sekarang Apa?)

Sesuai Lampiran F Panduan Mahasiswa, setiap anggota menyusun refleksi pribadi (1 sampai 2 halaman per siklus) menggunakan tiga pertanyaan pemandu berikut. Bagian di bawah ini merupakan **kerangka panduan** agar setiap anggota menuliskan pengalaman autentiknya sendiri (baik sebagai pembuat yang kodenya ternyata memiliki celah, maupun sebagai penguji yang menemukan celah tersebut):

### Pola Penulisan Refleksi (Lampiran F)
1. **Apa? (Pengalaman Nyata):**
   - Ceritakan pengalaman konkret di siklus tersebut. Contoh fakta nyata dari proyek kita yang dapat direfleksikan:
     - *Siklus 1:* Membaca kasus aplikasi Tea (Juli 2025) dan menyadari bahwa kebocoran 72.000 foto serta 1,1 juta pesan bisa terjadi hanya karena konfigurasi cloud yang terlupakan, tanpa teknik peretasan rumit.
     - *Siklus 2:* Sebagai pembuat aplikasi yang merasa kode sudah aman, ternyata saat menjalankan `composer audit` muncul **24 advisory kerentanan pada 7 paket** termasuk `laravel/framework`, dan saat membongkar `app-debug.apk` di `jadx`, seluruh 204 kelas aplikasi terbaca sangat jelas.
     - *Siklus 3:* Melihat langsung di Wireshark (`e1_http_vs_tls_sample.pcap`) bahwa kata sandi dan token `Bearer` pada HTTP port 8000 terbaca polos dalam hitungan detik, lalu benar-benar berubah menjadi data acak TLSv1.3 di port 8443; serta melihat percobaan akses `admin` ke `/api/reports/summary` langsung ditolak `403` dan muncul di `security_audit_logs`.
2. **Lalu Apa? (Makna dan Konsep/Standar):**
   - Jelaskan mengapa temuan tersebut penting dan standar apa yang menjelaskannya (misalnya OWASP Mobile Top 10 2024: M2 untuk dependensi usang, M3 untuk broken authorization, M5 untuk komunikasi tidak aman, M7 untuk ketiadaan obfuscation/debuggable, dan UU PDP Pasal 46 untuk kewajiban pelaporan insiden 3 x 24 jam).
   - Jelaskan perubahan sudut pandang Anda antara posisi **pembuat aplikasi** (yang fokus fitur berjalan) dan posisi **penguji keamanan** (yang mencari cara agar fitur bisa disalahgunakan).
3. **Sekarang Apa? (Tindakan Berbeda ke Depan):**
   - Sebutkan kebiasaan konkret yang akan selalu Anda terapkan sejak awal saat membuat aplikasi berikutnya (misalnya: langsung menyiapkan `.gitignore` rahasia sebelum commit pertama, selalu menguji RBAC dengan akun non-admin, menjalankan `composer audit` dan `gitleaks` sebelum rilis, dan selalu menyiapkan HTTPS sejak fase perancangan).
