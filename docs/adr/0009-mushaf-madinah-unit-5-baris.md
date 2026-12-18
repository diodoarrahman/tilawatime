# ADR-0009: Mushaf Madinah 15 baris, unit 5 baris

- Status: Diganti sebagian oleh ADR-0013 (sumber data letak baris, tata letak 15 baris, satuan unit 5 baris)
- Tanggal: 2026-12-16

## Keputusan
- Tata letak: Mushaf Madinah (Kompleks Raja Fahd), 604 halaman, 15 baris per halaman.
  Data letak per baris dari Quranic Universal Library (QUL); lisensi data dan font dicek sebelum dibundel.
- Satuan baca = 5 baris (1/3 halaman), bukan halaman penuh, supaya satu sesi singkat (± 2-3 menit).
- Teks yang tampil diperiksa otomatis di CI terhadap data sumber (SPEC L-07).

## Akibat
- Verifikasi dikerjakan per ayat, lalu dipetakan ke baris. Ayat yang melintasi batas unit dihitung di unit
  tempat ayat itu berakhir (detail di implementasi M3/M5).
- Mushaf Standar Indonesia bisa ditambahkan nanti sebagai tata letak kedua.
