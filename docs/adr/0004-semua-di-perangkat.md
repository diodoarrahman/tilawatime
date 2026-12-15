# ADR-0004: Semua berjalan di perangkat, suara tidak keluar HP

- Status: Diterima
- Tanggal: 2026-12-16

## Konteks
Suara orang membaca Al-Qur'an adalah data pribadi. Server juga berarti biaya bulanan dan kewajiban keamanan tambahan.

## Keputusan
v1 tidak punya server dan tidak punya akun. Data Al-Qur'an, model AI, dan seluruh data pengguna ada di HP.
Suara hanya ada di memori selama dikenali, lalu dibuang. Jaringan hanya dipakai untuk analitik anonim dan
laporan crash yang disetujui pengguna (ADR-0008).

## Akibat
- Aplikasi berfungsi penuh tanpa internet.
- Ukuran APK bertambah karena model AI dan data mushaf dibundel.
- Ganti HP atau uninstall = progres hilang. Cadangan progres (dengan akun) direncanakan setelah v1.
