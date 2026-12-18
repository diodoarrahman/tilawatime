package io.github.diodoarrahman.tilawatime.shared.data.mushaf

/**
 * Satu kata yang akan digambar, dengan asalnya. [teks] persis kata dari sumber (L-07).
 * [kepalaSurat] true untuk basmalah tempelan yang tampil sebagai kepala surat (BR-21).
 */
data class KataTampil(
    val teks: String,
    val surat: Int,
    val ayat: Int,
    val kepalaSurat: Boolean,
)

/** Satu baris hasil susunan. Urutan [kata] = urutan baca (kata pertama di kanan pada tata letak kanan-ke-kiri). */
data class BarisTersusun(
    val kata: List<KataTampil>,
    val kepalaSurat: Boolean,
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
 * Basmalah tempelan jadi kepala surat di baris sendiri.
 */
class PenyusunLebarLayar(
    private val jarakKata: Float,
) : PenyusunHalaman {
    override fun susun(
        halaman: Halaman,
        lebarTersedia: Float,
        pengukur: PengukurKata,
    ): List<BarisTersusun> {
        val pengisi = PengisiBaris(lebarTersedia, jarakKata, pengukur)
        halaman.ayat.forEach { ayat ->
            ayat.kata.forEachIndexed { urutan, teks ->
                val kepala = urutan < ayat.jumlahKataBasmalah
                pengisi.tambah(KataTampil(teks, ayat.surat, ayat.nomor, kepala))
                if (kepala && urutan == ayat.jumlahKataBasmalah - 1) pengisi.tutupBaris()
            }
        }
        return pengisi.hasil()
    }

    private class PengisiBaris(
        private val lebarTersedia: Float,
        private val jarakKata: Float,
        private val pengukur: PengukurKata,
    ) {
        private val selesai = mutableListOf<BarisTersusun>()
        private var baris = mutableListOf<KataTampil>()
        private var lebarBaris = 0f

        fun tambah(kata: KataTampil) {
            val lebar = pengukur.lebar(kata.teks)
            val perluBaruKarenaJenis = baris.isNotEmpty() && baris.first().kepalaSurat != kata.kepalaSurat
            val tidakMuat = baris.isNotEmpty() && lebarBaris + jarakKata + lebar > lebarTersedia
            if (perluBaruKarenaJenis || tidakMuat) tutupBaris()
            lebarBaris = if (baris.isEmpty()) lebar else lebarBaris + jarakKata + lebar
            baris += kata
        }

        fun tutupBaris() {
            if (baris.isEmpty()) return
            selesai += BarisTersusun(baris, kepalaSurat = baris.first().kepalaSurat)
            baris = mutableListOf()
            lebarBaris = 0f
        }

        fun hasil(): List<BarisTersusun> {
            tutupBaris()
            return selesai
        }
    }
}
