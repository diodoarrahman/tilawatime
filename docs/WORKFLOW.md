# Cara kerja

## Alur satu perubahan
1. Ambil `main` terbaru: `git switch main && git pull`.
2. Buat cabang pendek: `git switch -c feat/saldo-per-unit`. Awalan: `feat/`, `fix/`, `chore/`, `docs/`, `test/`, `refactor/`.
3. Kerjakan dalam langkah kecil. Commit mengikuti *conventional commits* berbahasa Indonesia:
   - `feat(shared): hitung menit per unit (BR-01)`
   - `fix(androidApp): penjaga blokir mati setelah reboot`
   - `test(shared): tambah test BR-05 baca ulang 24 jam`
4. Jalankan `./gradlew check` sebelum push.
5. Push dan buka PR ke `main`. Isi template PR.
6. CI harus hijau. Diodo membaca PR, mengecek manual 5 menit, lalu **merge (squash)**.
7. Hapus cabang setelah merge.

Cabang berumur jam sampai 1-2 hari. Pekerjaan besar dipecah jadi beberapa PR kecil yang masing-masing tetap bisa di-build.

## Gerbang otomatis (CI)
| Pemeriksaan | Apa yang dicek |
|---|---|
| Build & test | `./gradlew check` + `:androidApp:assembleDebug` |
| Lint | ktlint (gaya) + detekt (kualitas), mode ketat, 0 pelanggaran |
| Larangan manifest | Tidak ada AccessibilityService / `QUERY_ALL_PACKAGES` (SPEC L-05) |
| Graf proyek | `docs/PROJECT_GRAPH.md` sesuai modul Gradle saat ini |
| Skrip uji mini | `ruff` + `pytest` di `tools/asr-test` |
| Rahasia | gitleaks memindai kebocoran token/kunci |
| Dependensi | Dependency Review di PR (aktif saat repo publik) |

**Jangan melemahkan gerbang** (mematikan aturan, menambah `@Suppress` massal, menurunkan ambang) supaya CI hijau.
Bila sebuah aturan memang keliru, ubah lewat PR tersendiri dengan alasan.

## Temuan (FINDINGS)
Masalah yang tidak langsung diperbaiki dicatat di `docs/FINDINGS.md` dengan nomor `F-001`, `F-002`, ...:
keparahan, cara reproduksi, kriteria selesai, status (`open`, `fixed-pending-audit`, `verified`, `needs-human`).

## Batch berisiko: fixer lalu auditor
Untuk penjaga blokir, buku kas saldo, dan verifikasi bacaan:
1. **Fixer** menulis test yang gagal dulu, lalu perbaikan, satu commit per temuan.
2. **Auditor** (sesi terpisah, tidak melihat percakapan fixer) mencoba menembus: ubah jam, matikan service,
   pindah aplikasi cepat, audio berisik atau salah ayat, aplikasi kloning.
3. Temuan baru dari auditor masuk FINDINGS dan bagian "Temuan baru dari audit ulang" di PR.

## Uji manual sebelum rilis
Penjaga blokir dicek manual di minimal dua HP: Samsung dan Xiaomi/Oppo (penghemat baterai agresif).
