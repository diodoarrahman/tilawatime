package io.github.diodoarrahman.tilawatime.shared.verifikasi

import io.github.diodoarrahman.tilawatime.shared.data.mushaf.Ayat
import io.github.diodoarrahman.tilawatime.shared.data.mushaf.UnitBaca
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.IdUnit
import kotlin.test.Test
import kotlin.test.assertEquals

class PemetaanPermintaanTest {
    private fun unit(vararg ayat: Ayat) = UnitBaca(IdUnit(7), halaman = 3, ayat = ayat.toList())

    @Test
    fun br06PermintaanMembawaIdUnitDanUrutanAyat() {
        val hasil = unit(Ayat(3, 1, "a b"), Ayat(3, 2, "c d e")).keBahanPeriksa()
        assertEquals(IdUnit(7), hasil.unit)
        assertEquals(listOf(3 to 1, 3 to 2), hasil.ayat.map { it.surat to it.nomor })
    }

    @Test
    fun br21BasmalahTempelanDiAyatPertamaTidakDimintaDibaca() {
        // Surat 2 ayat 1: empat kata pertama adalah basmalah tempelan Tanzil (ADR-0013 poin 6).
        val hasil = unit(Ayat(2, 1, "b1 b2 b3 b4 k1 k2")).keBahanPeriksa()
        assertEquals(listOf("k1", "k2"), hasil.ayat.single().kata)
    }

    @Test
    fun br21BasmalahAlFatihahAyatSatuTetapWajibDibaca() {
        val hasil = unit(Ayat(1, 1, "b1 b2 b3 b4")).keBahanPeriksa()
        assertEquals(listOf("b1", "b2", "b3", "b4"), hasil.ayat.single().kata)
    }

    @Test
    fun tokenTanpaHurufSepertiTandaAyatTidakDimintaDibaca() {
        val hasil = unit(Ayat(3, 5, "a b ۝٥ c")).keBahanPeriksa()
        assertEquals(listOf("a", "b", "c"), hasil.ayat.single().kata)
    }

    @Test
    fun l07KataDiteruskanApaAdanyaTanpaDiubah() {
        val asli = "kataPertama kataKedua"
        assertEquals(
            asli.split(" "),
            unit(Ayat(3, 2, asli))
                .keBahanPeriksa()
                .ayat
                .single()
                .kata,
        )
    }
}
