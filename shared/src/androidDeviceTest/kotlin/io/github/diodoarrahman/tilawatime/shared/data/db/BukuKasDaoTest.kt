package io.github.diodoarrahman.tilawatime.shared.data.db

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

private const val MASUK_DETIK = 600L
private const val KELUAR_DETIK = -60L

/**
 * Test ini berjalan di emulator/HP (bukan di laptop) supaya memakai SQLite Android yang asli.
 * Jalankan: `./gradlew :shared:connectedAndroidDeviceTest` (emulator harus menyala).
 */
class BukuKasDaoTest {
    private lateinit var db: TilawaDatabase

    @BeforeTest
    fun siapkanDatabaseDiMemori() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db =
            Room
                .inMemoryDatabaseBuilder<TilawaDatabase>(context)
                .setDriver(BundledSQLiteDriver())
                .setQueryCoroutineContext(Dispatchers.Unconfined)
                .build()
    }

    @AfterTest
    fun tutupDatabase() {
        db.close()
    }

    private fun entri(
        jumlahDetik: Long,
        alasan: String,
    ) = EntriBukuKasEntity(
        jumlahDetik = jumlahDetik,
        alasan = alasan,
        rujukan = null,
        waktuDindingMs = 0,
        waktuMonotonikMs = 0,
    )

    @Test
    fun br16EntriBukuKasTercatatBerurutan() =
        runTest {
            val dao = db.bukuKasDao()

            dao.tambah(entri(jumlahDetik = MASUK_DETIK, alasan = "UNIT_SELESAI"))
            dao.tambah(entri(jumlahDetik = KELUAR_DETIK, alasan = "PAKAI_APP"))

            val semua = dao.semua().first()
            assertEquals(listOf(1L, 2L), semua.map { it.id })
            assertEquals(listOf(MASUK_DETIK, KELUAR_DETIK), semua.map { it.jumlahDetik })
            assertEquals(listOf("UNIT_SELESAI", "PAKAI_APP"), semua.map { it.alasan })
        }
}
