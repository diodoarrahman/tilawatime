# ADR-0007: Room sebagai database lokal, migrasi wajib diuji

- Status: Diterima
- Tanggal: 2026-12-16

## Konteks
Semua data pengguna hanya ada di HP (ADR-0004). Bila pembaruan aplikasi merusak database, data tidak bisa dipulihkan.

## Keputusan
Pakai **Room** (SQLite resmi Android, mendukung Kotlin Multiplatform). Setiap perubahan skema:
naikkan versi, tulis `Migration`, simpan skema JSON di repo, dan tulis test migrasi.
`fallbackToDestructiveMigration` dilarang (SPEC L-06).

## Alternatif yang ditimbang
- **Isar** (dipakai rancangan lama): ditinggalkan pembuatnya.
- **SQLDelight**: bagus, tetapi Room lebih umum dan resmi.

## Akibat
- Sedikit kerja tambahan tiap perubahan skema, ditukar dengan jaminan data pengguna aman saat update.
