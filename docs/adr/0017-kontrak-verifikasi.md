# ADR-0017: Kontrak verifikasi bacaan (colokan antara layar, pemeriksa, dan pencocok)

- Status: Diterima (Diodo, 2026-12-18, lewat prompt M5)
- Tanggal: 2026-12-18

## Konteks
Verifikasi bacaan (M5) dipasang bertahap, sementara layar mushaf (M3) dan onboarding (M7, BR-15) sudah butuh
"alat yang menyatakan unit selesai dibaca". Sama seperti kontrak saldo (ADR-0012), bentuk colokan ditetapkan lebih dulu
supaya semua sisi bisa bekerja terpisah. Hari ini yang tersedia hanya tombol "Selesai baca" dengan waktu minimal (F-007).

## Keputusan
Paket `shared/.../verifikasi/kontrak/`:
- `PemeriksaBacaan`: `kesiapan()`, `periksa(PermintaanPeriksa): Flow<KeadaanPeriksa>`, `berhenti()`.
  Pemanggil: layar mushaf (M3/M5) dan onboarding M7 (BR-15). Pengisi: `PemeriksaSementara` (waktu minimal), lalu
  `PemeriksaSuara` (perekam + mesin ASR + pencocok, ADR-0005).
- `PermintaanPeriksa` / `AyatDiperiksa`: unit di penanda tilawah (BR-06) beserta kata-kata ayat dari data bundel
  (L-07). Basmalah tempelan di depan ayat 1 dan token tanpa huruf dibuang saat pemetaan (BR-21); kata tidak diubah.
- `KeadaanPeriksa`: dialirkan lewat `Flow`, bukan hasil sekali di akhir, supaya ayat tercentang langsung selagi pengguna
  membaca (keputusan Diodo). Memuat `ayatTerverifikasi`, `bolehSelesai`, serta `sisaTungguMs`/`totalTungguMs` yang hanya
  dipakai verifikator sementara (bilah hitung mundur).
- `Pencocok` (`fun interface`): fungsi murni yang menerima semua teks yang sudah didengar dan mengembalikan `HasilCocok`
  (ayat terverifikasi + lulus BR-04). Dipisah dari pemeriksa supaya aturan pencocokan bisa dites tanpa audio dan tanpa HP.
- `Kesiapan.TIDAK_DIDUKUNG` berarti layar menawarkan mode tanpa suara (BR-10); `BUTUH_IZIN_MIKROFON` berarti layar meminta izin.
- `MasalahPeriksa` memuat tiga kendala: `SUARA_TIDAK_TERDENGAR`, `MESIN_GAGAL`, dan `MIKROFON_TIDAK_TERSEDIA` (ditambah di PR 5: mikrofon dipakai aplikasi lain atau izin dicabut saat merekam). Layar memakai `when` yang menangani semuanya.
- Perubahan kontrak = PR + persetujuan Diodo; sesi paralel mengusulkannya lewat pesan `UBAH-KONTRAK`.

## Alternatif yang ditimbang
- Hasil sekali di akhir (`suspend fun periksa(): Hasil`): lebih sederhana, tetapi tidak bisa mencentang ayat langsung.
- Pencocok di dalam pemeriksa suara: lebih sedikit tipe, tetapi aturan pencocokan jadi sulit dites dan sulit dipelajari.

## Akibat
- Layar mushaf tidak lagi menghitung waktu minimal sendiri. `PemeriksaSementara` (dan `waktuMinimalMs`) sudah dihapus setelah pemeriksa suara terpasang; `KeadaanPeriksa.sisaTungguMs` dan `totalTungguMs` kini selalu 0 dan bisa dihapus lewat PR kontrak berikutnya setelah sesi lain tidak memakainya.
- Mengganti verifikator sementara dengan pemeriksa suara cukup di `TilawaApplication`.
- Hal khusus Android untuk layar (dialog izin, pengaturan, layar tetap menyala) lewat antarmuka `PengendaliMikrofon`; logika tahap kartu (siap, memuat, merekam, izin) ada di `KendaliPemeriksaan` agar bisa dites tanpa HP.
- Audio tidak pernah melewati kontrak ini: hanya teks hasil pengenalan (L-03, ADR-0004).
