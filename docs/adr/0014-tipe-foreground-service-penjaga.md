# ADR-0014: Penjaga blokir memakai foreground service tipe `specialUse`

- Status: Diterima (Diodo, 2026-12-18); risiko penolakan Play diterima, video demo disiapkan sebelum M9
- Tanggal: 2026-12-18

## Konteks
Penjaga harus mengecek aplikasi di depan tiap ±1 detik (ADR-0003), jadi butuh layanan latar yang tidak dimatikan
sistem. Sejak Android 14, setiap foreground service wajib punya tipe, dan Google Play meminta deklarasi tipe itu
di Play Console. targetSdk proyek 36.

Tipe yang ditimbang:
- `dataSync`: salah arti (kita tidak menyinkronkan data) dan sejak Android 15 dibatasi 6 jam per 24 jam lalu
  dimatikan sistem. Tidak cocok untuk layanan yang harus hidup terus.
- `systemExempted`: hanya untuk kategori tertentu (mis. VPN, alat kendali perangkat). Kita tidak masuk.
- `health`, `location`, `camera`, `microphone`, `mediaPlayback`, dll.: tidak relevan. (Mikrofon dipakai M5 untuk
  verifikasi bacaan, tetapi hanya saat layar membaca terbuka, bukan oleh penjaga.)
- `specialUse`: tipe "lainnya" untuk kasus yang tidak punya tipe sendiri. Tanpa batas waktu, dan tidak termasuk
  tipe yang dilarang dimulai dari penerima `BOOT_COMPLETED` di Android 15.

## Keputusan
Memakai `foregroundServiceType="specialUse"` dengan `<property android:name="android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE">`
berisi `app_blocker_usage_monitor`, izin `FOREGROUND_SERVICE` dan `FOREGROUND_SERVICE_SPECIAL_USE`.
Layanan dinyalakan ulang dari `PenerimaBoot` (BOOT_COMPLETED dan MY_PACKAGE_REPLACED).

## Akibat
- **Konsekuensi kebijakan Play (PERLU-DIODO):** `specialUse` wajib dideklarasikan di Play Console (formulir
  "Foreground service permissions"): penjelasan penggunaan dan video demo. Risiko ditolak ada; alasannya harus jelas
  ("aplikasi pengunci aplikasi berbasis izin Usage Access yang sengaja dipilih pengguna"). Rencana cadangan bila ditolak:
  belum ada tipe lain yang cocok, jadi perlu keputusan produk saat itu.
- Notifikasi tetap wajib selama layanan hidup (teks: draf, PERLU-DIODO).
- Penghemat baterai merek tertentu (Xiaomi, Oppo, Vivo) tetap bisa membunuh layanan; onboarding M7 memandu pengguna,
  dan pengawas berkala + `onDestroy` memunculkan "Perlindungan nonaktif" (BR-14).
- Sesi pemakaian yang terbuka tidak disimpan ke disk; saat boot mesin penjaga lahir baru, jadi tidak ada sesi
  "menggantung" (ADR-0006). Paling banyak 5 detik pemakaian terakhir tidak tercatat.
- Hasil riset 2026-12-18 (halaman resmi dibaca langsung):
  - Android 15 melarang memulai dari penerima BOOT_COMPLETED hanya untuk: camera, dataSync, mediaPlayback, mediaProjection,
    phoneCall (target Android 15+) dan microphone (target Android 14+). `specialUse` TIDAK ada di daftar itu, dan halaman itu tidak
    menyebut batas waktu untuk `specialUse` (batas 6 jam/24 jam hanya tertulis untuk mediaProcessing).
  - Belum terbaca: bagian "Restrictions on BOOT_COMPLETED broadcast receivers" di halaman perilaku Android 15 (kemungkinan aturan umum).
    Uji nyata di HP Android 15+ setelah restart tetap wajib.
  - Play Console: semua tipe wajib deklarasi (deskripsi fungsi, dampak bila ditunda/terhenti, tautan video demo) dan "semua tipe
    ditinjau". Halaman Play tidak punya baris khusus `specialUse`; hanya disebut untuk "kasus terbatas". Artinya penolakan mungkin.
  - Halaman Play itu tidak menyebut SYSTEM_ALERT_WINDOW atau aplikasi pemblokir (ADR-0015); kebijakan izin sensitif belum dibaca.
