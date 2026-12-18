package io.github.diodoarrahman.tilawatime.shared.data.db

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * Satu baris buku kas saldo (ADR-0006, BR-16): analogi satu baris di buku tabungan.
 * Baris yang sudah ditulis tidak pernah diubah atau dihapus.
 *
 * Cara menghitung saldo dari baris-baris ini = otak aturan (M4), bukan di sini.
 */
@Entity(tableName = "buku_kas")
data class EntriBukuKasEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Positif = masuk, negatif = keluar. Satuan detik supaya pemakaian 2 menit 40 detik tercatat tepat. */
    val jumlahDetik: Long,
    /** Kode tetap alasan perubahan, mis. "UNIT_SELESAI" atau "PAKAI_APP". */
    val alasan: String,
    /** Rujukan ke unit/sesi terkait, bila ada. */
    val rujukan: String?,
    /** Jam dinding: hanya untuk tampilan riwayat. Jangan dipakai menghitung durasi. */
    val waktuDindingMs: Long,
    /** `elapsedRealtime`: jam monotonik untuk menghitung durasi (BR-12). */
    val waktuMonotonikMs: Long,
)
