package io.github.diodoarrahman.tilawatime.shared.data.db

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

/** Hanya menambah dan membaca: catatan kejadian tidak diubah (BR-14). */
@Dao
interface KejadianPerlindunganDao {
    @Insert
    suspend fun tambah(entri: KejadianPerlindunganEntity): Long

    @Query("SELECT * FROM kejadian_perlindungan ORDER BY id")
    fun semua(): Flow<List<KejadianPerlindunganEntity>>
}
