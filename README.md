# Bombom Bakery Management System

Aplikasi manajemen operasional internal **Bombom Bakery** berbasis Android (**Kotlin + XML**) dengan backend **Laravel REST API**, terintegrasi dengan tugas besar **PBL Aplikasi Mobile** dan **PBL Keamanan Informasi**.

## Struktur Repositori (Monorepo)

- `backend/` — Backend Laravel REST API (PHP 8.5, MySQL, Laravel Sanctum) *(akan dibuat pada fase arsitektur)*
- `android/` — Aplikasi Android (Kotlin + XML) *(akan dibuat setelah backend siap)*
- `Bombom-Bakery-Project-Documentation/` — Dokumentasi kebutuhan, aturan bisnis, dan changelog
- `stitch_bombom_bakery_management_system/` — Mockup UI/UX hasil Stitch (`code.html`, `screen.png`, `DESIGN.md`)
- `docs/` — Dokumen tambahan PBL Keamanan Informasi (DFD, STRIDE, persyaratan keamanan, lembar eksperimen, Security Case)

## Tim Pengembang (Kelompok 3 — TKJ)

- Muh Wahyu Aditya H. (`47124070`)
- Andi Sulistiani Kamil (`47124055`)
- Aisyah (`47124071`)

## Alur Branch & Tag Git (Untuk Pengembangan + Eksperimen Keamanan)

- `main` — Branch stabil
- `fitur/<nama>` — Branch pengerjaan fitur baru sebelum di-merge ke `main`
- Rollback aman tanpa menghapus riwayat commit: gunakan `git revert <commit>` (jangan force-push/menghapus sejarah karena riwayat commit menjadi bukti eksperimen Kondisi A vs Kondisi B).
