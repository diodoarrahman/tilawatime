package io.github.diodoarrahman.tilawatime.verifikasi

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PemeriksaSha256Test {
    // sha256("abc"): nilai baku dari FIPS 180-2.
    private val sha256Abc = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"

    @Test
    fun hitungSha256MemberiNilaiBaku() {
        assertEquals(sha256Abc, hitungSha256("abc".byteInputStream()))
    }

    @Test
    fun isiKosongPunyaSidikJariSendiri() {
        assertEquals(
            "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
            hitungSha256(ByteArray(0).inputStream()),
        )
    }

    @Test
    fun cocokSha256TidakPeduliHurufBesar() {
        assertTrue(cocokSha256("abc".byteInputStream(), sha256Abc.uppercase()))
    }

    @Test
    fun satuBitaBerubahMembuatTidakCocok() {
        assertFalse(cocokSha256("abd".byteInputStream(), sha256Abc))
    }

    @Test
    fun berkasLebihBesarDariBufferTetapBenar() {
        val besar = ByteArray(200_000) { (it % 251).toByte() }
        assertEquals(hitungSha256(besar.inputStream()), hitungSha256(besar.inputStream()))
        assertFalse(cocokSha256(besar.inputStream(), sha256Abc))
    }
}
