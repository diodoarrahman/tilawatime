# ADR-0016: Penyimpanan pengaturan pengguna di Room (satu baris bertipe)

- Status: Diterima (Diodo, 2026-12-18, lewat prompt M7)
- Tanggal: 2026-12-18

## Konteks
M7 menambah pengaturan yang harus tahan lama: menit per bagian (BR-02) dengan perubahan yang baru berlaku besok,
status onboarding selesai (BR-15), dan persetujuan analitik serta laporan crash (BR-19, bawaan mati).
"Hapus semua data saya" (BR-18) harus mengembalikan semuanya ke keadaan awal, termasuk onboarding.

## Keputusan
Tabel Room `pengaturan` berisi **satu baris bertipe** (kolom bernama, `id` selalu 1), skema **v2 -> v3**.
- Kolom: `menitBerlaku`, `menitTertunda` (boleh kosong), `hariTertundaBerlaku`, `onboardingSelesai`,
  `analitikSetuju`, `crashSetuju`.
- Belum ada baris = nilai bawaan (10 menit, onboarding belum, semua persetujuan mati). Baris dibuat saat pertama
  kali ada yang disimpan.
- Aturan "berlaku mulai besok" dihitung oleh `PengaturanMenitPerUnit` di otak aturan (M4); penyimpanan hanya
  menyimpan angkanya. `PenyimpananPengaturan` juga menjadi `SumberMenitPerUnit` untuk buku kas, jadi `BukuKasSaldo`
  tidak diubah (menutup F-009).
- Statistik (`SumberStatistik`) tidak punya tabel: ia hanya membaca buku kas lewat DAO terpisah (`StatistikDao`,
  hanya `SELECT`), supaya semua angka dihitung ulang dari satu sumber (BR-16) dan ikut hilang saat data dihapus.
- Migrasi v2 -> v3 hanya menambah tabel, jadi memakai `AutoMigration`; tetap ada test migrasi di
  `androidDeviceTest` (L-06).

## Alternatif yang ditimbang
- **Tabel kunci-nilai** (`kunci`, `nilai` teks): fleksibel untuk pengaturan baru tanpa migrasi, tetapi tipe hilang
  (semua teks), salah ketik kunci baru ketahuan saat berjalan, dan nilai yang rusak sulit divalidasi. Dengan
  hanya enam isian, kolom bernama lebih aman; menambah isian = migrasi kecil yang memang wajib dites.
- **DataStore**: cocok untuk pengaturan, tetapi menambah pustaka dan satu tempat penyimpanan lagi. "Hapus semua
  data" jadi harus membersihkan dua tempat; dengan Room cukup mengosongkan satu database.

## Akibat
- Menambah pengaturan baru di versi mendatang = tambah kolom + migrasi + test migrasi.
- Satu baris ditimpa tiap perubahan (berbeda dengan buku kas yang append-only): memang nilai terkini, bukan riwayat.
- Nilai tersimpan yang tidak sah (di luar 5..15) jatuh ke bawaan saat dibaca, bukan membuat aplikasi macet.
