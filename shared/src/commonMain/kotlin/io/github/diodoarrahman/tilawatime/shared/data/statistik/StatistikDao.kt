package io.github.diodoarrahman.tilawatime.shared.data.statistik

import androidx.room3.Dao
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

/** Satu baris buku kas yang relevan untuk statistik: alasan, rujukan, dan jam dinding (hanya untuk tampilan). */
data class BarisStatistik(
    val alasan: String,
    val rujukan: String?,
    val waktuDindingMs: Long,
)

/**
 * Petugas baca-saja untuk statistik Beranda dan Progres. Sengaja terpisah dari DAO buku kas (milik M4):
 * hanya `SELECT`, tanpa tabel baru, jadi buku kas tetap append-only (BR-16, ADR-0006).
 */
@Dao
interface StatistikDao {
    /** Semua unit selesai (suara maupun tanpa suara) dan jeda darurat, berurutan, menyala ulang tiap ada baris baru. */
    @Query(
        "SELECT alasan, rujukan, waktuDindingMs FROM buku_kas " +
            "WHERE alasan IN ('UNIT_SELESAI_SUARA', 'UNIT_SELESAI_TANPA_SUARA', 'JEDA_DARURAT') ORDER BY id",
    )
    fun amatiKejadian(): Flow<List<BarisStatistik>>
}
