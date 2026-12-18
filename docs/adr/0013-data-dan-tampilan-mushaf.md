# ADR-0013: Data dan tampilan mushaf

- Status: Diterima (poin 5 menunggu perubahan BR-01 di SPEC)
- Tanggal: 2026-12-18
- Menggantikan sebagian ADR-0009: sumber data letak baris (QUL), tata letak 15 baris, dan satuan unit 5 baris.
  Batas 604 halaman dan pemeriksaan teks di CI (SPEC L-07) tetap berlaku.

## Konteks
M3 perlu sumber teks, font, dan aturan tampil yang bisa diperiksa kata per kata (L-07), kecil di APK,
dan tidak bergantung pada data letak baris cetakan.

## Keputusan
1. **Teks**: Tanzil, jenis Uthmani, versi 1.1, diunduh dengan opsi tanda waqaf
   (`marks=true`), tanda sajdah (`sajdah=true`), dan tanda rub' hizb (`rub=true`); alamat lengkap ada di
   `scripts/mushaf/ambil_sumber.py`. Unduhan pertama tanpa opsi itu tidak memuat tanda tersebut, jadi diganti.
   Disalin skrip apa adanya; tidak ada teks yang diketik atau diubah. Tanda berdiri sendiri (dipisah spasi dari
   kata): U+06D6 صلى, U+06D7 قلى, U+06D8 م, U+06D9 لا, U+06DA ج, U+06DB tiga titik, U+06DC sin (sakta, 7 tempat), sajdah U+06E9 (15 tempat),
   rub' hizb U+06DE (199 tempat). Tanda kecil Qur'ani (mis. U+06DF, U+06E5, U+06E6) menempel di dalam kata. Tatweel (U+0640) ada di 812 tempat dan dibiarkan.
2. **Font**: Amiri Quran 1.003, `AmiriQuran-Regular.ttf` (136.920 bita, SHA-256 `e2a47644...829455c`), satu berkas
   untuk semua halaman, dipakai tanpa diubah dan tanpa subset. Diambil dari repo Google Fonts pada commit
   `2e4388d444fb67f7e20cc75a72d1f3addfd18d31`. Berkas lisensi font (`OFL-AmiriQuran.txt`) ikut di bundel.
   Berkas lisensi tidak menetapkan Reserved Font Name; bila font nanti perlu diubah/di-subset, cek ulang dulu.
3. **Tata letak**: aplikasi menyusun baris sendiri mengikuti lebar layar dan ukuran huruf. Kata tidak pernah
   dipotong. Aplikasi tidak meniru 15 baris cetakan.
4. **Halaman**: 604 halaman mengikuti metadata halaman Tanzil (`quran-data.xml`, daftar awal halaman berupa
   pasangan surat:ayat). Sebuah halaman memuat ayat dari awal halamannya sampai sebelum awal halaman berikutnya
   (halaman 604 sampai 114:6); ayat dimiliki halaman tempat ia dimulai.
5. **Unit** (usulan, menunggu BR-01 di SPEC). Definisi dipakai M3 dan M4:
   - **Kata** = token hasil memecah teks ayat pada spasi tunggal. Token yang berdiri sendiri tanpa satu pun huruf
     (tanda waqaf, sajdah, atau rub' hizb) tidak dihitung, jadi jumlah unit (1.810) tidak berubah oleh tanda itu.
     Pemeriksa L-07 membandingkan jumlah tiap tanda di bundel dengan sumber, dan test menjaga bahwa token tanpa
     huruf hanyalah tanda yang dikenal. Penyusun baris menjaga tanda waqaf dan sajdah tetap ikut kata sebelumnya,
     dan tanda rub' hizb ikut kata sesudahnya (tidak ada tanda yatim di awal atau akhir baris).
   - **Basmalah** di awal ayat 1 (lihat poin 6) tidak dihitung.
   - Halaman dengan *n* ayat: bila *n* < 3, jumlah unit = *n* (satu ayat satu unit). Bila *n* ≥ 3, selalu 3 unit.
   - Misalkan *Ci* = jumlah kata kumulatif sampai akhir ayat ke-*i*, *T* = total kata halaman.
     **Titik potong 1** = ayat *i* di rentang 1..*n*-2 dengan |*Ci* − *T*/3| terkecil; bila sama dekat, ambil *i* yang lebih kecil.
     **Titik potong 2** = ayat *j* di rentang (*i*+1)..*n*-1 dengan |*Cj* − 2*T*/3| terkecil; bila sama dekat, ambil *j* yang lebih kecil.
     Unit 1 = ayat 1..*i*, unit 2 = *i*+1..*j*, unit 3 = *j*+1..*n*. Tidak ada unit kosong.
   - Perbandingan jarak dilakukan dengan bilangan bulat (|3·*Ci* − *T*| dan |3·*Cj* − 2*T*|), tanpa pecahan.
   - `IdUnit` = nomor urut global unit dari 1. **Jumlah total unit ditentukan dari data**, bukan 604 × 3
     (pada data v1: 1.810, karena satu halaman hanya berisi 1 ayat). M4 tidak boleh memakai angka 1.812.
   - Karena batas unit selalu di akhir ayat, aturan "ayat melintasi batas unit" di ADR-0009 tidak diperlukan lagi.
6. **Basmalah (BR-21)**. Tanzil menempelkan basmalah di depan ayat 1 pada 110 surat (semua kecuali Al-Fatihah dan
   At-Taubah; di surat 95 dan 97 ejaannya memakai satu syaddah tambahan, jadi mencocokkan teks persis tidak cukup).
   Bundel menyimpan teks apa adanya. Penyusun halaman menampilkan empat kata pertama ayat 1 (selain Al-Fatihah dan
   At-Taubah) sebagai **kepala surat terpisah**, lalu sisa ayat 1 sebagai ayat. Al-Fatihah ayat 1 *adalah* basmalah:
   tampil sebagai ayat dan dihitung. Test menjaga empat kata itu untuk 112 surat.
7. **Penyusun halaman** adalah antarmuka (`PenyusunHalaman`) supaya mode "seperti cetakan" bisa ditambah nanti
   tanpa merombak lapisan data.
8. **Pemberitahuan sumber** tidak ditulis di sini. Pemberitahuan dari sumber disalin apa adanya oleh skrip ke
   `NOTICE.txt` di samping data bundel, dan ditampilkan di layar Tentang (BR-20).

## Format bundel
- Lokasi: `composeApp/src/commonMain/composeResources/files/mushaf/` (`mushaf.json`, `NOTICE.txt`,
  `OFL-AmiriQuran.txt`) dan `.../font/amiri_quran.ttf`. Lapisan `shared` tidak membaca berkas; layar mengirim
  isinya sebagai teks.
- `mushaf.json` (format 1): `halaman` = 604 pasangan [surat, ayat] awal halaman; `ayat` = 6236 tiga serangkai
  [surat, ayat, teks] persis seperti sumber; `sumber` = checksum berkas sumber.
- Dibuat oleh `scripts/mushaf/` (`ambil_sumber.py`, `bangun.py`). Checksum teks dihitung atas baris data saja,
  karena komentar di berkas sumber memuat tahun yang berganti. Checksum disimpan di `sumber.sha256.json`;
  menjalankan ulang skrip dengan hasil berbeda membuat CI gagal.
- Pemeriksa L-07 di CI mengunduh sumber, mencocokkan checksum, lalu membandingkan setiap kata di bundel
  dengan sumber (`bangun.py --periksa`).

## Risiko teknis yang dicek
- **Harakat dan tanda kecil Qur'ani Amiri Quran** bisa tampil berbeda (bertumpuk, terpotong, atau kotak kosong)
  di beberapa HP. Dicek di beberapa perangkat/versi Android sebelum M3 dinyatakan selesai; hasilnya dicatat di
  `docs/FINDINGS.md`.
- **L-07**: setiap kata yang tampil harus sama dengan kata di data sumber. Penyusunan baris hanya mengatur letak,
  tidak mengubah isi kata. Test di sisi aplikasi membandingkan kata hasil susunan dengan bundel.
- **Metadata halaman Tanzil** berversi lama (1.0) dibanding teksnya (1.1). Test memeriksa 604 halaman berurutan,
  tanpa celah, dan awal tiap halaman ada di teks.
- **Halaman berisi kurang dari 3 ayat** tidak bisa dibagi 3 (poin 5).

## Alternatif yang ditimbang
- Satu font QPC Hafs + data letak baris QUL (±144 KB font, tata letak 15 baris persis cetakan): tidak dipilih
  karena status lisensi data dan font belum terkonfirmasi dari sumbernya.
- 604 font per halaman: tampilan paling mirip cetakan, tetapi APK jauh lebih besar dan pemeriksaan L-07 lebih rumit.
- Gambar halaman: tidak bisa diperiksa per kata.

## Akibat
- **Zoom** = memperbesar ukuran huruf lalu baris disusun ulang, bukan cubit-geser pada tata letak tetap.
  `docs/DESAIN.md` (bagian zoom: "cubit 1x sampai 2,5x lalu geser, tata letak 15 baris tetap") diubah di PR yang sama.
- BR-01 ("1 unit = 5 baris") dan istilah "baris" di SPEC perlu diubah lewat PR terpisah; F-003 tidak berlaku lagi.
- Layar mushaf menyorot unit sebagai rentang ayat, bukan rentang baris.
- Mode "seperti cetakan" bisa ditambah kemudian lewat `PenyusunHalaman` baru.
