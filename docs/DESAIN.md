# Desain visual TilawaTime v1

Sumber gambar: canvas "Desain visual TilawaTime v1", halaman **4 · Gaya v2 (kaca lembut)**, 13 layar.
Gaya: kaca lembut dengan palet sage (diputuskan 2026-12-18). Hanya tampilan terang di v1; mode gelap di v1.1.
Halaman 1-3 di canvas = arsip pilihan lama.

Aturan: semua warna, huruf, dan ukuran dipakai lewat token bernama (`TilawaColors.Forest`, bukan
`Color(0xFF2F3F27)` di tengah layar). Dengan begitu mode gelap nanti cukup menambah satu set warna.

## Warna

Empat warna dasar dari palet pilihan Diodo, ditambah turunan gelap supaya teks tetap terbaca.

| Token | Hex | Dipakai untuk |
|---|---|---|
| `Sage` | `#7B9268` | Batang progres, cincin, bercak latar. **Bukan untuk teks** (kontras dengan putih cuma ±3,4:1) |
| `SageLight` | `#9CB687` | Hari streak yang sudah selesai, batang grafik, bercak latar |
| `Lemon` | `#F2F098` | Sorotan: tombol utama di layar gelap, label "+10 menit", lencana |
| `Cream` | `#FBF9CA` | Latar kotak teks mushaf (dengan transparansi 75-80%) |
| `Mist` | `#F4F5EC` | Latar dasar semua layar terang |
| `Forest` | `#2F3F27` | Tombol utama, kartu "Lanjut tilawah", teks penting |
| `ForestDeep` | `#1F2A18` | Teks utama, tab aktif di navbar, latar layar pencegat & jeda darurat |
| `Moss` | `#4A5A3E` | Teks keterangan (kontras ±6,7:1 di Mist) |
| `MossPale` | `#D7E2CC` | Teks keterangan di atas latar gelap |
| `Leaf` | `#E6EEDC` | Latar ikon bulat |
| `GlassFill` | putih 55% | Kartu kaca di layar terang |
| `GlassStroke` | putih 90% | Garis tepi kartu kaca |
| `GlassFillDark` | putih 8% (garis tepi 16%) | Kartu kaca di layar gelap |
| `Danger` | `#B42318` | "Hapus semua data saya" |

## Latar

Setiap layar memakai 2-3 bercak warna buram (Sage, SageLight, Lemon) di atas `Mist`. Bentuknya tetap, tidak
bergerak, jadi cukup digambar sekali (di Compose: `Box` + `Brush.radialGradient`, tidak perlu efek blur
sungguhan).

## Kaca (glassmorphism)

- Dipakai untuk: navbar, kartu biasa, tombol bulat. **Tidak** dipakai untuk kotak teks mushaf (harus jernih).
- Efek buram di belakang navbar memakai library Haze (Compose Multiplatform). Buram asli butuh Android 12+;
  HP lama mendapat versi tanpa buram (isi putih lebih pekat), tetap terbaca.
- Kartu yang diam di atas latar tetap cukup memakai warna putih transparan + garis tepi terang, tanpa blur.

## Huruf

Font: **Outfit** (OFL, boleh dibundel), satu keluarga untuk semua teks Latin. Wajib dibundel di
`composeApp/src/commonMain/composeResources/font/`, tidak diunduh saat berjalan (SPEC L-04).

| Gaya | Ketebalan | Ukuran / tinggi baris | Contoh |
|---|---|---|---|
| Judul besar | Light 300 + SemiBold 600 dicampur | 32-40 / 38-46 | "Siap baca **1 bagian** hari ini?" |
| Angka besar | SemiBold 600 | 52-60 | "40 menit", "1:16" |
| Judul kartu | SemiBold 600 | 16-26 | "Al-Baqarah" |
| Isi | Regular 400 | 15-16 / 22-24 | paragraf |
| Keterangan | Regular 400 | 13-14 | "Halaman 12 · baris 6" |
| Tombol | SemiBold 600 | 17 | "Mulai" |
| Teks Al-Qur'an | font mushaf dari data QUL (ditentukan M3) | - | - |

## Bentuk & ukuran

- Sudut: kartu 24-32, tombol dan chip berbentuk pil (bulat penuh), ikon dalam lingkaran.
- Tombol utama tinggi 58, tombol bulat 44-52. Area sentuh minimal 44×44.
- Navbar: pil melayang 64 tinggi, 22 dari bawah. Tab aktif = pil gelap berlabel; tab lain = ikon bulat
  dengan `aria-label`/`contentDescription`.
- Jarak tepi layar 20-24; jarak antar blok 12-18.

## Pola layar

- Layar gelap (`ForestDeep` + bercak Sage) hanya untuk momen "berhenti": pencegat dan jeda darurat.
  Tombol utamanya `Lemon`.
- Teks Al-Qur'an selalu di atas `Cream` yang jernih. Unit yang sedang dibaca: kartu putih terangkat.
- Zoom layar membaca: cubit (pinch) memperbesar ukuran huruf sampai ±2,5×, lalu baris disusun ulang selebar layar
  sehingga tidak perlu geser kiri-kanan; ketuk dua kali = kembali ke ukuran awal. Kata tidak pernah dipotong dan teks tidak
  diubah (L-07). Aplikasi tidak meniru 15 baris cetakan (ADR-0013).
- Verifikator sementara (sampai M5): tombol "Selesai baca" aktif setelah waktu minimal, dengan bilah hitung
  mundur. Tata letak tetap sama saat diganti pengecekan suara.
- Mode tanpa suara tidak pernah menampilkan komponen teks mushaf (L-02).
- Ilustrasi: kalau nanti ditambah, pakai objek (mushaf, lentera, daun), bukan figur manusia.
