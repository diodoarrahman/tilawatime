package io.github.diodoarrahman.tilawatime.shared.data.db

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

/**
 * Petugas yang boleh memakai laci buku kas. Sengaja HANYA bisa menambah dan membaca:
 * tidak ada `@Update` atau `@Delete` karena buku kas bersifat append-only (BR-16).
 */
@Dao
interface BukuKasDao {
    @Insert
    suspend fun tambah(entri: EntriBukuKasEntity): Long

    @Query("SELECT * FROM buku_kas ORDER BY id")
    fun semua(): Flow<List<EntriBukuKasEntity>>

    /** Jumlah seluruh baris, 0 bila kosong (BR-16). Dibatasi BR-03 oleh otak aturan, bukan di sini. */
    @Query("SELECT COALESCE(SUM(jumlahDetik), 0) FROM buku_kas")
    suspend fun jumlah(): Long

    /** Versi [jumlah] yang menyala ulang tiap ada baris baru. */
    @Query("SELECT COALESCE(SUM(jumlahDetik), 0) FROM buku_kas")
    fun jumlahMengalir(): Flow<Long>

    /** Baris terakhir dengan [alasan] dan [rujukan] tertentu, atau null (dasar BR-05). */
    @Query("SELECT * FROM buku_kas WHERE alasan = :alasan AND rujukan = :rujukan ORDER BY id DESC LIMIT 1")
    suspend fun terakhir(
        alasan: String,
        rujukan: String,
    ): EntriBukuKasEntity?

    /** Baris terakhir dengan [alasan] tertentu, yang terus diperbarui (dasar penanda, BR-06, BR-11). */
    @Query("SELECT * FROM buku_kas WHERE alasan = :alasan ORDER BY id DESC LIMIT 1")
    fun terakhirMengalir(alasan: String): Flow<EntriBukuKasEntity?>

    /** Sama dengan [terakhirMengalir] tetapi sekali baca. */
    @Query("SELECT * FROM buku_kas WHERE alasan = :alasan ORDER BY id DESC LIMIT 1")
    suspend fun terakhirDenganAlasan(alasan: String): EntriBukuKasEntity?

    /** Jam dinding semua baris dengan [alasan] tertentu (dasar BR-08 dan BR-17). */
    @Query("SELECT waktuDindingMs FROM buku_kas WHERE alasan = :alasan ORDER BY id")
    suspend fun waktuDinding(alasan: String): List<Long>
}
