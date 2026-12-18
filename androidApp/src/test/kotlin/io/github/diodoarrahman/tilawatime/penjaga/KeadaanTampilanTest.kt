package io.github.diodoarrahman.tilawatime.penjaga

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class KeadaanTampilanTest {
    private fun kejadian(
        jenis: JenisPeristiwa,
        paket: String? = null,
        waktu: Long,
    ) = PeristiwaPemakaian(jenis, paket, waktu)

    private val awal = KeadaanTampilan()

    @Test
    fun br07AplikasiMasukDepanTerbaca() {
        val hasil = awal.terapkan(listOf(kejadian(JenisPeristiwa.KE_DEPAN, "ig", 1)))
        assertEquals("ig", hasil.paketTampil)
    }

    @Test
    fun br07AplikasiDiLatarBelakangTidakTerbaca() {
        val hasil =
            awal.terapkan(
                listOf(
                    kejadian(JenisPeristiwa.KE_DEPAN, "ig", 1),
                    kejadian(JenisPeristiwa.KE_LATAR, "ig", 2),
                ),
            )
        assertNull(hasil.paketTampil)
    }

    @Test
    fun br07LayarMatiMembuatTidakAdaAplikasiTampil() {
        val hasil =
            awal.terapkan(
                listOf(
                    kejadian(JenisPeristiwa.KE_DEPAN, "ig", 1),
                    kejadian(JenisPeristiwa.LAYAR_MATI, null, 2),
                ),
            )
        assertNull(hasil.paketTampil)
        assertEquals("ig", hasil.paketDiDepan)
    }

    @Test
    fun br07LayarMenyalaLagiTanpaKunciMelanjutkanAplikasi() {
        val hasil =
            awal.terapkan(
                listOf(
                    kejadian(JenisPeristiwa.KE_DEPAN, "ig", 1),
                    kejadian(JenisPeristiwa.LAYAR_MATI, null, 2),
                    kejadian(JenisPeristiwa.LAYAR_MENYALA, null, 3),
                ),
            )
        assertEquals("ig", hasil.paketTampil)
    }

    @Test
    fun br07LayarKunciMenutupAplikasi() {
        val hasil =
            awal.terapkan(
                listOf(
                    kejadian(JenisPeristiwa.KE_DEPAN, "ig", 1),
                    kejadian(JenisPeristiwa.KUNCI_TAMPIL, null, 2),
                ),
            )
        assertNull(hasil.paketTampil)
    }

    @Test
    fun berpindahAplikasiMenggantiYangDiDepan() {
        val hasil =
            awal.terapkan(
                listOf(
                    kejadian(JenisPeristiwa.KE_DEPAN, "ig", 1),
                    kejadian(JenisPeristiwa.KE_LATAR, "ig", 2),
                    kejadian(JenisPeristiwa.KE_DEPAN, "tiktok", 2),
                ),
            )
        assertEquals("tiktok", hasil.paketTampil)
    }

    @Test
    fun kejadianLatarAplikasiLamaTidakMenghapusAplikasiBaru() {
        val hasil =
            awal.terapkan(
                listOf(
                    kejadian(JenisPeristiwa.KE_DEPAN, "tiktok", 5),
                    kejadian(JenisPeristiwa.KE_LATAR, "ig", 6),
                ),
            )
        assertEquals("tiktok", hasil.paketTampil)
    }

    @Test
    fun kejadianTidakBerurutanDiurutkanDariWaktu() {
        val hasil =
            awal.terapkan(
                listOf(
                    kejadian(JenisPeristiwa.KE_LATAR, "ig", 2),
                    kejadian(JenisPeristiwa.KE_DEPAN, "ig", 1),
                ),
            )
        assertNull(hasil.paketTampil)
    }

    @Test
    fun membacaKejadianSamaDuaKaliMenghasilkanKeadaanSama() {
        val daftar =
            listOf(
                kejadian(JenisPeristiwa.KE_DEPAN, "ig", 1),
                kejadian(JenisPeristiwa.KE_LATAR, "ig", 2),
                kejadian(JenisPeristiwa.KE_DEPAN, "tiktok", 3),
            )
        assertEquals(awal.terapkan(daftar), awal.terapkan(daftar).terapkan(daftar))
    }

    @Test
    fun br12JamDindingDimundurkanJendelaBacaDimulaiUlang() {
        val sekarang = 1_000_000L
        val jendelaMaks = 60_000L
        val terakhirDiMasaDepan = sekarang + 3_600_000L
        assertEquals(sekarang - jendelaMaks, JendelaBaca.awal(terakhirDiMasaDepan, sekarang, jendelaMaks))
    }

    @Test
    fun jendelaBacaNormalMundurSedikitUntukTumpangTindih() {
        val sekarang = 1_000_000L
        val terakhir = sekarang - 1_000L
        assertEquals(terakhir - JendelaBaca.TUMPANG_TINDIH_MS, JendelaBaca.awal(terakhir, sekarang, 60_000L))
    }

    @Test
    fun jendelaBacaPertamaMemakaiJendelaMaksimum() {
        assertEquals(940_000L, JendelaBaca.awal(null, 1_000_000L, 60_000L))
    }

    @Test
    fun jendelaBacaTidakMelewatiBatasMaksimum() {
        assertEquals(940_000L, JendelaBaca.awal(100_000L, 1_000_000L, 60_000L))
    }
}
