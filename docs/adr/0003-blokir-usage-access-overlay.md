# ADR-0003: Blokir pakai Usage Access + overlay, bukan AccessibilityService

- Status: Diterima
- Tanggal: 2026-12-16

## Konteks
Untuk tahu aplikasi apa yang sedang terbuka, Android menyediakan dua jalan: AccessibilityService
(ditujukan untuk membantu pengguna disabilitas) dan Usage Access (`PACKAGE_USAGE_STATS`).
Google Play membatasi ketat AccessibilityService untuk aplikasi yang bukan alat bantu disabilitas:
wajib deklarasi, video demo, dan sering ditolak.

## Keputusan
Penjaga blokir memakai `UsageStatsManager` (izin Usage Access) yang dicek berkala oleh Foreground Service,
dan menampilkan layar pencegat lewat overlay (`SYSTEM_ALERT_WINDOW`) atau Activity penuh.
Daftar aplikasi diambil dari aplikasi yang punya ikon peluncur (query intent `LAUNCHER`), tanpa `QUERY_ALL_PACKAGES`.

## Alternatif yang ditimbang
- **AccessibilityService**: deteksi instan, tetapi risiko ditolak Play Store tinggi. Kode lama berbasis ini ditinggalkan.
- **Device Admin / anti-uninstall**: dilarang kebijakan Play untuk aplikasi non-kontrol-orang-tua (lihat SPEC L-08).

## Akibat
- Deteksi aplikasi terlambat sekitar 1 detik. Diterima.
- Beberapa merek HP (Xiaomi, Oppo, Vivo) mematikan layanan latar; onboarding harus memandu mematikan penghemat baterai.
- Foreground Service wajib dideklarasikan dengan tipe yang sesuai di Play Console.
