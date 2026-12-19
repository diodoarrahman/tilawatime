package io.github.diodoarrahman.tilawatime.ui.tentang

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TentangTest {
    @Test
    fun br20TautanTanzilDanStatusTashihTersedia() {
        assertEquals("https://tanzil.net", TeksTentang.TAUTAN_TANZIL)
        assertTrue("tanzil.net" in TeksTentang.STATUS_TASHIH)
        assertTrue("LPMQ" in TeksTentang.STATUS_TASHIH)
        assertTrue("laporkan" in TeksTentang.STATUS_TASHIH)
    }

    @Test
    fun br20SetiapPustakaPunyaNamaLisensiDanTautan() {
        assertTrue(DAFTAR_PUSTAKA.isNotEmpty())
        DAFTAR_PUSTAKA.forEach {
            assertTrue(it.nama.isNotBlank() && it.lisensi.isNotBlank() && it.tautan.startsWith("https://"))
        }
    }

    @Test
    fun br20TombolLaporTersembunyiSelamaAlamatKosong() {
        assertNull(tautanLapor())
        assertNull(tautanLapor(konteks = "Halaman 2", alamat = "  "))
    }

    @Test
    fun br20TautanLaporMemuatSubjekDanKonteksTerenkode() {
        val tautan = tautanLapor(konteks = "Halaman 2, 2:5", alamat = "lapor@contoh.id")

        assertEquals(
            "mailto:lapor@contoh.id?subject=Kesalahan%20teks%20TilawaTime&body=Halaman%202%2C%202%3A5",
            tautan,
        )
    }

    @Test
    fun br20TautanLaporDariPengaturanBerisiKosong() {
        assertEquals(
            "mailto:lapor@contoh.id?subject=Kesalahan%20teks%20TilawaTime&body=",
            tautanLapor(alamat = "lapor@contoh.id"),
        )
    }

    @Test
    fun enkodeUriMengenkodeHurufNonAscii() {
        assertEquals("%C3%A9", enkodeUri("é"))
    }
}
