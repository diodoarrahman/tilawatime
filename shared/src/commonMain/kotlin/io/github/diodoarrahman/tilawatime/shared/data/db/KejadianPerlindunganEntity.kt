package io.github.diodoarrahman.tilawatime.shared.data.db

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * Catatan kejadian "Perlindungan nonaktif" (BR-14): izin dicabut atau layanan penjaga mati.
 * Seperti buku kas, hanya bertambah.
 */
@Entity(tableName = "kejadian_perlindungan")
data class KejadianPerlindunganEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Kode tetap, mis. "IZIN_USAGE_DICABUT" atau "LAYANAN_MATI". */
    val jenis: String,
    /** Jam dinding, hanya untuk tampilan riwayat. */
    val waktuDindingMs: Long,
)
