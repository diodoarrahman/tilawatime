# TilawaTime

**Baca dulu, baru main.** Aplikasi Android yang mengunci aplikasi distraksi (media sosial, game) sampai kamu
membaca Al-Qur'an. Setiap bagian mushaf (sepertiga halaman) yang terverifikasi lewat suara memberi menit waktu layar.

> Status: **M0, persiapan.** Fondasi repo dan uji mini model pengenal bacaan. Belum ada aplikasi yang bisa dipakai.

## Prinsip
- **Semua di HP.** Tanpa server, tanpa akun. Suara tidak pernah disimpan atau dikirim keluar HP.
- **Verifikasi, bukan penilaian tajwid.** Aplikasi hanya memastikan ayat yang diminta benar-benar dibaca.
- **Teks Al-Qur'an dari sumber terpercaya**, diperiksa otomatis, tidak pernah diketik ulang.
- **Lembut, bukan menghukum.** Jeda darurat selalu ada; telepon dan SMS tidak pernah diblokir.

## Teknologi
Kotlin Multiplatform + Compose Multiplatform · Room · Koin · Coroutines · sherpa-onnx (AI di HP) ·
UsageStatsManager + overlay untuk penjaga blokir. Alasan tiap pilihan ada di [`docs/adr/`](docs/adr/).

## Struktur
```
shared/         otak aturan + data (Kotlin Multiplatform)
composeApp/     semua layar (Compose Multiplatform)
androidApp/     pintu masuk Android, penjaga blokir, layanan latar
tools/asr-test/ uji mini model pengenal bacaan (Python)
docs/           SPEC (aturan main), ADR (keputusan), alur kerja, kamus istilah
```

## Menjalankan
Butuh JDK 17+ dan Android SDK (cara termudah: pasang Android Studio sekali untuk SDK dan emulator).
```bash
./gradlew check                       # lint + test
./gradlew :androidApp:assembleDebug   # APK debug di androidApp/build/outputs/apk/debug/
./gradlew :androidApp:installDebug    # pasang ke HP/emulator yang tersambung
```
Pengembangan sehari-hari bisa di VS Code (ekstensi yang disarankan ada di `.vscode/extensions.json`);
emulator dan debugger tetap paling nyaman lewat Android Studio.

## Dokumen
- [`docs/SPEC.md`](docs/SPEC.md): aturan main bernomor (BR-xx) dan larangan (L-xx).
- [`docs/adr/`](docs/adr/): catatan keputusan teknis.
- [`docs/WORKFLOW.md`](docs/WORKFLOW.md): alur cabang, PR, CI.
- [`docs/GLOSSARY.md`](docs/GLOSSARY.md): kamus istilah teknis dengan bahasa sehari-hari.
- [`CLAUDE.md`](CLAUDE.md): panduan untuk asisten AI yang bekerja di repo ini.

## Cara saya membangun ini
Saya (Diodo) membangun TilawaTime sambil belajar, dibantu asisten AI (Claude). Pembagiannya:
- **Saya tulis sendiri** otak aturan (perhitungan saldo, unit, streak) dan verifikasi bacaan, dengan AI sebagai
  mentor dan peninjau.
- **AI membantu** fondasi repo, CI, dokumentasi, dan bagian yang rutin. Semua perubahan lewat PR yang saya baca
  dan merge sendiri.
Riwayat commit dan PR menunjukkan bagian mana yang ditulis siapa.

## Lisensi
Belum ditentukan.
