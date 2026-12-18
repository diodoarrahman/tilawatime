package io.github.diodoarrahman.tilawatime.shared.data.pengaturan

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

/** Petugas laci pengaturan: membaca satu baris dan menimpanya. */
@Dao
interface PengaturanDao {
    @Query("SELECT * FROM pengaturan WHERE id = $ID_BARIS_PENGATURAN")
    suspend fun ambil(): PengaturanEntity?

    /** Versi [ambil] yang menyala ulang tiap pengaturan berubah. */
    @Query("SELECT * FROM pengaturan WHERE id = $ID_BARIS_PENGATURAN")
    fun amati(): Flow<PengaturanEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun simpan(pengaturan: PengaturanEntity)
}
