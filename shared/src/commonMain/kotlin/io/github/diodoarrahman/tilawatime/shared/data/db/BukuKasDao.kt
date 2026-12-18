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
}
