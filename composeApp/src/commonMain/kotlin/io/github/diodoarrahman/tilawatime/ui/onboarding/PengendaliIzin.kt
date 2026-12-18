package io.github.diodoarrahman.tilawatime.ui.onboarding

import androidx.compose.runtime.staticCompositionLocalOf

/** Tiga izin penjaga (ADR-0003, ADR-0014). */
enum class JenisIzin { AKSES_PENGGUNAAN, TAMPIL_DI_ATAS, NOTIFIKASI }

/** Status tiap izin. Notifikasi tidak menahan pemblokiran, jadi hanya akses dan tampil-di-atas yang "inti". */
data class StatusIzin(
    val aksesPenggunaan: Boolean,
    val tampilDiAtas: Boolean,
    val notifikasi: Boolean,
) {
    val inti: Boolean get() = aksesPenggunaan && tampilDiAtas
    val semua: Boolean get() = inti && notifikasi

    fun aktif(izin: JenisIzin): Boolean =
        when (izin) {
            JenisIzin.AKSES_PENGGUNAAN -> aksesPenggunaan
            JenisIzin.TAMPIL_DI_ATAS -> tampilDiAtas
            JenisIzin.NOTIFIKASI -> notifikasi
        }
}

/**
 * Jembatan onboarding ke bagian khusus Android: status dan layar pengaturan tiap izin, layar optimasi baterai
 * sistem, dan menyalakan penjaga. `androidApp` yang mengisinya; layar tidak menyentuh API Android.
 */
interface PengendaliIzin {
    fun status(): StatusIzin

    /** Membuka layar pengaturan sistem untuk [izin]. */
    fun bukaPengaturan(izin: JenisIzin)

    /** Membuka daftar optimasi baterai sistem (tanpa izin khusus, ADR-0014). */
    fun bukaPengaturanBaterai()

    /** Nama merek HP untuk memilih petunjuk baterai. */
    val merek: String

    /** Menyalakan penjaga setelah izin lengkap dan pilihan aplikasi disimpan. */
    fun mulaiPenjaga()
}

/** Diisi pintu masuk Android. Null di pratinjau. */
val LocalPengendaliIzin = staticCompositionLocalOf<PengendaliIzin?> { null }
