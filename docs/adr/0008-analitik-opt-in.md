# ADR-0008: Analitik Aptabase + laporan crash Sentry, keduanya opt-in

- Status: Diterima
- Tanggal: 2026-12-16

## Keputusan
- **Aptabase** untuk kejadian anonim (mis. "unit selesai"), tanpa ID perangkat.
- **Sentry** untuk laporan crash tanpa data pribadi.
- Keduanya mati sampai pengguna setuju (BR-19) dan bisa dicabut kapan saja (BR-18).
- Kunci/DSN tidak di-commit; dibaca dari `local.properties` / rahasia CI.

## Akibat
- Data penggunaan lebih sedikit daripada analitik penuh, ditukar dengan kepercayaan pengguna dan kepatuhan UU PDP.
- Formulir Data Safety di Play Console harus mencerminkan dua layanan ini.
