package io.github.diodoarrahman.tilawatime.ui.tanpasuara

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.HasilUnit
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.IdUnit
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.ModeBaca
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Momen
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.PencatatSaldo
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private const val UNIT_UJI = 7
private const val DETIK_LIMA_MENIT = 300L

/** Pencatat palsu yang mengingat panggilan terakhir dan mengembalikan [hasil] yang ditentukan test. */
private class PencatatPalsu(
    private val hasil: HasilUnit,
) : PencatatSaldo {
    var unit: IdUnit? = null
    var mode: ModeBaca? = null
    var mulai: Momen? = null
    var selesai: Momen? = null

    override suspend fun catatUnitSelesai(
        unit: IdUnit,
        mode: ModeBaca,
        mulai: Momen,
        selesai: Momen,
    ): HasilUnit {
        this.unit = unit
        this.mode = mode
        this.mulai = mulai
        this.selesai = selesai
        return hasil
    }

    override suspend fun catatPemakaian(
        paket: String,
        mulai: Momen,
        selesai: Momen,
    ) = Unit
}

class TanpaSuaraTest {
    @Test
    fun br10br11HasilUnitTanpaSuaraDiteruskanApaAdanyaDenganModeTanpaSuara() =
        runTest {
            val hasilKontrak = HasilUnit.Bertambah(DETIK_LIMA_MENIT, terpotongBatas = false)
            val pencatat = PencatatPalsu(hasilKontrak)
            val mulai = Momen(dindingMs = 1L, monotonikMs = 2L)
            val selesai = Momen(dindingMs = 3L, monotonikMs = 4L)

            val hasil = selesaikanUnitTanpaSuara(pencatat, IdUnit(UNIT_UJI), mulai, selesai)

            assertEquals(hasilKontrak, hasil)
            assertEquals(ModeBaca.TANPA_SUARA, pencatat.mode)
            assertEquals(IdUnit(UNIT_UJI), pencatat.unit)
            assertEquals(mulai, pencatat.mulai)
            assertEquals(selesai, pencatat.selesai)
        }

    @Test
    fun br10AlasanTidakBertambahDariKontrakDiteruskanTanpaDiubah() =
        runTest {
            val pencatat = PencatatPalsu(HasilUnit.BelumMencapaiWaktuMinimal)

            val hasil = selesaikanUnitTanpaSuara(pencatat, IdUnit(1), Momen(0, 0), Momen(0, 0))

            assertEquals(HasilUnit.BelumMencapaiWaktuMinimal, hasil)
        }

    @Test
    fun br10br12SisaDetikHitungMundurDariJamMonotonikDibulatkanKeAtas() {
        val mulai = Momen(dindingMs = 999_999L, monotonikMs = 10_000L)

        assertEquals(30L, sisaDetikMinimal(mulai, Momen(dindingMs = 0L, monotonikMs = 10_000L)))
        assertEquals(30L, sisaDetikMinimal(mulai, Momen(dindingMs = 0L, monotonikMs = 10_001L)))
        assertEquals(29L, sisaDetikMinimal(mulai, Momen(dindingMs = 0L, monotonikMs = 11_000L)))
        assertEquals(0L, sisaDetikMinimal(mulai, Momen(dindingMs = 0L, monotonikMs = 40_000L)))
        assertEquals(0L, sisaDetikMinimal(mulai, Momen(dindingMs = 0L, monotonikMs = 99_000L)))
    }

    @Test
    fun br10TeksHasilMenyebutMenitAtauAlasanNol() {
        assertEquals("+5 menit", TeksTanpaSuara.hasil(HasilUnit.Bertambah(DETIK_LIMA_MENIT, false)))
        assertEquals("+2 menit 30 detik", TeksTanpaSuara.hasil(HasilUnit.Bertambah(150L, false)))
        assertTrue("saldo penuh" in TeksTanpaSuara.hasil(HasilUnit.Bertambah(DETIK_LIMA_MENIT, true)))
        assertTrue("+0 menit" in TeksTanpaSuara.hasil(HasilUnit.BelumMencapaiWaktuMinimal))
        assertTrue("+0 menit" in TeksTanpaSuara.hasil(HasilUnit.SudahDibacaDalam24Jam))
    }

    @Test
    fun adaLimaDzikirDenganTeksArabLatinDanArti() {
        assertEquals(5, TeksDzikir.DAFTAR.size)
        TeksDzikir.DAFTAR.forEach {
            assertTrue(it.arab.isNotBlank() && it.latin.isNotBlank() && it.arti.isNotBlank())
        }
    }
}
