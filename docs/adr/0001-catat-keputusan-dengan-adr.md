# ADR-0001: Catat keputusan teknis dengan ADR

- Status: Diterima
- Tanggal: 2026-12-16

## Konteks
TilawaTime dikerjakan satu orang bersama asisten AI di banyak sesi. Sesi baru tidak ingat percakapan lama,
jadi alasan di balik sebuah pilihan mudah hilang dan keputusan bisa terbalik tanpa sengaja.

## Keputusan
Setiap keputusan teknis yang sulit dibalik dicatat sebagai ADR di `docs/adr/`. Aturan perilaku aplikasi
dicatat terpisah di `docs/SPEC.md`.

## Akibat
- Sesi Claude Code baru cukup membaca `CLAUDE.md`, `SPEC.md`, dan ADR untuk paham sistem.
- Mengubah keputusan butuh ADR baru, sehingga perubahan arah selalu terlihat di riwayat.
