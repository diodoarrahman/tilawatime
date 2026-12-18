package io.github.diodoarrahman.tilawatime.shared.verifikasi.pencocok

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Contoh diambil dari tools/asr-test/tests/test_text.py supaya Kotlin dan Python sepakat. */
class NormalisasiArabTest {
    private fun kerangka(teks: String) = kataKerangka(teks).joinToString(" ")

    @Test
    fun harakatDanTandaWaqafDibuang() {
        assertEquals(kerangka("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"), kerangka("بسم الله الرحمن الرحيم"))
    }

    @Test
    fun ejaanUtsmaniDanImlaiDianggapSama() {
        assertEquals(kerangka("السموت"), kerangka("السماوات"))
        assertEquals(kerangka("الرحمن"), kerangka("الرحمٰن"))
    }

    @Test
    fun variasiHurufDisatukan() {
        assertEquals(kerangka("رحمة"), kerangka("رحمه"))
        assertEquals(kerangka("هدى"), kerangka("هدي"))
        assertEquals(kerangka("يؤمنون"), kerangka("يومنون"))
    }

    @Test
    fun tandaAyatDanAngkaMenjadiPemisahBukanKata() {
        assertEquals(listOf("قل", "هو"), kataKerangka("قُلْ ۝١ هُوَ"))
    }

    @Test
    fun teksKosongAtauTanpaHurufMenghasilkanDaftarKosong() {
        assertTrue(kataKerangka("").isEmpty())
        assertTrue(kataKerangka(" ۝١٢ abc ").isEmpty())
    }

    @Test
    fun kataYangHanyaBerisiAlifDibuang() {
        assertTrue(kataKerangka("ا ٱ").isEmpty())
    }
}
