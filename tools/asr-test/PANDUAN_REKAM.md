# Panduan merekam suara untuk uji mini TilawaTime

Terima kasih sudah membantu! Rekamanmu dipakai untuk menguji apakah aplikasi bisa mengenali
bacaan Al-Qur'an dengan benar, **dan** menolak bacaan yang salah. Waktu yang dibutuhkan sekitar 20-25 menit.

## Privasi (baca dulu)
- Rekaman hanya dipakai untuk uji ini, di laptop Diodo. **Tidak diunggah ke internet, tidak masuk GitHub,
  dan dihapus setelah uji selesai** (paling lambat 30 hari).
- Namamu tidak dicatat. Kamu hanya diberi kode, misalnya `P3`.
- Kamu boleh berhenti kapan saja dan minta rekamanmu dihapus.

## Yang dibutuhkan
- HP biasa (pakai aplikasi perekam bawaan, atau voice note WhatsApp yang dikirim ke Diodo).
- Tempat tenang untuk sebagian besar rekaman, dan satu tempat agak ramai (lihat bagian "berisik").

## Cara merekam
1. Pegang HP seperti saat membaca mushaf di HP (sekitar 30 cm dari mulut). Jangan terlalu dekat.
2. **Satu file = satu ayat.** Mulai rekam, tunggu 1 detik, baca ayatnya, tunggu 1 detik, berhenti.
3. Baca dengan tempo dan suara biasa, seperti tilawah harianmu. Tidak perlu dilagukan.
4. Tidak perlu membaca ta'awudz atau basmalah sebelum ayat (kecuali Al-Fatihah ayat 1, yang memang basmalah).
   Kalau terbaca, tidak apa-apa.

## Daftar rekaman

### A. Bacaan benar, tempat tenang (21 file)
| Surah | Ayat | Nama file |
|---|---|---|
| Al-Fatihah (1) | 1 sampai 7 | `001_001_benar` ... `001_007_benar` |
| Al-Baqarah (2) | 1 sampai 5 | `002_001_benar` ... `002_005_benar` |
| Al-Baqarah (2) | 255 (Ayat Kursi) | `002_255_benar` |
| Al-Mulk (67) | 1 sampai 5 | `067_001_benar` ... `067_005_benar` |
| Al-'Asr (103) | 1 sampai 3 | `103_001_benar` ... `103_003_benar` |

### B. Bacaan benar, ada suara latar (5 file)
Rekam di tempat yang agak ramai: ada kipas, TV, obrolan, atau jalan raya di kejauhan.
`001_002_berisik`, `002_002_berisik`, `067_001_berisik`, `067_002_berisik`, `103_002_berisik`

### C. Bacaan benar, tempo cepat (3 file)
Baca lebih cepat dari biasanya (seperti murajaah cepat), tetapi tetap lengkap.
`001_005_cepat`, `002_003_cepat`, `067_003_cepat`

### D. Bacaan yang sengaja salah (6 file)
Ini penting: aplikasi harus **menolak** bacaan ini. Nama file memakai ayat yang **seharusnya** dibaca.
| Nama file | Yang dilakukan |
|---|---|
| `001_004_salah` | Baca Al-Fatihah ayat 4, tapi **lewati satu kata** di tengah |
| `002_004_salah` | Baca Al-Baqarah ayat 4, tapi **berhenti di tengah ayat** |
| `002_255_salah` | Baca Ayat Kursi, tapi **berhenti setelah sepertiganya** |
| `067_004_salah` | Baca Al-Mulk ayat 4, tapi **ganti satu kata** dengan kata lain |
| `067_005_salah` | **Baca ayat lain** (mis. Al-Mulk ayat 10) padahal yang diminta ayat 5 |
| `103_003_salah` | Baca **hanya separuh awal** Al-'Asr ayat 3 |

Total: 35 file.

## Penamaan file
Format: `SSS_AAA_jenis`, dengan `SSS` = nomor surah 3 digit, `AAA` = nomor ayat 3 digit,
`jenis` = `benar`, `berisik`, `cepat`, atau `salah`. Contoh: `002_255_benar.m4a`.

Kalau aplikasi perekammu tidak bisa memberi nama file, **tidak apa-apa**: rekam berurutan sesuai daftar di atas
dan kirim dengan urutan yang sama. Diodo yang akan mengganti namanya.
Kalau ada ayat yang perlu diulang, beri akhiran nomor: `002_255_benar_2`.

## Mengirim
Kirim semua file ke Diodo (Google Drive pribadi atau langsung). Format apa pun boleh (m4a, mp3, ogg, opus, wav).

---

## Untuk Diodo: setelah rekaman terkumpul
1. Taruh di `tools/asr-test/data/raw/P1/`, `.../P2/`, dst. (satu folder per penutur, pakai kode, bukan nama).
2. Catat di catatan pribadimu siapa P1, P2, dst. dan tanggal persetujuannya. **Jangan** di repo.
3. Ikuti langkah di `tools/asr-test/README.md`.
4. Setelah keputusan model diambil, hapus folder `data/raw` dan `data/wav`, lalu kabari teman-teman.
