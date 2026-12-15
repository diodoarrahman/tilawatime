# ADR-0002: Kotlin Multiplatform + Compose Multiplatform

- Status: Diterima (menggantikan rancangan awal berbasis Flutter)
- Tanggal: 2026-12-16

## Konteks
Bagian terpenting TilawaTime justru bagian khusus Android: layanan latar yang memantau aplikasi,
overlay pencegat, perekam suara, dan mesin AI di HP. Di v2 aplikasi direncanakan masuk iOS.

## Keputusan
Seluruh aplikasi ditulis dalam Kotlin: Kotlin Multiplatform untuk otak aturan dan data (`shared`),
Compose Multiplatform untuk layar (`composeApp`), Kotlin Android biasa untuk bagian khusus Android (`androidApp`).

Paket pendukung: ViewModel + StateFlow (keadaan layar), Navigation Compose, Room, Koin (penyambung bagian),
Coroutines, kotlinx.serialization, sherpa-onnx, WorkManager.

## Alternatif yang ditimbang
- **Flutter**: satu kode untuk dua platform, tetapi semua bagian inti tetap harus ditulis di Kotlin
  lalu dijembatani dari Dart. Dua bahasa, dua alat build, lebih banyak tempat bug bersembunyi.
- **Rust untuk inti**: tidak menambah manfaat di v1; sherpa-onnx sudah punya API Kotlin resmi.
- **Android native saja (tanpa Multiplatform)**: paling sederhana, tetapi aturan dan data harus ditulis ulang untuk iOS.

## Akibat
- Satu bahasa dari layar sampai layanan latar; tidak ada jembatan antarbahasa.
- `shared` harus bebas API Android agar bisa dipakai di iOS nanti.
- Ekosistem Compose Multiplatform lebih kecil dari Flutter; utamakan paket resmi JetBrains/Google.
