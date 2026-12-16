# Uji mini verifikasi bacaan (M0)

Sebelum membangun aplikasi, kita uji dulu: **apakah model AI kecil di HP bisa membedakan bacaan
yang benar dari yang salah?** Skrip di folder ini menjalankan tiga model kandidat pada rekaman suara
Diodo dan teman-teman, lalu memberi nilai lulus/tidak sesuai syarat di ADR-0005.

Folder ini **bukan** bagian aplikasi. Rekaman, model, dan hasil tidak pernah di-commit (sudah di `.gitignore`).

## Cara kerjanya (versi awam)
1. Model mendengar rekaman satu ayat lalu menuliskan huruf yang didengarnya (tanpa harakat).
2. Tulisan itu dibandingkan dengan teks ayat yang seharusnya dibaca. Hasilnya angka kemiripan 0 sampai 1.
3. Bila kemiripan >= **ambang**, bacaan diterima. Skrip mencoba banyak ambang dan memilih yang terbaik.
4. Setiap bacaan benar juga diuji melawan **ayat tetangganya**. Ini meniru orang yang membaca ayat lain;
   hasilnya harus ditolak.

Dua angka utama:
- **Diterima-benar**: dari bacaan yang benar, berapa persen diterima. Target >= 90%.
- **Lolos-salah**: dari bacaan salah atau ayat lain, berapa persen ikut diterima. Target <= 10%.

## Model yang diuji
| Nama | Sumber | Ukuran | Lisensi | Peran |
|---|---|---|---|---|
| `quran-asr-small` | `Abdou/quran-asr-small` | ±36 MB | MIT | calon utama |
| `quran-asr-tiny` | `Abdou/quran-asr-tiny` | ±19 MB | MIT | cadangan HP lemah |
| `tilawi` | `muhdur/tilawi-fastconformer-quran` | ±88 MB | CC-BY-4.0 | pembanding |

## Langkah
Butuh Python 3.12+ dan [ffmpeg](https://ffmpeg.org/download.html). Di Windows, jalankan perintah ini di PowerShell
dan ganti `source .venv/bin/activate` dengan `.venv\Scripts\activate`.

```bash
cd tools/asr-test
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt

python download_quran_text.py   # teks rujukan (Tanzil) -> data/quran-simple-clean.txt
python download_models.py       # tiga model -> models/ (±150 MB, sekali saja)

# Taruh rekaman di data/raw/P1/, data/raw/P2/, ... (lihat PANDUAN_REKAM.md)
python prepare_audio.py         # ubah ke WAV 16 kHz -> data/wav/
python run_eval.py              # nilai semua model -> results/<waktu>/report.md
```

Coba dulu dengan rekamanmu sendiri (P1) sebelum mengumpulkan dari teman, supaya masalah teknis ketahuan lebih awal.

### Dataset publik (opsional, kelompok uji terpisah)

```bash
pip install -r requirements-dataset.txt
hf download RetaSy/quranic_audio_dataset --repo-type dataset --local-dir data/retasy  # ±1,3 GB
python prepare_retasy.py
python run_eval.py --data data/retasy_wav
```

Lisensinya tidak dicantumkan, jadi hanya untuk uji di laptop. Tidak ada penutur Indonesia,
sehingga hasilnya tidak menggantikan rekaman kita dan jangan digabung dengannya.

## Membaca hasil
- `report.md`: per model, LULUS/TIDAK LULUS, ambang terbaik, persentase per jenis rekaman, dan waktu per ayat.
  Ada dua cara menilai: **kemiripan huruf** dan **kemiripan kata**. Pilih yang lebih baik untuk M5.
- `trials.csv`: satu baris per percobaan, termasuk teks yang didengar model. Buka di spreadsheet untuk
  mencari tahu kenapa sebuah bacaan ditolak/lolos.

Hal yang perlu diperhatikan:
- Jenis `salah` dengan **satu kata dilewati** di ayat panjang kemungkinan besar tetap lolos dengan cara penilaian
  per ayat ini. Itu wajar: deteksi kata per kata adalah pekerjaan M5. Catat angkanya sebagai bahan.
- **Waktu** diukur di laptop. HP kelas menengah bawah biasanya 2-5x lebih lambat. Bila median di laptop sudah
  > 0,5 detik per ayat, model itu berisiko gagal syarat < 2 detik di HP. Pengukuran di HP sungguhan dilakukan
  di awal M5 dengan aplikasi uji kecil.

## Setelah selesai
1. Tulis ADR baru: model terpilih, ambang, dan cara menilai (huruf/kata), dengan angka dari `report.md`.
2. Perbarui BR-04 di `docs/SPEC.md` bila ambang 80% perlu diubah.
3. Hapus `data/raw/` dan `data/wav/` (privasi penutur).

## Test skrip
```bash
pip install -r requirements-dev.txt
python -m pytest
ruff check . && ruff format --check .
```
Test memakai model palsu, jadi tidak butuh internet atau rekaman.
