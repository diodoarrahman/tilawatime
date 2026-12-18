package io.github.diodoarrahman.tilawatime.shared.data.sementara

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.HasilUnit
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.IdUnit
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.ModeBaca
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Momen
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Saldo
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

class SaldoDiMemoriTest {
    private fun momen(monotonikMs: Long) = Momen(dindingMs = 0, monotonikMs = monotonikMs)

    @Test
    fun unitSelesaiMenambahSaldoDanMenggeserPenandaSesuaiMode() =
        runTest {
            val saldo = SaldoDiMemori()

            val hasil = saldo.catatUnitSelesai(IdUnit(1), ModeBaca.SUARA, momen(0), momen(1))

            assertEquals(HasilUnit.Bertambah(600, terpotongBatas = false), hasil)
            assertEquals(Saldo(600), saldo.saldo.first())
            assertEquals(IdUnit(2), saldo.penandaTilawah.first())
            assertEquals(IdUnit(1), saldo.penandaTanpaSuara.first())
        }

    @Test
    fun pemakaianMengurangiSaldoDariSelisihMonotonik() =
        runTest {
            val saldo = SaldoDiMemori()
            saldo.catatUnitSelesai(IdUnit(1), ModeBaca.SUARA, momen(0), momen(1))

            saldo.catatPemakaian("com.contoh", momen(10_000), momen(70_000))

            assertEquals(Saldo(540), saldo.saldo.first())
        }

    @Test
    fun saldoTidakPernahDiBawahNol() =
        runTest {
            val saldo = SaldoDiMemori()

            saldo.catatPemakaian("com.contoh", momen(0), momen(60_000))

            assertEquals(Saldo(0), saldo.saldo.first())
        }

    @Test
    fun jedaSelamaTigaPuluhDetikDanTercatat() =
        runTest {
            val saldo = SaldoDiMemori()

            saldo.catatJeda("com.contoh")

            assertEquals(30.seconds, saldo.hitungMundurBerikutnya())
            assertEquals(listOf("com.contoh"), saldo.jedaTercatat)
        }
}
