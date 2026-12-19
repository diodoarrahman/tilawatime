package io.github.diodoarrahman.tilawatime.shared.data.pengaturan

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import io.github.diodoarrahman.tilawatime.shared.data.db.DaftarBlokirEntity
import io.github.diodoarrahman.tilawatime.shared.data.db.EntriBukuKasEntity
import io.github.diodoarrahman.tilawatime.shared.data.db.TilawaDatabase
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.ZonaWaktu
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Momen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private const val DETIK_CONTOH = 600L
private const val MENIT_PILIHAN = 15

/** Test BR-18 di emulator/HP (SQLite Android asli): `./gradlew :shared:connectedAndroidDeviceTest`. */
class HapusSemuaDataTest {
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

    @Test
    fun br18SetelahHapusBukuKasDaftarBlokirDanPengaturanKosongDanOnboardingBelum() =
        runTest {
            val simpanan = PenyimpananPengaturan(db.pengaturanDao(), { Momen(0L, 0L) }, ZonaWaktu { 0L })
            db.bukuKasDao().tambah(
                EntriBukuKasEntity(
                    jumlahDetik = DETIK_CONTOH,
                    alasan = "UNIT_SELESAI_SUARA",
                    rujukan = "unit:1",
                    waktuDindingMs = 0,
                    waktuMonotonikMs = 0,
                ),
            )
            db.daftarBlokirDao().tambah(DaftarBlokirEntity("a.b", "A", 0))
            simpanan.tandaiOnboardingSelesai()
            simpanan.setAnalitikSetuju(true)
            simpanan.ubahMenitPerUnit(MENIT_PILIHAN)
            var penjagaDihentikan = false

            HapusSemuaData(db) { penjagaDihentikan = true }.jalankan()

            assertTrue(penjagaDihentikan)
            assertEquals(0L, db.bukuKasDao().jumlah())
            assertTrue(
                db
                    .bukuKasDao()
                    .semua()
                    .first()
                    .isEmpty(),
            )
            assertTrue(
                db
                    .daftarBlokirDao()
                    .semua()
                    .first()
                    .isEmpty(),
            )
            val sesudah = simpanan.muat()
            assertFalse(sesudah.onboardingSelesai)
            assertFalse(sesudah.analitikSetuju)
            assertEquals(null, sesudah.menitTertunda)
        }
}
