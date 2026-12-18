# ADR-0011: Navigasi bertipe, DI manual, dan Room 3 sebagai pelaksana ADR-0007

- Status: Diterima
- Tanggal: 2026-12-18

## Konteks
M2 membangun fondasi aplikasi: berpindah antar layar, tempat membuat objek penting (database), dan
database lokal pertama. Tiga hal ini sulit dibalik begitu layar dan data mulai bergantung padanya.

## Keputusan
- **Navigasi:** Navigation Compose versi JetBrains (`org.jetbrains.androidx.navigation`) dengan **rute bertipe**:
  alamat layar berupa objek Kotlin `@Serializable`, bukan teks. Tiga tab (Beranda, Mushaf, Progres) memakai
  `popUpTo` + `saveState`/`restoreState` + `launchSingleTop`, jadi riwayat tidak menumpuk dan posisi tiap tab diingat.
- **DI manual:** objek penting dibuat di satu tempat, `TilawaApplication` (`androidApp`), dibuat saat pertama dipakai
  (`by lazy`) dan dibagikan ke bagian lain. Belum memakai library DI (Koin/Hilt). ADR-0002 menyebut Koin
  sebagai calon; keputusan itu **ditunda**, bukan dibatalkan: pindah ke Koin nanti mudah karena semua objek
  sudah lewat satu pintu.
- **Database:** Room 3 (`androidx.room3`, 3.0.3) dengan driver `BundledSQLiteDriver`, melaksanakan ADR-0007.
  Tabel pertama `buku_kas` (ADR-0006), skema JSON diekspor ke `shared/schemas/` dan ikut di-commit.
  `BukuKasDao` hanya punya tambah dan baca, tanpa ubah/hapus (BR-16).
- **Efek kaca:** Haze 2.3 (`haze` + `haze-blur`). Di Android < 12 otomatis jatuh ke isi putih lebih pekat.
- **Huruf:** Outfit sebagai satu berkas variabel (Google Fonts tidak menyediakan berkas statis); tiga ketebalan
  diambil lewat `FontVariation`.

## Alternatif yang ditimbang
- **Navigasi bertipe teks (`"mushaf"`)**: lebih sederhana, tetapi salah ketik baru ketahuan saat aplikasi jalan.
- **Koin/Hilt sekarang**: menambah konsep baru padahal baru ada satu objek bersama.
- **Room 2 (`androidx.room`)**: sudah ada Room 3 stabil yang mendukung Kotlin Multiplatform.
- **Menurunkan Kotlin agar sejajar KSP**: tidak perlu. KSP 2.3.16 terbukti bekerja dengan Kotlin 2.5.0
  (nomor versi KSP sekarang terlepas dari Kotlin).

## Akibat
- Tipe `TilawaDatabase` publik di `shared` dan turunan `RoomDatabase`, jadi Room runtime dibuka sebagai `api`
  supaya `androidApp` bisa memakainya.
- Kode buatan Compose Resources (kelas `Res`) ada di `build/` dan tidak diperiksa ktlint. Semua kode di `src/`
  tetap diperiksa penuh. Paket kelas `Res` ditetapkan eksplisit: `io.github.diodoarrahman.tilawatime.ui.res`.
- Test database berjalan di emulator/HP (`androidDeviceTest`, `./gradlew :shared:connectedAndroidDeviceTest`),
  bukan di laptop: driver SQLite bawaan versi Android tidak bisa dimuat di JVM host test. `./gradlew check`
  belum menjalankannya; CI perlu emulator bila ingin ikut (belum diputuskan).
- Setiap perubahan skema berikutnya wajib: naikkan versi, tulis migrasi, simpan skema baru, tulis test migrasi (L-06).
