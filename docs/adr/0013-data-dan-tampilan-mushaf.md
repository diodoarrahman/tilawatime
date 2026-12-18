# ADR-0013: Data dan tampilan mushaf

- Status: Diterima
- Tanggal: 2026-12-18
- Menggantikan sebagian ADR-0009: sumber data letak baris (QUL), tata letak 15 baris, dan satuan unit 5 baris.
  Batas 604 halaman dan pemeriksaan teks di CI (SPEC L-07) tetap berlaku.

## Konteks
M3 perlu sumber teks, font, dan aturan tampil yang bisa diperiksa kata per kata (L-07), kecil di APK,
dan tidak bergantung pada data letak baris cetakan.

## Keputusan
1. **Teks**: Tanzil, jenis Uthmani, disalin skrip apa adanya ke data bundel. Tidak ada teks yang diketik atau diubah.
2. **Font**: Amiri Quran (`AmiriQuran-Regular.ttf`, 136.920 bita), satu berkas untuk semua halaman.
3. **Tata letak**: aplikasi menyusun baris sendiri mengikuti lebar layar dan zoom. Kata tidak pernah dipotong.
   Aplikasi tidak meniru 15 baris cetakan.
4. **Halaman**: 604 halaman mengikuti metadata halaman Tanzil (`quran-data`, daftar awal halaman berupa pasangan surat:ayat).
5. **Unit** (usulan, menunggu SPEC): tiap halaman dibagi menjadi paling banyak 3 unit menurut jumlah kata,
   selalu dipotong di akhir ayat terdekat. `IdUnit` tetap nomor urut global (kontrak ADR-0012 tidak berubah).
6. **Penyusun halaman** adalah antarmuka (`PenyusunHalaman`) supaya mode "seperti cetakan" bisa ditambah nanti
   tanpa merombak lapisan data.
7. **Syarat atribusi sumber** tidak ditulis di sini. Pemberitahuan dari sumber disalin apa adanya oleh skrip ke
   `NOTICE.txt` di samping data bundel, dan ditampilkan di layar Tentang (BR-20).

## Format bundel
- Lokasi: `composeApp/src/commonMain/composeResources/files/mushaf/` (`mushaf.json`, `NOTICE.txt`) dan
  `.../font/amiri_quran.ttf`. Lapisan `shared` tidak membaca berkas; layar mengirim isinya sebagai teks.
- `mushaf.json` (format 1): `halaman` = 604 pasangan [surat, ayat] awal halaman; `ayat` = 6236 tiga serangkai
  [surat, ayat, teks] persis seperti sumber; kata = teks dipecah pada spasi. `sumber` = checksum berkas sumber.
- Dibuat oleh `scripts/mushaf/` (`ambil_sumber.py`, `bangun.py`). Checksum teks dihitung atas baris data saja,
  karena komentar di berkas sumber memuat tahun yang berganti.
- Pemeriksa L-07 di CI mengunduh sumber, mencocokkan checksum, lalu membandingkan setiap kata di bundel
  dengan sumber (`bangun.py --periksa`).
- Teks Tanzil menempelkan basmalah di depan ayat 1 setiap surat (kecuali Al-Fatihah dan At-Taubah). Bundel
  menyimpannya apa adanya; penanganan tampilannya diputuskan di langkah D tanpa mengubah kata.

## Risiko teknis yang dicek
- **Harakat dan tanda waqaf Amiri Quran** bisa tampil berbeda (bertumpuk, terpotong, atau kotak kosong) di beberapa HP.
  Dicek di beberapa perangkat/versi Android sebelum M3 dinyatakan selesai; hasilnya dicatat di `docs/FINDINGS.md`.
- **L-07**: setiap kata yang tampil harus sama dengan kata di data sumber. Penyusunan baris hanya mengatur letak,
  tidak mengubah isi kata. Pemeriksa membandingkan kata hasil susunan dengan sumber, bukan hanya berkas bundel.
- **Metadata halaman Tanzil** berversi lama (1.0) dibanding teksnya (1.1). Test memeriksa 604 halaman berurutan,
  tanpa celah, dan awal tiap halaman ada di teks.
- **Halaman dengan sedikit ayat** (kurang dari 3 ayat) tidak bisa dibagi 3; jumlah unit mengikuti jumlah ayat.

## Alternatif yang ditimbang
- Font per halaman dan data letak baris cetakan: tampilan paling mirip cetakan, tetapi APK jauh lebih besar dan
  pemeriksaan L-07 lebih rumit.
- Gambar halaman: tidak bisa diperiksa per kata.

## Akibat
- BR-01 ("1 unit = 5 baris") dan istilah "baris" di SPEC perlu diubah lewat PR terpisah; F-003 tidak berlaku lagi.
- Layar mushaf menyorot unit sebagai rentang ayat, bukan rentang baris.
- Mode "seperti cetakan" bisa ditambah kemudian lewat `PenyusunHalaman` baru.
