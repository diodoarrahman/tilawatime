package io.github.diodoarrahman.tilawatime.ui.pengaturan

import androidx.compose.runtime.staticCompositionLocalOf
import io.github.diodoarrahman.tilawatime.shared.data.pengaturan.PenyimpananPengaturan
import kotlinx.coroutines.flow.Flow

/**
 * Semua yang dibutuhkan layar Pengaturan dan Tentang dari luar `composeApp`. Diisi pintu masuk Android;
 * layar tidak menyentuh API Android langsung (analogi: layar memesan, dapurnya di Android).
 */
class SumberPengaturan(
    val penyimpanan: PenyimpananPengaturan,
    /** Jumlah aplikasi yang dikunci, menyala ulang saat daftar berubah. */
    val jumlahDikunci: Flow<Int>,
    /** Hentikan penjaga lalu kosongkan seluruh database (BR-18). */
    val hapusSemuaData: suspend () -> Unit,
    val versiAplikasi: String,
)

/** Diisi pintu masuk Android. Null di pratinjau. */
val LocalSumberPengaturan = staticCompositionLocalOf<SumberPengaturan?> { null }
