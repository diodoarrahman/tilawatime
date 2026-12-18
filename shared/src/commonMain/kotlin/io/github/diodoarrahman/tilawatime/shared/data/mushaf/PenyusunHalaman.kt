package io.github.diodoarrahman.tilawatime.shared.data.mushaf

/**
 * Satu kata yang akan digambar, dengan asalnya. [teks] persis kata dari sumber (L-07).
 * [kepalaSurat] true untuk basmalah tempelan yang tampil sebagai kepala surat (BR-21).
 * [akhirAyat] berisi nomor ayat bila ini kata terakhir ayat itu: layar menggambar tanda akhir ayat setelahnya.
 * Tanda itu hiasan gambar, bukan teks Al-Qur'an, jadi tidak masuk [teks].
 */
data class KataTampil(
    val teks: String,
    val surat: Int,
    val ayat: Int,
    val kepalaSurat: Boolean,
    val akhirAyat: Int? = null,
)

/**
 * Satu baris hasil susunan. Urutan [kata] = urutan baca (kata pertama di kanan pada tata letak kanan-ke-kiri).
 * [awalSurat] berisi nomor surat bila ini baris pertama surat itu (layar menaruh pita nama surat di atasnya).
 */
data class BarisTersusun(
    val kata: List<KataTampil>,
    val kepalaSurat: Boolean,
    val awalSurat: Int? = null,
)

/** Mengukur lebar sebuah kata dengan font yang dipakai layar. Satuannya bebas, asal sama dengan lebar tersedia. */
fun interface PengukurKata {
    fun lebar(kata: String): Float
}

/**
 * Antarmuka penyusun halaman (ADR-0013 poin 7): mengubah satu [Halaman] menjadi baris-baris untuk lebar tertentu.
 * Penyusun lain (mis. mode "seperti cetakan") bisa ditambah tanpa mengubah data. Penyusun tidak boleh mengubah,
 * memotong, atau menghilangkan kata.
 */
interface PenyusunHalaman {
    fun susun(
        halaman: Halaman,
        lebarTersedia: Float,
        pengukur: PengukurKata,
    ): List<BarisTersusun>
}

/**
 * Penyusun bawaan: kata mengalir antar ayat dan diisi ke baris sampai tidak muat, lalu pindah baris.
 * Kata yang lebih lebar dari baris duduk sendiri (tidak dipotong).
 * Basmalah tempelan jadi kepala surat di baris sendiri. Setiap surat mulai di baris baru.
 * Kata terakhir tiap ayat membawa tanda akhir ayat selebar [lebarPenandaAyat].
 */
class PenyusunLebarLayar(
    private val jarakKata: Float,
    private val lebarPenandaAyat: Float = 0f,
) : PenyusunHalaman {
    override fun susun(
        halaman: Halaman,
        lebarTersedia: Float,
        pengukur: PengukurKata,
    ): List<BarisTersusun> {
        val pengisi = PengisiBaris(lebarTersedia, jarakKata, lebarPenandaAyat, pengukur)
        halaman.ayat.forEach { ayat ->
            val terakhir = ayat.kata.lastIndex
            ayat.kata.forEachIndexed { urutan, teks ->
                val kepala = urutan < ayat.jumlahKataBasmalah
                val akhir = if (urutan == terakhir) ayat.nomor else null
                val awalSurat = if (ayat.nomor == 1 && urutan == 0) ayat.surat else null
                pengisi.tambah(KataTampil(teks, ayat.surat, ayat.nomor, kepala, akhir), awalSurat)
                if (kepala && urutan == ayat.jumlahKataBasmalah - 1) pengisi.tutupBaris()
            }
        }
        return pengisi.hasil()
    }

    private class PengisiBaris(
        private val lebarTersedia: Float,
        private val jarakKata: Float,
        private val lebarPenandaAyat: Float,
        private val pengukur: PengukurKata,
    ) {
        private val selesai = mutableListOf<BarisTersusun>()
        private var baris = mutableListOf<KataTampil>()
        private var awalSuratBaris: Int? = null
        private var lebarBaris = 0f

        fun tambah(
            kata: KataTampil,
            awalSurat: Int?,
        ) {
            val lebar = pengukur.lebar(kata.teks) + if (kata.akhirAyat != null) jarakKata + lebarPenandaAyat else 0f
            val perluBaruKarenaJenis = baris.isNotEmpty() && baris.first().kepalaSurat != kata.kepalaSurat
            val tidakMuat = baris.isNotEmpty() && lebarBaris + jarakKata + lebar > lebarTersedia
            if (perluBaruKarenaJenis || tidakMuat || awalSurat != null) tutupBaris()
            if (baris.isEmpty()) awalSuratBaris = awalSurat
            lebarBaris = if (baris.isEmpty()) lebar else lebarBaris + jarakKata + lebar
            baris += kata
        }

        fun tutupBaris() {
            if (baris.isEmpty()) return
            selesai += BarisTersusun(baris, kepalaSurat = baris.first().kepalaSurat, awalSurat = awalSuratBaris)
            baris = mutableListOf()
            awalSuratBaris = null
            lebarBaris = 0f
        }

        fun hasil(): List<BarisTersusun> {
            tutupBaris()
            return selesai
        }
    }
}
