# CLAUDE.md

Panduan untuk Claude Code (dan manusia) yang bekerja di repo ini. Baca sampai habis sebelum mengubah apa pun.

## Proyek
TilawaTime: aplikasi Android yang mengunci aplikasi distraksi sampai pengguna membaca Al-Qur'an.
Setiap bagian mushaf (sepertiga halaman) yang terverifikasi lewat suara memberi menit waktu layar. Semua berjalan di HP,
tanpa server, tanpa akun. Pemilik dan satu-satunya developer: Diodo (`@diodoarrahman`).

## Sumber kebenaran (urutkan bila bertentangan)
1. Permintaan Diodo di sesi saat ini.
2. `CLAUDE.local.md` (privat, tidak ada di git): keputusan bisnis, hukum, metrik, jadwal. Bila ada, baca.
3. `docs/SPEC.md`: aturan main bernomor (BR-xx) dan larangan (L-xx). Perilaku aplikasi harus sesuai ini.
4. `docs/adr/`: alasan keputusan teknis. Mengubah keputusan = tulis ADR baru, bukan diam-diam.
5. Kode.
Bila kode dan SPEC berbeda, jangan tebak mana yang benar: catat di `docs/FINDINGS.md` dan tanya Diodo.

## Peta repo
- `shared/` otak aturan + data (Kotlin Multiplatform). Tidak boleh bergantung ke UI atau API Android.
- `composeApp/` semua layar (Compose Multiplatform). Boleh memakai `shared`.
- `androidApp/` pintu masuk Android + bagian khusus Android: penjaga blokir, layanan latar, perekam suara.
- `tools/asr-test/` skrip Python uji mini model pengenal bacaan (bukan bagian aplikasi).
- `docs/` SPEC, ADR, FINDINGS, WORKFLOW, GLOSSARY, PROJECT_GRAPH (otomatis).
- `scripts/` alat bantu repo (mis. pembuat PROJECT_GRAPH).
Arah ketergantungan: `androidApp -> composeApp -> shared`. Tidak pernah sebaliknya.

## Perintah
```bash
./gradlew check                       # lint (ktlint + detekt) + semua test. Wajib lulus sebelum PR.
./gradlew :androidApp:assembleDebug   # bangun APK debug
./gradlew ktlintFormat                # rapikan gaya kode otomatis
./gradlew :shared:koverHtmlReport     # laporan cakupan test otak aturan
python3 scripts/project_graph.py      # perbarui docs/PROJECT_GRAPH.md setelah mengubah modul
cd tools/asr-test && python -m pytest # test skrip uji mini
```
Butuh JDK 17 atau lebih baru dan Android SDK (lewat Android Studio atau `ANDROID_HOME`).

## Pembagian kerja (PENTING)
Diodo sengaja menulis sendiri dua bagian supaya repo ini benar-benar hasil belajarnya:
- **Otak aturan** (`shared/.../domain`, milestone M4): perhitungan saldo, unit, streak, jeda darurat.
- **Verifikasi bacaan** (milestone M5): pencocokan suara dengan ayat.
Di dua bagian itu peran Claude = **mentor**: jelaskan konsep, beri petunjuk, review, tulis test bila diminta.
Jangan menulis implementasinya kecuali Diodo meminta secara eksplisit di sesi itu.
Bagian lain (fondasi, CI, UI rutin, penjaga blokir, data mushaf) boleh dikerjakan Claude.

## Aturan kode
- Kotlin gaya resmi, ktlint + detekt mode ketat. Jangan melonggarkan aturan lint/CI agar lulus.
- Angka aturan main tidak boleh "angka ajaib": beri nama konstanta dan rujuk BR-nya, mis. `MAKS_SALDO_MENIT // BR-03`.
- Waktu: pakai `elapsedRealtime`/jam monotonik untuk menghitung durasi, bukan jam dinding (anti ubah jam, BR-12).
- Saldo menit dicatat sebagai buku kas append-only (ADR-0006). Jangan menyimpan saldo sebagai satu angka yang ditimpa.
- Room: setiap perubahan skema wajib punya test migrasi. `fallbackToDestructiveMigration` dilarang (L-06).
- Dilarang: AccessibilityService, `QUERY_ALL_PACKAGES`, menyimpan suara ke file, jaringan selain Aptabase/Sentry (L-03..L-05).
- Teks Al-Qur'an hanya dari data sumber yang dibundel; tidak pernah diketik ulang, diringkas, atau dibuat oleh AI (L-07).

## Test
- Test otak aturan wajib menyebut nomor aturan di namanya, mis. `fun br03SaldoTidakMelebihi120Menit()` (camelCase: ktlint dan detekt menolak garis bawah).
- Cakupan `shared` minimal 80% (dicek Kover di CI mulai M4).
- Test ditulis dulu (test-first) untuk bug: reproduksi gagal -> perbaiki -> hijau.

## Alur kerja Git (ringkas, detail di docs/WORKFLOW.md)
- Trunk-based: cabang pendek dari `main` (`feat/...`, `fix/...`, `chore/...`, `docs/...`), umur jam sampai 1-2 hari.
- Conventional commits berbahasa Indonesia: `feat(shared): hitung saldo per unit (BR-01)`.
- Satu PR = satu tujuan. Isi PR mengikuti `.github/pull_request_template.md`.
- CI wajib hijau. **Hanya Diodo yang merge.** Claude tidak pernah push langsung ke `main`.

## Pagar
- Jangan menghapus file, cabang, atau data tanpa izin Diodo.
- Jangan mencetak atau meng-commit rahasia (keystore, token, DSN). `CLAUDE.local.md` tidak boleh di-commit.
- Keputusan produk (aturan main, teks ke pengguna, privasi) bukan wewenang Claude: tandai `needs-human`,
  tanyakan satu per satu dengan pilihan + saran.
- Repo ini publik: jangan menulis rencana bisnis, biaya, target metrik, atau catatan hukum di file yang di-commit.

## Bahasa & gaya komunikasi
- Bahasa Indonesia untuk dokumen, commit, PR, dan percakapan. Nama di kode boleh Indonesia atau Inggris, konsisten per modul.
- Diodo sedang belajar: jelaskan istilah teknis dengan bahasa awam + analogi singkat. Daftar istilah: `docs/GLOSSARY.md`.
- Langsung ke hasil, tanpa narasi langkah.
