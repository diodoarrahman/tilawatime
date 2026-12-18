package io.github.diodoarrahman.tilawatime.shared.domain.aturan

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.HasilUnit
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.IdUnit
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.ModeBaca
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Momen
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BolehTambahMenitTest {
    private val jam = 3_600_000L
    private val minimalMs = 10_000L

    /** Jam dinding dan monotonik berjalan seirama dari titik awal masing-masing. */
    private fun momen(
        dindingMs: Long,
        monotonikMs: Long = dindingMs,
    ) = Momen(dindingMs, monotonikMs)

    private fun bacaan(
        unit: Int,
        mode: ModeBaca = ModeBaca.SUARA,
        selesai: Momen = momen(100 * jam),
        durasiMs: Long = 60_000,
    ) = BacaanUnit(
        unit = IdUnit(unit),
        mode = mode,
        mulai = selesai.copy(monotonikMs = selesai.monotonikMs - durasiMs),
        selesai = selesai,
    )

    private fun keputusan(
        bacaan: BacaanUnit,
        penanda: Int = bacaan.unit.urutan,
        terakhir: Momen? = null,
    ) = alasanTidakBertambah(bacaan, KeadaanBaca(IdUnit(penanda), terakhir), minimalMs)

    @Test
    fun br05UlangDalam24JamTidakMenambah() {
        val pagi = momen(8 * jam)
        assertEquals(HasilUnit.SudahDibacaDalam24Jam, keputusan(bacaan(1, selesai = momen(20 * jam)), terakhir = pagi))
    }

    @Test
    fun br05SetelahLewat24JamBolehLagi() {
        val pagi = momen(8 * jam)
        assertNull(keputusan(bacaan(1, selesai = momen(32 * jam + 60_000)), terakhir = pagi))
    }

    @Test
    fun br05TepatDi24JamSudahBoleh() {
        assertTrue(sudahLewat24Jam(momen(0), momen(JENDELA_ULANG_MS)))
        assertFalse(sudahLewat24Jam(momen(0), momen(JENDELA_ULANG_MS - 1)))
    }

    @Test
    fun br05MelintasiRestartMemakaiJamDinding() {
        val sebelum = Momen(dindingMs = 8 * jam, monotonikMs = 500 * jam)
        // restart: monotonik kembali kecil, dinding lanjut
        val duaPuluhJam = Momen(dindingMs = 28 * jam, monotonikMs = 2 * jam)
        val duaPuluhEmpatJam = Momen(dindingMs = 32 * jam, monotonikMs = 6 * jam)

        assertFalse(sudahLewat24Jam(sebelum, duaPuluhJam))
        assertTrue(sudahLewat24Jam(sebelum, duaPuluhEmpatJam))
    }

    @Test
    fun br05SetelahRestartJamDindingMundurTidakMembukaUlang() {
        val sebelum = Momen(dindingMs = 8 * jam, monotonikMs = 500 * jam)
        val mundur = Momen(dindingMs = 1 * jam, monotonikMs = 1 * jam)

        assertFalse(sudahLewat24Jam(sebelum, mundur))
    }

    @Test
    fun br12MemundurkanJamDindingTidakMembukaUlangBr05() {
        val pagi = Momen(dindingMs = 8 * jam, monotonikMs = 8 * jam)
        // 12 jam nyata berlalu, tetapi pengguna memundurkan jam dinding 1 jam di tengah
        val sekarang = Momen(dindingMs = 19 * jam, monotonikMs = 20 * jam)

        assertFalse(sudahLewat24Jam(pagi, sekarang))
    }

    @Test
    fun br12MemajukanJamDindingTidakMembukaUlangBr05TanpaRestart() {
        val pagi = Momen(dindingMs = 8 * jam, monotonikMs = 8 * jam)
        val sekarang = Momen(dindingMs = 40 * jam, monotonikMs = 9 * jam)

        assertFalse(sudahLewat24Jam(pagi, sekarang))
    }

    @Test
    fun br06SuaraDiUnitPenandaBolehMenambah() {
        assertNull(keputusan(bacaan(3), penanda = 3))
    }

    @Test
    fun br06SuaraBukanDiUnitPenandaTidakMenambah() {
        assertEquals(HasilUnit.BukanUnitDiPenanda, keputusan(bacaan(5), penanda = 3))
        assertEquals(HasilUnit.BukanUnitDiPenanda, keputusan(bacaan(2), penanda = 3))
    }

    @Test
    fun br06TanpaSuaraTidakTerikatPenandaTilawah() {
        assertNull(keputusan(bacaan(5, mode = ModeBaca.TANPA_SUARA), penanda = 3))
    }

    @Test
    fun br10TanpaSuaraSebelumWaktuMinimalTidakMenambah() {
        val cepat = bacaan(1, mode = ModeBaca.TANPA_SUARA, durasiMs = minimalMs - 1)
        assertEquals(HasilUnit.BelumMencapaiWaktuMinimal, keputusan(cepat))
        assertNull(keputusan(bacaan(1, mode = ModeBaca.TANPA_SUARA, durasiMs = minimalMs)))
    }

    @Test
    fun br10SuaraTidakKenaWaktuMinimalTanpaSuara() {
        assertNull(keputusan(bacaan(1, durasiMs = 1)))
    }

    @Test
    fun br11TanpaSuaraTidakMenggeserPenandaTilawah() {
        val awal = PenandaBaca(tilawah = IdUnit(3), tanpaSuara = IdUnit(1))
        val akhir = awal.setelahSelesai(IdUnit(1), ModeBaca.TANPA_SUARA)

        assertEquals(IdUnit(3), akhir.tilawah)
        assertEquals(IdUnit(2), akhir.tanpaSuara)
    }

    @Test
    fun br11SuaraTidakMenggeserPenandaTanpaSuara() {
        val awal = PenandaBaca(tilawah = IdUnit(3), tanpaSuara = IdUnit(1))
        val akhir = awal.setelahSelesai(IdUnit(3), ModeBaca.SUARA)

        assertEquals(IdUnit(4), akhir.tilawah)
        assertEquals(IdUnit(1), akhir.tanpaSuara)
    }

    @Test
    fun br22UnitTerakhirMengembalikanPenandaKeUnitPertama() {
        assertEquals(IdUnit(1), unitSetelah(IdUnit(3), jumlahUnit = 3))
        assertEquals(IdUnit(3), unitSetelah(IdUnit(2), jumlahUnit = 3))
        assertEquals(IdUnit(4), unitSetelah(IdUnit(3), jumlahUnit = null))
    }

    @Test
    fun br22HanyaBacaanBersuaraDiUnitTerakhirDianggapKhatam() {
        assertTrue(khatam(IdUnit(3), ModeBaca.SUARA, jumlahUnit = 3))
        assertFalse(khatam(IdUnit(2), ModeBaca.SUARA, jumlahUnit = 3))
        assertFalse(khatam(IdUnit(3), ModeBaca.TANPA_SUARA, jumlahUnit = 3))
    }

    @Test
    fun br22KhatamTidakMenggeserPenandaTanpaSuara() {
        val awal = PenandaBaca(tilawah = IdUnit(3), tanpaSuara = IdUnit(2))
        val akhir = awal.setelahSelesai(IdUnit(3), ModeBaca.SUARA, jumlahUnit = 3)

        assertEquals(IdUnit(1), akhir.tilawah)
        assertEquals(IdUnit(2), akhir.tanpaSuara)
    }
}
