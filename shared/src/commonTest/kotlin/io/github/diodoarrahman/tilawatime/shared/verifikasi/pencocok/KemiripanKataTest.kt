package io.github.diodoarrahman.tilawatime.shared.verifikasi.pencocok

import kotlin.test.Test
import kotlin.test.assertEquals

class KemiripanKataTest {
    @Test
    fun jarakEditContohBaku() {
        assertEquals(3, jarakEdit("kitten", "sitting"))
        assertEquals(3, jarakEdit("", "abc"))
        assertEquals(0, jarakEdit("abc", "abc"))
    }

    @Test
    fun kemiripanIdentikSatuDanBedaTotalNol() {
        assertEquals(1f, kemiripanKata("abc", "abc"))
        assertEquals(0f, kemiripanKata("abc", "xyz"))
        assertEquals(1f, kemiripanKata("", ""))
    }

    @Test
    fun satuHurufSalahPadaEmpatHurufBernilaiTigaPerempat() {
        assertEquals(0.75f, kemiripanKata("abcd", "abxd"))
    }
}
