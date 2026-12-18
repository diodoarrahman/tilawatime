package io.github.diodoarrahman.tilawatime.ui.pilihapp

import androidx.compose.runtime.staticCompositionLocalOf

/** Satu baris di layar pilih aplikasi. */
data class PilihanApp(
    val paket: String,
    val label: String,
    val terpilih: Boolean,
)

/**
 * Jembatan layar ke bagian khusus Android (daftar aplikasi, izin). Layar di `composeApp` tidak boleh
 * menyentuh API Android, jadi `androidApp` yang mengisi antarmuka ini.
 * Analogi: layar adalah pelayan restoran, antarmuka ini daftar pesanan; dapurnya ada di Android.
 */
interface PengendaliPenjaga {
    /** Aplikasi yang boleh dipilih (BR-09 sudah disaring), dengan status terpilih. */
    suspend fun muatDaftar(): List<PilihanApp>

    suspend fun ubahPilihan(
        paket: String,
        label: String,
        dipilih: Boolean,
    )

    /** True bila Usage Access dan izin tampil di atas aplikasi lain sudah diberikan. */
    fun izinLengkap(): Boolean

    /** Membuka layar pengaturan sistem untuk izin yang masih kurang. */
    fun bukaPengaturanIzin()
}

/** Diisi pintu masuk Android. Null di platform tanpa penjaga (mis. pratinjau). */
val LocalPengendaliPenjaga = staticCompositionLocalOf<PengendaliPenjaga?> { null }
