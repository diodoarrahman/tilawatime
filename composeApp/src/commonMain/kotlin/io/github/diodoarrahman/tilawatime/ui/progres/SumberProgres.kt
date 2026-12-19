package io.github.diodoarrahman.tilawatime.ui.progres

import androidx.compose.runtime.staticCompositionLocalOf
import io.github.diodoarrahman.tilawatime.shared.data.statistik.SumberStatistik
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.ZonaWaktu
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Jam
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.SumberPenanda

/**
 * Yang dibutuhkan layar Progres, pemberitahuan lencana, dan Beranda dari luar `composeApp`: riwayat dari buku kas,
 * penanda tilawah, jam, dan zona waktu (untuk menentukan "hari" lokal, BR-17). Diisi pintu masuk Android.
 */
class SumberProgres(
    val statistik: SumberStatistik,
    val penanda: SumberPenanda,
    val jam: Jam,
    val zona: ZonaWaktu,
)

/** Diisi pintu masuk Android. Null di pratinjau. */
val LocalSumberProgres = staticCompositionLocalOf<SumberProgres?> { null }
