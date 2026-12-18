package io.github.diodoarrahman.tilawatime.shared.domain.aturan

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class JedaDaruratAturanTest {
    private val wib = ZonaWaktu { 7 * 3_600_000L }
    private val jam = 3_600_000L

    /** Epoch ms untuk hari lokal [hari] (WIB) pada jam lokal [jamLokal]. */
    private fun waktuWib(
        hari: Long,
        jamLokal: Double,
    ): Long = hari * 86_400_000L - 7 * jam + (jamLokal * jam).toLong()

    @Test
    fun br08HitungMundurMenggandaTiapPemakaian() {
        assertEquals(30.seconds, hitungMundurJeda(0))
        assertEquals(1.minutes, hitungMundurJeda(1))
        assertEquals(2.minutes, hitungMundurJeda(2))
        assertEquals(4.minutes, hitungMundurJeda(3))
    }

    @Test
    fun br08PemakaianKeTigaMenunggu2Menit() {
        val jeda = listOf(waktuWib(100, 8.0), waktuWib(100, 9.0))

        assertEquals(2, jumlahJedaHariIni(jeda, waktuWib(100, 10.0), wib))
        assertEquals(2.minutes, hitungMundurJeda(jumlahJedaHariIni(jeda, waktuWib(100, 10.0), wib)))
    }

    @Test
    fun br08BesoknyaKembali30Detik() {
        val jeda = listOf(waktuWib(100, 8.0), waktuWib(100, 9.0), waktuWib(100, 23.0))

        assertEquals(30.seconds, hitungMundurJeda(jumlahJedaHariIni(jeda, waktuWib(101, 8.0), wib)))
    }

    @Test
    fun br08HitunganKembaliTepatPukul0000Lokal() {
        val jeda = listOf(waktuWib(100, 23.99))

        assertEquals(1, jumlahJedaHariIni(jeda, waktuWib(100, 23.999), wib))
        assertEquals(0, jumlahJedaHariIni(jeda, waktuWib(101, 0.0), wib))
    }

    @Test
    fun br08PenggandaanTidakMeluapWalauSangatBanyak() {
        assertEquals(hitungMundurJeda(20), hitungMundurJeda(10_000))
        assertEquals(30.seconds, hitungMundurJeda(-1))
    }

    @Test
    fun br08LamaJedaBerlaku5Menit() {
        assertEquals(300L, LAMA_JEDA_DARURAT_DETIK)
    }

    @Test
    fun hariLokalMengikutiZonaDanBenarSebelum1970() {
        assertEquals(0L, hariLokal(0L, ZonaWaktu { 0L }))
        assertEquals(-1L, hariLokal(-1L, ZonaWaktu { 0L }))
        assertEquals(1L, hariLokal(17 * jam + 1, wib))
        assertEquals(0L, hariLokal(17 * jam - 1, wib))
    }
}
