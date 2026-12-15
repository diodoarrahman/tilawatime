# ADR-0010: Struktur modul untuk AGP 9

- Status: Diterima
- Tanggal: 2026-12-16

## Konteks
Mulai Android Gradle Plugin 9, plugin Kotlin Multiplatform tidak bisa lagi digabung dengan plugin
`com.android.application` di modul yang sama.

## Keputusan
Tiga modul:
- `shared` dan `composeApp`: Kotlin Multiplatform + plugin `com.android.kotlin.multiplatform.library`.
- `androidApp`: `com.android.application` (Kotlin bawaan AGP 9), berisi `MainActivity` dan semua bagian khusus Android.

Versi alat dikunci di `gradle/libs.versions.toml` dan diperbarui oleh Renovate. Kombinasi Kotlin/AGP/Gradle
mengikuti tabel kompatibilitas resmi Kotlin.

## Akibat
- iOS (v2) cukup menambah target di `shared`/`composeApp` dan proyek `iosApp`, tanpa merombak struktur.
