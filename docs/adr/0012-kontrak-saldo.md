# ADR-0012: Kontrak saldo antar milestone

- Status: Diterima
- Tanggal: 2026-12-18

## Konteks
M3 (mushaf), M4 (otak aturan, ditulis Diodo), dan M6 (penjaga blokir) dikerjakan bersamaan, tetapi saling butuh
saldo, penanda, dan jeda darurat. Bila menunggu M4 selesai, dua lainnya berhenti.

## Keputusan
- Antarmuka (`PencatatSaldo`, `SumberSaldo`, `SumberPenanda`, `JedaDarurat`) dan tipe pendukungnya
  (`IdUnit`, `ModeBaca`, `Saldo`, `Momen`, `Jam`, `HasilUnit`) ditulis lebih dulu di `shared/.../domain/saldo`, tanpa logika aturan.
  Analogi: bentuk colokan ditetapkan dulu; alat dan stopkontak dibuat terpisah.
- Pemanggil dan pengisi:
  - `PencatatSaldo.catatUnitSelesai`: dipanggil M3; diisi M4.
  - `PencatatSaldo.catatPemakaian`, `JedaDarurat`: dipanggil M6; diisi M4.
  - `SumberSaldo`: dibaca M6 dan layar; diisi M4.
  - `SumberPenanda`: dibaca M3; diisi M4.
  - `Jam`: diisi Android (M2/M6); test memakai jam palsu.
- `Momen` membawa dua jam: jam dinding untuk tampilan dan pergantian hari (BR-02, BR-05, BR-08),
  jam monotonik untuk durasi (BR-12, ADR-0006). Pemanggil tidak perlu tahu jam mana yang dipakai aturan.
- `SaldoDiMemori` (`shared/.../data/sementara`) mengisi semua antarmuka tanpa aturan main, agar M3/M6 bisa jalan
  dan dites. Dihapus setelah implementasi M4 masuk (sudah dihapus: `BukuKasSaldo` dipasang di `TilawaApplication`, 2026-12-18).
- Mengubah kontrak = PR + persetujuan Diodo; sesi paralel mengusulkannya lewat pesan `UBAH-KONTRAK`.

## Alternatif yang ditimbang
- Menunggu M4 selesai dulu: memblokir M3 dan M6 berminggu-minggu.
- Tiap sesi membuat tiruan sendiri: bentuknya pasti berbeda, sambungannya rusak saat digabung.

## Akibat
- Tiga sesi bisa jalan bersamaan; ketidakcocokan terlihat saat kompilasi, bukan saat digabung.
- Kontrak dapat meleset dari kebutuhan nyata; perubahannya lewat jalur di atas.
- Pertanyaan aturan yang muncul saat merancang dicatat di `docs/FINDINGS.md` (F-001..F-003), bukan ditebak.
