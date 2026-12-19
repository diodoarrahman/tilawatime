package io.github.diodoarrahman.tilawatime.ui.beranda

import androidx.compose.runtime.staticCompositionLocalOf
import io.github.diodoarrahman.tilawatime.shared.data.pengaturan.PenyimpananPengaturan
import io.github.diodoarrahman.tilawatime.shared.data.statistik.SumberStatistik
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.ZonaWaktu
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Jam
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.SumberPenanda
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.SumberSaldo
import kotlinx.coroutines.flow.Flow

/**
 * Format tanggal dan nama hari menurut bahasa dan zona perangkat. Diisi bagian Android (java.time), supaya
 * `composeApp` tidak menulis ulang kalender sendiri.
 */
interface FormatTanggal {
    /** Mis. "Kamis, 18 Desember 2026" untuk nomor hari lokal [hari]. */
    fun tanggalPanjang(hari: Long): String

    /** Huruf singkat nama hari, mis. "K" untuk Kamis. */
    fun hariSingkat(hari: Long): String
}

/** Jam, zona, dan format tanggal: semua yang dibutuhkan untuk menentukan dan menampilkan "hari" lokal (BR-17). */
class WaktuLokal(
    val jam: Jam,
    val zona: ZonaWaktu,
    val format: FormatTanggal,
)

/** Yang dibutuhkan Beranda dari luar `composeApp`. Diisi pintu masuk Android. */
class SumberBeranda(
    val saldo: SumberSaldo,
    val penanda: SumberPenanda,
    val statistik: SumberStatistik,
    val pengaturan: PenyimpananPengaturan,
    /** Jumlah aplikasi yang dikunci, menyala ulang saat daftar berubah. */
    val jumlahDikunci: Flow<Int>,
    val waktu: WaktuLokal,
)

/** Diisi pintu masuk Android. Null di pratinjau. */
val LocalSumberBeranda = staticCompositionLocalOf<SumberBeranda?> { null }
