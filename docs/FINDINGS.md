# Temuan

Daftar masalah yang ditemukan tetapi belum (atau sedang) diperbaiki. Format dan status: lihat `docs/WORKFLOW.md`.

| ID | Judul | Keparahan | Status |
|---|---|---|---|
| F-001 | BR-08 tidak menyebut lama jeda darurat berlaku | sedang | fixed-pending-audit |
| F-002 | BR-05 (24 jam) vs BR-12 (jam monotonik) melintasi restart HP | sedang | fixed-pending-audit |
| F-003 | Halaman 1-2 mushaf Madinah tidak 15 baris penuh | sedang | tidak berlaku (ADR-0013) |
| F-004 | BR-13: aplikasi klon mungkin tidak terlihat di Usage Access | tinggi | menunggu uji HP |
| F-005 | BR-09 tidak menyebut aplikasi peluncur (launcher/home) | sedang | fixed-pending-audit |
| F-006 | BR-14 "dalam 1 menit" tidak tercapai untuk layanan yang dibunuh sistem | sedang | fixed-pending-audit |
| F-007 | Tombol "Selesai baca" hanyalah verifikator sementara | sedang | fixed-pending-audit |
| F-008 | Atribusi Tanzil dan Amiri Quran belum tampil di aplikasi | tinggi | fixed-pending-audit |
| F-009 | Pengaturan menit per unit (BR-02) belum punya penyimpanan | rendah | fixed-pending-audit |
| F-010 | Khatam: penanda tilawah setelah unit terakhir belum didefinisikan | sedang | fixed-pending-audit |
| F-011 | Tanda waqaf di data Tanzil tidak sama dengan mushaf cetak | sedang | diterima (batas v1) |
| F-012 | Teks arti tanda waqaf (tooltip dan legenda) masih sementara | sedang | disetujui; tinjauan ustadz |
| F-015 | Teks dzikir menunggu tinjauan ustadz (termasuk lafaz yang sama dengan ayat, L-02) | sedang | disetujui; tinjauan ustadz |
| F-016 | Test migrasi Room (androidDeviceTest) tidak bisa jalan: skema JSON tidak ikut di assets APK uji | sedang | open |

## F-001: BR-08 tidak menyebut lama jeda darurat berlaku
- Keparahan: sedang
- Status: fixed-pending-audit
- Keputusan Diodo 2026-12-18: jeda berlaku 5 menit setelah hitung mundur; SPEC BR-08 diubah. M6: `JedaAktif`, `LAMA_JEDA_DARURAT_MS`. M4: `JedaDarurat` tidak perlu menyimpan lama jeda, hanya hitung mundur + pencatatan.
- Aturan terkait: BR-08
- Keputusan Diodo 2026-12-18: opsi A, jeda berlaku 5 menit lalu terkunci lagi. Konstanta `LAMA_JEDA_DARURAT_DETIK` dibaca M4 dan M6.
- Reproduksi: hitung mundur selesai, jeda aktif. Berapa lama aplikasi terbuka? Sekali buka, 5 menit, atau sampai ditutup?
- Kriteria selesai: SPEC menyebut durasi jeda; `JedaDarurat` M4 dan M6 memakainya, dengan test.

## F-002: BR-05 (24 jam) vs BR-12 (jam monotonik) melintasi restart HP
- Keparahan: sedang
- Status: fixed-pending-audit
- Aturan terkait: BR-05, BR-12, ADR-0006
- Keputusan Diodo 2026-12-18: opsi A. Jam dinding hanya dipakai bila restart terdeteksi (monotonik sekarang < monotonik bacaan sebelumnya). Restart yang tak terdeteksi (uptime baru sudah melewati uptime lama) hanya membuat selisih terlihat lebih kecil, jadi condong menolak, tidak pernah memberi menit ekstra. Selisih dinding negatif dianggap belum 24 jam.
- Reproduksi: unit selesai pukul 08.00, HP restart, `elapsedRealtime` kembali ke 0. Jarak 24 jam setelah restart
  hanya bisa diukur dengan jam dinding, yang bisa diubah pengguna.
- Kriteria selesai: SPEC menetapkan aturan (mis. jam dinding hanya untuk BR-05 melintasi restart); test BR05 mencakupnya.

## F-003: Halaman 1-2 mushaf Madinah tidak 15 baris penuh
- Keparahan: sedang
- Status: tidak berlaku. Unit tidak lagi berbasis baris (ADR-0013, BR-01 baru); tiap halaman dibagi menurut jumlah kata.
- Aturan terkait: BR-01, ADR-0009
- Reproduksi: Al-Fatihah (hal. 1) dan awal Al-Baqarah (hal. 2) memuat kurang dari 15 baris, jadi
  "1 unit = 5 baris = 1/3 halaman" tidak pas di dua halaman itu.
- Kriteria selesai: SPEC/ADR menetapkan pembagian unit untuk hal. 1-2; data M3 dan `IdUnit` mengikutinya.

## F-004: BR-13: aplikasi klon mungkin tidak terlihat di Usage Access
- Keparahan: tinggi
- Status: menunggu uji HP (Diodo akan menguji; hasil dicatat di sini). Keputusan Diodo 2026-12-18: bila klon terbukti tidak terdeteksi, dijadikan batas v1 dan BR-13 diubah.
- Aturan terkait: BR-13, ADR-0003
- Dugaan (BELUM terbukti, dari cara kerja Android):
  - *Dual apps/second space* (Xiaomi, Oppo, Samsung "Dual Messenger") biasanya dijalankan sebagai **profil/pengguna Android terpisah**
    (mis. user 999 atau 95) dengan nama paket SAMA seperti aslinya. `UsageStatsManager` hanya melaporkan pemakaian pengguna tempat
    TilawaTime terpasang, jadi pemakaian klon kemungkinan **tidak terlihat** sama sekali.
  - Sebagian merek memakai klon berbasis nama paket lain (mis. `com.xxx.clone`); yang ini terlihat sebagai paket berbeda dan tidak
    cocok dengan daftar blokir.
- Cara uji (di HP sungguhan, Samsung dan Xiaomi/Oppo): (1) pasang Instagram, aktifkan klon di pengaturan HP; (2) blokir Instagram di
  TilawaTime, saldo 0; (3) buka Instagram asli: harus terkunci; (4) buka klonnya: terkunci atau tidak? (5) jalankan
  `adb shell dumpsys usagestats | findstr instagram` dan catat apakah ada event dari user selain 0, serta nama paketnya.
- Kriteria selesai: hasil uji dicatat di sini; bila klon tidak terdeteksi, Diodo memutuskan: terima sebagai batas v1 (usul, sejalan
  dengan "anti curang longgar" di keputusan privat) atau ubah BR-13 di SPEC.

## F-005: BR-09 tidak menyebut aplikasi peluncur (launcher/home)
- Keparahan: sedang
- Status: fixed-pending-audit
- Keputusan Diodo 2026-12-18: peluncur bawaan masuk BR-09 (SPEC diubah; `PembacaPaketTerlindungi` memakai peran HOME).
- Aturan terkait: BR-09, ADR-0003
- Reproduksi: bila launcher HP (mis. peluncur pihak ketiga) punya ikon di daftar aplikasi dan dicentang, saldo habis
  menutupinya dengan pencegat tiap pengguna menekan Home; satu-satunya jalan keluar jeda darurat. Launcher bawaan
  biasanya tidak punya ikon peluncur sehingga tidak muncul; belum diuji di HP sungguhan.
- Kriteria selesai: Diodo memutuskan: tambahkan launcher bawaan (peran HOME) ke daftar yang tak bisa dipilih di BR-09
  (usul), atau biarkan.

## F-006: BR-14 "dalam 1 menit" tidak tercapai untuk layanan yang dibunuh sistem
- Keparahan: sedang
- Status: fixed-pending-audit
- Keputusan Diodo 2026-12-18: batas diterima, SPEC BR-14 diubah. Uji nyata: matikan layanan lewat penghemat baterai dan ukur waktu notifikasi.
- Aturan terkait: BR-14, ADR-0003, ADR-0014
- Reproduksi: izin dicabut = terdeteksi dalam ±1 detik (layanan memeriksa tiap putaran). Layanan dibunuh penghemat baterai
  tanpa memanggil `onDestroy` = hanya terdeteksi oleh pengawas berkala (JobScheduler, minimal 15 menit) atau saat
  pengguna membuka aplikasi.
- Kriteria selesai: Diodo menerima batas ini (usul: ubah BR-14 menjadi "izin dicabut: 1 menit; layanan mati: secepatnya,
  maksimal ±15 menit") atau memilih jalan lain (mis. alarm tiap menit, lebih boros baterai).

## F-007: Tombol "Selesai baca" hanyalah verifikator sementara
- Keparahan: sedang
- Status: fixed-pending-audit (M5 PR 6: verifikasi suara terpasang; `PemeriksaSementara` dan `waktuMinimalMs` dihapus; menunggu uji HP + ambang PR 7)
- Aturan terkait: BR-04, BR-06, ADR-0005
- Reproduksi: buka tab Mushaf, tunggu hitung mundur, tekan "Selesai baca": unit dicatat selesai tanpa ada bacaan yang diverifikasi.
- Kriteria selesai: M5 mengganti tombol dengan verifikasi suara; `TODO(M5)` di `KartuUnit.kt` dan `waktuMinimalMs` dihapus.

## F-008: Atribusi Tanzil dan Amiri Quran belum tampil di aplikasi
- Keparahan: tinggi (syarat sumber, perlu sebelum rilis)
- Status: fixed-pending-audit (layar Tentang menampilkan seluruh `NOTICE.txt`, lisensi Outfit, tautan tanzil.net, dan status tashih; PR 2 M7)
- Aturan terkait: BR-20, ADR-0013
- Reproduksi: `NOTICE.txt` dan `OFL-AmiriQuran.txt` sudah ada di bundel (`files/mushaf/`), tetapi belum ada layar Tentang yang menampilkannya, jadi sumber dan tautan tanzil.net belum terlihat pengguna.
- Kriteria selesai: layar Tentang (M7) menampilkan isi `NOTICE.txt` + tautan sumber; test memeriksa isinya muncul.

## F-009: Pengaturan menit per unit (BR-02) belum punya penyimpanan
- Keparahan: rendah
- Status: fixed-pending-audit (penyimpanan Room v3 di PR 1 dan layar pilih menit di PR 2, ADR-0016; sambungan `menitPerUnit` di `TilawaApplication` menunggu kunci M5)
- Aturan terkait: BR-02
- Reproduksi: `BukuKasSaldo` menerima `SumberMenitPerUnit`, tetapi belum ada yang menyimpannya; selalu dipakai bawaan 10 menit.
- Kriteria selesai: layar Pengaturan menyimpan nilai 5..15 dan perubahan tertunda (`PengaturanMenitPerUnit`) bertahan setelah aplikasi ditutup; test menyebut BR-02.

## F-010: Khatam: penanda tilawah setelah unit terakhir belum didefinisikan
- Keparahan: sedang
- Status: fixed-pending-audit
- Aturan terkait: BR-06, BR-11, BR-22
- Keputusan Diodo 2026-12-18: layar khatam (apresiasi) dulu, lalu penanda kembali ke unit 1. SPEC BR-22. M4: `unitSetelah`, `khatam`, parameter `jumlahUnit` di `BukuKasSaldo`. Layar apresiasi dan pengisian `jumlahUnit` (dari `DaftarUnit.jumlah`) = M3/M6.
- Reproduksi: pengguna menyelesaikan unit terakhir mushaf; penanda menjadi unit terakhir + 1 yang tidak ada di data mushaf.
- Kriteria selesai: SPEC menetapkan apa yang terjadi (kembali ke unit 1, atau layar khatam); penanda dan test BR-06 mengikutinya. Butuh jumlah unit dari data M3.

<!--
Salin blok ini untuk temuan baru:

## F-011: Tanda waqaf di data Tanzil tidak sama dengan mushaf cetak
- Keparahan: sedang
- Status: diterima sebagai batas v1 (keputusan Diodo 2026-12-18, opsi a)
- Aturan terkait: BR-20, L-07, ADR-0013
- Reproduksi: Al-Fatihah ayat 7 ("... عَلَيْهِمْ وَلَا ٱلضَّآلِّينَ") tidak punya tanda waqaf sama sekali di data Tanzil,
  padahal Diodo menemukan tanda di mushaf cetak. Semua varian Tanzil yang dicoba (Uthmani, Uthmani minimal, Simple) tanpa
  tanda itu; hanya Uthmani yang memuat tanda, dengan konvensi Tanzil sendiri (±4.400 tanda waqaf, 15 sajdah, 199 rub').
- Dampak: tanda yang tampil mengikuti Tanzil, bukan mushaf Madinah cetakan. Teks tidak boleh diubah atau ditambah (L-07).
- Kriteria selesai (opsi yang dipilih: a, layar Tentang M7 menyebut sumber tanda). Pilihan semula: (a) terima konvensi Tanzil dan beri keterangan sumber di layar Tentang (usul untuk v1);
  (b) cari sumber tanda waqaf Madinah yang resmi dan berlisensi jelas (ADR baru); (c) sembunyikan tanda dan hanya
  tampilkan sajdah dan rub'.

## F-012: Teks arti tanda waqaf (tooltip dan legenda) masih sementara
- Keparahan: sedang
- Status: teks disetujui Diodo 2026-12-18; tinggal tinjauan ustadz sebelum rilis
- Aturan terkait: BR-20
- Reproduksi: ketuk tanda waqaf atau tombol "Tanda" di layar mushaf: teks arti ada di `ArtiTanda.kt`; sudah disetujui Diodo,
  belum ditinjau ustadz (arti waqaf menyangkut ilmu tajwid).
- Kriteria selesai: ustadz meninjau teks sebelum rilis.

## F-001: Judul singkat
- Keparahan: kritis | tinggi | sedang | rendah
- Status: open
- Aturan terkait: BR-xx / L-xx
- Reproduksi: langkah 1, 2, 3
- Kriteria selesai: test X lulus, perilaku Y terlihat
-->

## F-016: Test migrasi Room tidak bisa jalan: skema JSON tidak ikut di assets APK uji
- Keparahan: sedang
- Status: open
- Aturan terkait: L-06
- Reproduksi: `./gradlew :shared:connectedAndroidDeviceTest` di emulator: `migrasiV1keV2...` (M6) dan `migrasiV2keV3...` (M7) gagal dengan `FileNotFoundException: Cannot find the schema file in the assets folder ... TilawaDatabase/1.json`. Skema sudah ada di `shared/schemas/`, tetapi plugin KMP-Android tidak memasukkannya ke assets APK uji. Dua cara yang dicoba tidak berhasil: `androidComponents.onVariants { ... sources.assets }` dan folder `src/androidDeviceTest/assets`.
- Dampak: L-06 mewajibkan test migrasi; test-nya ada tetapi belum terbukti lulus. CI tidak menjalankannya. Migrasi v2 -> v3 hanya menambah tabel (AutoMigration, diperiksa saat build oleh Room), jadi risikonya rendah, tetapi bukan bukti.
- Kriteria selesai: cara memasukkan `shared/schemas/**` ke assets `androidDeviceTest` ditemukan, dan kedua test migrasi lulus di emulator.

## F-015: Teks dzikir menunggu tinjauan ustadz (termasuk lafaz yang sama dengan ayat, L-02)
- Keparahan: sedang
- Status: disetujui; tinjauan ustadz (keputusan Diodo 2026-12-18: lima dzikir pendek di mode tanpa suara)
- Aturan terkait: L-02, BR-10, L-07
- Reproduksi: `ui/tanpasuara/TeksDzikir.kt` berisi lima dzikir (tasbih, tahmid, tahlil, takbir, istighfar) dengan teks Arab, Latin, dan arti. Teks ini ditulis tangan, bukan dari data mushaf, jadi tidak tercakup pemeriksa L-07. Beberapa lafaz juga muncul di Al-Qur'an (mis. "Alhamdulillah").
- Kriteria selesai: seorang ustadz menandai teks dan harakat benar; layar tanpa suara tetap tidak memuat komponen atau data mushaf (dijaga `TanpaSuaraL02Test`).

