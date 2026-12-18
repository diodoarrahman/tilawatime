package io.github.diodoarrahman.tilawatime.ui.tanpasuara

import androidx.compose.runtime.staticCompositionLocalOf
import io.github.diodoarrahman.tilawatime.shared.data.pengaturan.PenyimpananPengaturan
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.WAKTU_MINIMAL_TANPA_SUARA_MS
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.HasilUnit
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.IdUnit
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Jam
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.ModeBaca
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Momen
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.PencatatSaldo
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.SumberPenanda

private const val MS_PER_DETIK = 1_000L

/** Yang dibutuhkan mode tanpa suara: kontrak saldo (ADR-0012: penanda, pencatat unit, jam) dan pengaturan menit. */
class SumberTanpaSuara(
    val penanda: SumberPenanda,
    val pencatat: PencatatSaldo,
    val jam: Jam,
    /** Dibaca hanya untuk menampilkan "+N menit" di judul (BR-02, BR-10). */
    val pengaturan: PenyimpananPengaturan,
)

/** Diisi pintu masuk Android. Null di pratinjau. */
val LocalSumberTanpaSuara = staticCompositionLocalOf<SumberTanpaSuara?> { null }

/**
 * Mencatat satu unit selesai di mode tanpa suara lewat kontrak saldo dan meneruskan hasilnya apa adanya (BR-10).
 * Penanda tilawah tidak bergeser (BR-11) karena kontrak memisahkan penanda tanpa suara dari penanda tilawah.
 * Tidak ada pertanyaan atau pencatatan alasan memakai mode ini (L-01).
 */
suspend fun selesaikanUnitTanpaSuara(
    pencatat: PencatatSaldo,
    unit: IdUnit,
    mulai: Momen,
    selesai: Momen,
): HasilUnit = pencatat.catatUnitSelesai(unit, ModeBaca.TANPA_SUARA, mulai, selesai)

/**
 * Sisa detik hitung mundur sebelum "Selesai" aktif (BR-10), dari jam monotonik (BR-12), dibulatkan ke atas.
 * Nol berarti waktu minimal sudah terpenuhi.
 */
fun sisaDetikMinimal(
    mulai: Momen,
    sekarang: Momen,
): Long {
    val sisaMs = WAKTU_MINIMAL_TANPA_SUARA_MS - (sekarang.monotonikMs - mulai.monotonikMs)
    return if (sisaMs <= 0L) 0L else (sisaMs + MS_PER_DETIK - 1) / MS_PER_DETIK
}
