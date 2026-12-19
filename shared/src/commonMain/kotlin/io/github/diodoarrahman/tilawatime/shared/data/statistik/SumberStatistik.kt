package io.github.diodoarrahman.tilawatime.shared.data.statistik

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.IdUnit
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.ModeBaca
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val ALASAN_SUARA = "UNIT_SELESAI_SUARA"
private const val ALASAN_TANPA_SUARA = "UNIT_SELESAI_TANPA_SUARA"
private const val ALASAN_JEDA = "JEDA_DARURAT"
private const val AWAL_RUJUKAN_UNIT = "unit:"

/** Satu unit yang selesai dibaca, kapan, dan dengan cara apa. */
data class UnitSelesai(
    val unit: IdUnit,
    val mode: ModeBaca,
    val waktuDindingMs: Long,
)

/** Ringkasan riwayat dari buku kas: bahan mentah untuk rumus Progres dan lencana (BR-17, BR-23). */
data class RiwayatBaca(
    val unitSelesai: List<UnitSelesai>,
    val jedaDaruratMs: List<Long>,
)

/**
 * Membaca riwayat dari buku kas tanpa menyimpan angka kedua: semua statistik dihitung ulang dari buku kas,
 * jadi ikut hilang saat "Hapus semua data" (BR-18) dan tidak bisa berselisih dengan saldo (BR-16).
 */
class SumberStatistik(
    private val dao: StatistikDao,
) {
    fun amatiRiwayat(): Flow<RiwayatBaca> = dao.amatiKejadian().map { susun(it) }

    internal fun susun(baris: List<BarisStatistik>): RiwayatBaca {
        val unit =
            baris.mapNotNull { b ->
                val mode =
                    when (b.alasan) {
                        ALASAN_SUARA -> ModeBaca.SUARA
                        ALASAN_TANPA_SUARA -> ModeBaca.TANPA_SUARA
                        else -> return@mapNotNull null
                    }
                val urutan = b.rujukan?.removePrefix(AWAL_RUJUKAN_UNIT)?.toIntOrNull() ?: return@mapNotNull null
                UnitSelesai(IdUnit(urutan), mode, b.waktuDindingMs)
            }
        return RiwayatBaca(unit, baris.filter { it.alasan == ALASAN_JEDA }.map { it.waktuDindingMs })
    }
}
