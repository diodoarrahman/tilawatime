# Temuan

Daftar masalah yang ditemukan tetapi belum (atau sedang) diperbaiki. Format dan status: lihat `docs/WORKFLOW.md`.

| ID | Judul | Keparahan | Status |
|---|---|---|---|
| F-001 | BR-08 tidak menyebut lama jeda darurat berlaku | sedang | fixed-pending-audit |
| F-002 | BR-05 (24 jam) vs BR-12 (jam monotonik) melintasi restart HP | sedang | fixed-pending-audit |
| F-003 | Halaman 1-2 mushaf Madinah tidak 15 baris penuh | sedang | needs-human |

## F-001: BR-08 tidak menyebut lama jeda darurat berlaku
- Keparahan: sedang
- Status: needs-human
- Aturan terkait: BR-08
- Keputusan Diodo 2026-12-18: opsi A, jeda berlaku 5 menit lalu terkunci lagi. Konstanta `LAMA_JEDA_DARURAT_DETIK` dibaca M4 dan M6.
- Reproduksi: hitung mundur selesai, jeda aktif. Berapa lama aplikasi terbuka? Sekali buka, 5 menit, atau sampai ditutup?
- Kriteria selesai: SPEC menyebut durasi jeda; `JedaDarurat` M4 dan M6 memakainya, dengan test.

## F-002: BR-05 (24 jam) vs BR-12 (jam monotonik) melintasi restart HP
- Keparahan: sedang
- Status: needs-human
- Aturan terkait: BR-05, BR-12, ADR-0006
- Keputusan Diodo 2026-12-18: opsi A. Jam dinding hanya dipakai bila restart terdeteksi (monotonik sekarang < monotonik bacaan sebelumnya). Restart yang tak terdeteksi (uptime baru sudah melewati uptime lama) hanya membuat selisih terlihat lebih kecil, jadi condong menolak, tidak pernah memberi menit ekstra. Selisih dinding negatif dianggap belum 24 jam.
- Reproduksi: unit selesai pukul 08.00, HP restart, `elapsedRealtime` kembali ke 0. Jarak 24 jam setelah restart
  hanya bisa diukur dengan jam dinding, yang bisa diubah pengguna.
- Kriteria selesai: SPEC menetapkan aturan (mis. jam dinding hanya untuk BR-05 melintasi restart); test BR05 mencakupnya.

## F-003: Halaman 1-2 mushaf Madinah tidak 15 baris penuh
- Keparahan: sedang
- Status: needs-human
- Aturan terkait: BR-01, ADR-0009
- Reproduksi: Al-Fatihah (hal. 1) dan awal Al-Baqarah (hal. 2) memuat kurang dari 15 baris, jadi
  "1 unit = 5 baris = 1/3 halaman" tidak pas di dua halaman itu.
- Kriteria selesai: SPEC/ADR menetapkan pembagian unit untuk hal. 1-2; data M3 dan `IdUnit` mengikutinya.

<!--
Salin blok ini untuk temuan baru:

## F-001: Judul singkat
- Keparahan: kritis | tinggi | sedang | rendah
- Status: open
- Aturan terkait: BR-xx / L-xx
- Reproduksi: langkah 1, 2, 3
- Kriteria selesai: test X lulus, perilaku Y terlihat
-->
