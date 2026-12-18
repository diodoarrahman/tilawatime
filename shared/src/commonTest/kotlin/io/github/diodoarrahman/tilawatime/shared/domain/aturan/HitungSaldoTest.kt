package io.github.diodoarrahman.tilawatime.shared.domain.aturan

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Saldo
import kotlin.test.Test
import kotlin.test.assertEquals

class HitungSaldoTest {
    private fun menit(n: Long) = n * 60

    @Test
    fun br16SaldoAdalahJumlahSeluruhBaris() {
        assertEquals(Saldo(menit(7)), saldoDari(listOf(menit(10), -menit(3))))
        assertEquals(Saldo(0), saldoDari(emptyList()))
    }

    @Test
    fun br03SaldoTidakMelebihi120Menit() {
        val hasil = hitungPenambahan(Saldo(menit(115)), menit(10))

        assertEquals(menit(5), hasil.detikDicatat)
        assertEquals(true, hasil.terpotong)
        assertEquals(Saldo(menit(120)), saldoDari(listOf(menit(115), hasil.detikDicatat)))
    }

    @Test
    fun br03TepatDiBatasTidakDianggapTerpotong() {
        val hasil = hitungPenambahan(Saldo(menit(110)), menit(10))

        assertEquals(menit(10), hasil.detikDicatat)
        assertEquals(false, hasil.terpotong)
    }

    @Test
    fun br03SaldoPenuhMenolakSemuaPenambahan() {
        val hasil = hitungPenambahan(Saldo(menit(120)), menit(10))

        assertEquals(0L, hasil.detikDicatat)
        assertEquals(true, hasil.terpotong)
    }

    @Test
    fun br03JaringPengamanMemotongJumlahBarisYangMelebihiBatas() {
        assertEquals(Saldo(menit(120)), saldoDari(listOf(menit(100), menit(50))))
    }

    @Test
    fun br16PenguranganTidakMembuatSaldoNegatif() {
        assertEquals(menit(2), hitungPengurangan(Saldo(menit(2)), menit(5)))
        assertEquals(menit(1), hitungPengurangan(Saldo(menit(2)), menit(1)))
        assertEquals(0L, hitungPengurangan(Saldo(0), menit(1)))
    }
}
