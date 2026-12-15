# ADR-0005: Verifikasi bacaan dengan model CTC kecil lewat sherpa-onnx, sebagai modul colokan

- Status: Diterima (pilihan model final menunggu hasil uji mini M0)
- Tanggal: 2026-12-16

## Konteks
Aplikasi perlu memastikan pengguna benar-benar membaca ayat yang diminta, bukan menilai tajwid.
Tugas ini lebih sempit dari "mengubah suara jadi teks bebas": kita sudah tahu teks yang seharusnya dibaca,
jadi cukup mengukur seberapa cocok suara dengan teks itu.

## Keputusan
- Mesin: **sherpa-onnx** (menjalankan model ONNX di HP, punya API Kotlin/Android).
- Calon model (lisensi bebas dipakai di aplikasi yang menerima donasi):

| Model | Ukuran | Lisensi | Peran |
|---|---|---|---|
| `Abdou/quran-asr-small` (Conformer-CTC 33 jt parameter) | ±36 MB int8 | MIT | calon utama |
| `Abdou/quran-asr-tiny` (Conformer-CTC 16 jt parameter) | ±19 MB int8 | MIT | cadangan untuk HP lemah |
| Tilawi FastConformer | ±88-125 MB | CC-BY-4.0 | pembanding |

- Model berlisensi nirlaba (*non-commercial*) tidak dipakai.
- Verifikator berada di balik satu antarmuka (colokan), mis. `RecitationVerifier`, sehingga model bisa diganti
  tanpa mengubah layar atau otak aturan.
- File model dicek checksum setiap dimuat.

## Uji mini (gerbang sebelum membangun aplikasi)
Rekam Diodo + 3-5 teman (termasuk bacaan salah ayat), jalankan di laptop dengan `tools/asr-test/`. Lulus bila:
- bacaan benar diterima >= 90%,
- bacaan salah/ayat lain lolos <= 10%,
- hasil keluar < 2 detik per ayat di HP kelas menengah bawah.

## Akibat
- Model + data dibundel di APK (+20 sampai 80 MB tergantung model).
- Ambang "ayat terverifikasi" dan BR-04 ditetapkan dari hasil uji mini, lalu dicatat di ADR baru.
