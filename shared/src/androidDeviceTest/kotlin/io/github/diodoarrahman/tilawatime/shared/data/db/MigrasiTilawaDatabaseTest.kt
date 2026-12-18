package io.github.diodoarrahman.tilawatime.shared.data.db

import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

private const val NAMA_BERKAS_UJI = "uji-migrasi.db"
private const val VERSI_AWAL = 1
private const val VERSI_M6 = 2
private const val VERSI_M7 = 3
private const val DETIK_CONTOH = 600

/**
 * Test migrasi (SPEC L-06): buat database versi lama, isi data, naikkan versi, lalu pastikan data lama selamat
 * dan skema baru cocok dengan file skema JSON. Berjalan di emulator/HP:
 * `./gradlew :shared:connectedAndroidDeviceTest`.
 */
class MigrasiTilawaDatabaseTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    @get:Rule
    val helper =
        MigrationTestHelper(
            instrumentation = instrumentation,
            file = instrumentation.targetContext.getDatabasePath(NAMA_BERKAS_UJI),
            driver = BundledSQLiteDriver(),
            databaseClass = TilawaDatabase::class,
        )

    @BeforeTest
    fun bersihkan() {
        instrumentation.targetContext.deleteDatabase(NAMA_BERKAS_UJI)
    }

    @Test
    fun migrasiV1keV2MempertahankanBukuKasDanMenambahTabelM6() =
        runTest {
            helper.createDatabase(VERSI_AWAL).use { lama ->
                lama.execSQL(
                    "INSERT INTO buku_kas (jumlahDetik, alasan, rujukan, waktuDindingMs, waktuMonotonikMs) " +
                        "VALUES ($DETIK_CONTOH, 'UNIT_SELESAI', NULL, 0, 0)",
                )
            }

            helper.runMigrationsAndValidate(VERSI_M6, emptyList()).use { baru ->
                baru.prepare("SELECT jumlahDetik FROM buku_kas").use { stmt ->
                    assertEquals(true, stmt.step())
                    assertEquals(DETIK_CONTOH.toLong(), stmt.getLong(0))
                }
                baru.execSQL("INSERT INTO daftar_blokir (paket, label, dipilihPadaMs) VALUES ('a.b', 'A', 0)")
                baru.execSQL("INSERT INTO kejadian_perlindungan (jenis, waktuDindingMs) VALUES ('LAYANAN_MATI', 0)")
            }
        }

    @Test
    fun migrasiV2keV3MempertahankanDataLamaDanMenambahTabelPengaturan() =
        runTest {
            helper.createDatabase(VERSI_M6).use { lama ->
                lama.execSQL(
                    "INSERT INTO buku_kas (jumlahDetik, alasan, rujukan, waktuDindingMs, waktuMonotonikMs) " +
                        "VALUES ($DETIK_CONTOH, 'UNIT_SELESAI_SUARA', 'unit:1', 0, 0)",
                )
                lama.execSQL("INSERT INTO daftar_blokir (paket, label, dipilihPadaMs) VALUES ('a.b', 'A', 0)")
            }

            helper.runMigrationsAndValidate(VERSI_M7, emptyList()).use { baru ->
                baru.prepare("SELECT jumlahDetik FROM buku_kas").use { stmt ->
                    assertEquals(true, stmt.step())
                    assertEquals(DETIK_CONTOH.toLong(), stmt.getLong(0))
                }
                baru.prepare("SELECT paket FROM daftar_blokir").use { stmt ->
                    assertEquals(true, stmt.step())
                    assertEquals("a.b", stmt.getText(0))
                }
                baru.execSQL(
                    "INSERT INTO pengaturan (id, menitBerlaku, menitTertunda, hariTertundaBerlaku, " +
                        "onboardingSelesai, analitikSetuju, crashSetuju) VALUES (1, 10, NULL, 0, 0, 0, 0)",
                )
            }
        }
}
