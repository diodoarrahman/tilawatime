package io.github.diodoarrahman.tilawatime.penjaga

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class PenyaringAplikasiTest {
    private val sendiri = "io.github.diodoarrahman.tilawatime"
    private val telepon = AplikasiPeluncur("com.samsung.dialer", "Telepon")
    private val sms = AplikasiPeluncur("com.samsung.messages", "Pesan")
    private val pengaturan = AplikasiPeluncur("com.android.settings", "Pengaturan")
    private val instagram = AplikasiPeluncur("com.instagram.android", "Instagram")
    private val tiktok = AplikasiPeluncur("com.tiktok", "tiktok")
    private val terlindungi = setOf(telepon.paket, sms.paket, pengaturan.paket)

    private fun saring(vararg app: AplikasiPeluncur) =
        PenyaringAplikasi.yangBisaDipilih(app.toList(), terlindungi, sendiri)

    @Test
    fun br09TeleponSmsDanPengaturanTidakMunculDiDaftarPilihan() {
        val hasil = saring(telepon, sms, pengaturan, instagram)
        assertEquals(listOf(instagram), hasil)
    }

    @Test
    fun br09TilawaTimeSendiriTidakBisaDipilih() {
        val diri = AplikasiPeluncur(sendiri, "TilawaTime")
        assertFalse(diri in saring(diri, instagram))
    }

    @Test
    fun br09PaketTerlindungiKosongTidakMenyaringApaPun() {
        val hasil = PenyaringAplikasi.yangBisaDipilih(listOf(telepon, instagram), emptySet(), sendiri)
        assertEquals(listOf(instagram, telepon).sortedBy { it.label }, hasil)
    }

    @Test
    fun daftarUrutAbjadTanpaMembedakanHurufBesar() {
        val hasil = saring(tiktok, instagram)
        assertEquals(listOf(instagram, tiktok), hasil)
    }

    @Test
    fun paketKembarHanyaMunculSekali() {
        val hasil = saring(instagram, instagram.copy(label = "Instagram (2)"))
        assertEquals(1, hasil.size)
    }
}
