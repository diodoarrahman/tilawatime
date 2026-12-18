package io.github.diodoarrahman.tilawatime.shared.data.db

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

/** Laci daftar aplikasi diblokir. Berbeda dari buku kas, daftar ini boleh diubah pengguna kapan saja. */
@Dao
interface DaftarBlokirDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun tambah(entri: DaftarBlokirEntity)

    @Query("DELETE FROM daftar_blokir WHERE paket = :paket")
    suspend fun hapus(paket: String)

    @Query("SELECT * FROM daftar_blokir ORDER BY label COLLATE NOCASE")
    fun semua(): Flow<List<DaftarBlokirEntity>>
}
