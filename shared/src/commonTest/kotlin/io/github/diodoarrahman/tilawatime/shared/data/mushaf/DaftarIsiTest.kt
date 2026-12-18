package io.github.diodoarrahman.tilawatime.shared.data.mushaf

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class DaftarIsiTest {
    private fun jsonTiruan(
        jumlahSurat: Int = JUMLAH_SURAT,
        jumlahJuz: Int = JUMLAH_JUZ,
    ): String {
        val surat =
            (1..jumlahSurat).joinToString(
                ",",
            ) { """{"nomor":$it,"ayat":7,"arab":"arab$it","latin":"Latin-$it"}""" }
        val juz = (1..jumlahJuz).joinToString(",") { "[$it,1]" }
        return """{"format":1,"surat":[$surat],"juz":[$juz]}"""
    }

    @Test
    fun daftarIsiMembaca114SuratDan30Juz() {
        val daftar = DaftarIsi.baca(jsonTiruan())
        assertEquals(JUMLAH_SURAT, daftar.surat.size)
        assertEquals(Surat(2, 7, "arab2", "Latin-2"), daftar.surat[1])
        assertEquals(AwalJuz(30, 30, 1), daftar.juz.last())
    }

    @Test
    fun daftarIsiDenganJumlahSalahDitolak() {
        assertFailsWith<BundelMushafRusak> { DaftarIsi.baca(jsonTiruan(jumlahSurat = 113)) }
        assertFailsWith<BundelMushafRusak> { DaftarIsi.baca(jsonTiruan(jumlahJuz = 29)) }
        assertFailsWith<BundelMushafRusak> { DaftarIsi.baca("bukan json") }
    }
}
