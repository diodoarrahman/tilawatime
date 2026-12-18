package io.github.diodoarrahman.tilawatime.shared.data.statistik

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.IdUnit
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.ModeBaca
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

private const val WAKTU_A = 1_000L
private const val WAKTU_B = 2_000L
private const val WAKTU_C = 3_000L
private const val UNIT_A = 7
private const val UNIT_B = 8

class SumberStatistikTest {
    private fun sumber(vararg baris: BarisStatistik) =
        SumberStatistik(
            object : StatistikDao {
                override fun amatiKejadian() = flowOf(baris.toList())
            },
        )

    @Test
    fun br17UnitSuaraDanTanpaSuaraSamaSamaTercatatBerurutan() =
        runTest {
            val hasil =
                sumber(
                    BarisStatistik("UNIT_SELESAI_SUARA", "unit:$UNIT_A", WAKTU_A),
                    BarisStatistik("UNIT_SELESAI_TANPA_SUARA", "unit:$UNIT_B", WAKTU_B),
                ).amatiRiwayat().first()

            assertEquals(
                listOf(
                    UnitSelesai(IdUnit(UNIT_A), ModeBaca.SUARA, WAKTU_A),
                    UnitSelesai(IdUnit(UNIT_B), ModeBaca.TANPA_SUARA, WAKTU_B),
                ),
                hasil.unitSelesai,
            )
        }

    @Test
    fun jedaDaruratDipisahkanDariUnit() =
        runTest {
            val hasil =
                sumber(
                    BarisStatistik("JEDA_DARURAT", "com.contoh", WAKTU_C),
                    BarisStatistik("UNIT_SELESAI_SUARA", "unit:$UNIT_A", WAKTU_A),
                ).amatiRiwayat().first()

            assertEquals(listOf(WAKTU_C), hasil.jedaDaruratMs)
            assertEquals(1, hasil.unitSelesai.size)
        }

    @Test
    fun barisUnitDenganRujukanTakTerbacaDilewati() =
        runTest {
            val hasil = sumber(BarisStatistik("UNIT_SELESAI_SUARA", "rusak", WAKTU_A)).amatiRiwayat().first()

            assertEquals(emptyList(), hasil.unitSelesai)
        }
}
