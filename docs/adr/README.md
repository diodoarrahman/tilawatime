# ADR (Architecture Decision Record)

ADR = catatan singkat satu keputusan teknis: **apa** yang dipilih, **kenapa**, dan **apa akibatnya**.
Analoginya seperti notulen rapat: enam bulan lagi kamu (atau Claude) bisa tahu alasan sebuah pilihan
tanpa harus mengingat percakapannya.

Aturan:
- Satu keputusan satu file, bernomor urut: `NNNN-judul-pendek.md`. Salin `0000-template.md`.
- ADR yang sudah diterima tidak diedit isinya. Bila keputusan berubah, tulis ADR baru dan ubah status
  yang lama menjadi `Digantikan oleh ADR-NNNN`.

| No. | Keputusan | Status |
|---|---|---|
| [0001](0001-catat-keputusan-dengan-adr.md) | Catat keputusan teknis dengan ADR | Diterima |
| [0002](0002-kotlin-multiplatform-compose.md) | Kotlin Multiplatform + Compose Multiplatform | Diterima |
| [0003](0003-blokir-usage-access-overlay.md) | Blokir pakai Usage Access + overlay, bukan AccessibilityService | Diterima |
| [0004](0004-semua-di-perangkat.md) | Semua berjalan di perangkat, suara tidak keluar HP | Diterima |
| [0005](0005-verifikasi-bacaan-modul-colokan.md) | Verifikasi bacaan: model CTC kecil lewat sherpa-onnx, modul colokan | Diterima (model final menunggu uji mini) |
| [0006](0006-buku-kas-saldo-append-only.md) | Saldo sebagai buku kas append-only + jam monotonik | Diterima |
| [0007](0007-room-dan-migrasi.md) | Room sebagai database lokal, migrasi wajib diuji | Diterima |
| [0008](0008-analitik-opt-in.md) | Analitik Aptabase + crash Sentry, keduanya opt-in | Diterima |
| [0009](0009-mushaf-madinah-unit-5-baris.md) | Mushaf Madinah 15 baris, unit 5 baris | Diganti sebagian oleh ADR-0013 |
| [0010](0010-struktur-modul-agp9.md) | Struktur modul untuk AGP 9 | Diterima |
| [0011](0011-navigasi-dan-di-manual.md) | Navigasi bertipe, DI manual, dan Room 3 | Diterima |
| [0012](0012-kontrak-saldo.md) | Kontrak saldo antar milestone | Diterima |
| [0013](0013-data-dan-tampilan-mushaf.md) | Data dan tampilan mushaf: teks Tanzil, font Amiri Quran, baris disusun app | Diterima (unit menunggu BR-01) |
| [0016](0016-penyimpanan-pengaturan.md) | Penyimpanan pengaturan pengguna di Room (satu baris bertipe) | Diterima |
