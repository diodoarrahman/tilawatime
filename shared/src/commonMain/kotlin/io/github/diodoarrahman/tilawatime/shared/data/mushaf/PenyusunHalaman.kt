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
) {
    /** True bila token ini bukan kata: tanda waqaf, sajdah, atau rub' hizb (tanpa satu pun huruf). */
    val tanda: Boolean get() = teks.isTandaBerdiri()
}

/**
 * Satu baris hasil susunan. Urutan [kata] = urutan baca (kata pertama di kanan pada tata letak kanan-ke-kiri).
 * [kelompok] mengelompokkan kata dengan tanda yang menempel padanya; layar tidak boleh memisahkan isi satu kelompok.
 * [awalSurat] berisi nomor surat bila ini baris pertama surat itu (layar menaruh pita nama surat di atasnya).
 */
data class BarisTersusun(
    val kelompok: List<List<KataTampil>>,
    val kepalaSurat: Boolean,
    val awalSurat: Int? = null,
) {
    val kata: List<KataTampil> get() = kelompok.flatten()
}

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
 * Tanda yang berdiri sendiri di teks (waqaf, sajdah, rub' hizb; bukan kata) tidak dihitung sebagai kata dan tidak
 * dipisah dari tetangganya: tanda waqaf dan sajdah ikut kata sebelumnya, tanda rub' hizb ikut kata sesudahnya.
 */
class PenyusunLebarLayar(
    private val jarakKata: Float,
    private val lebarPenandaAyat: Float = 0f,
    private val jarakTanda: Float = 0f,
) : PenyusunHalaman {
    override fun susun(
        halaman: Halaman,
        lebarTersedia: Float,
        pengukur: PengukurKata,
    ): List<BarisTersusun> {
        val pengisi = PengisiBaris(lebarTersedia, jarakKata, lebarPenandaAyat, jarakTanda, pengukur)
        halaman.ayat.forEach { ayat ->
            kelompokkan(ayat).forEachIndexed { urutan, kelompok ->
                val awalSurat = if (ayat.nomor == 1 && urutan == 0) ayat.surat else null
                pengisi.tambah(kelompok, awalSurat)
            }
        }
        return pengisi.hasil()
    }

    /** Memecah ayat menjadi kelompok yang tidak boleh dipisah antar baris: kata beserta tanda yang menempel padanya. */
    private fun kelompokkan(ayat: Ayat): List<List<KataTampil>> {
        val kelompok = mutableListOf<MutableList<KataTampil>>()
        var tandaAwal = mutableListOf<KataTampil>()
        val terakhir = ayat.kata.lastIndex
        ayat.kata.forEachIndexed { urutan, teks ->
            val kata =
                KataTampil(
                    teks = teks,
                    surat = ayat.surat,
                    ayat = ayat.nomor,
                    kepalaSurat = urutan < ayat.jumlahKataBasmalah,
                    akhirAyat = if (urutan == terakhir) ayat.nomor else null,
                )
            when {
                !teks.isTandaBerdiri() -> {
                    kelompok += (tandaAwal + kata).toMutableList()
                    tandaAwal = mutableListOf()
                }

                teks.isTandaAwal() || kelompok.isEmpty() -> {
                    tandaAwal += kata
                }

                else -> {
                    kelompok.last() += kata.copy(kepalaSurat = kelompok.last().first().kepalaSurat)
                }
            }
        }
        if (tandaAwal.isNotEmpty()) {
            if (kelompok.isEmpty()) kelompok += tandaAwal else kelompok.last() += tandaAwal
        }
        return kelompok
    }

    private class PengisiBaris(
        private val lebarTersedia: Float,
        private val jarakKata: Float,
        private val lebarPenandaAyat: Float,
        private val jarakTanda: Float,
        private val pengukur: PengukurKata,
    ) {
        private val selesai = mutableListOf<BarisTersusun>()
        private var baris = mutableListOf<List<KataTampil>>()
        private var awalSuratBaris: Int? = null
        private var lebarBaris = 0f

        fun tambah(
            kelompok: List<KataTampil>,
            awalSurat: Int?,
        ) {
            val lebarKataSemua = kelompok.sumOf { lebarKata(it).toDouble() }.toFloat()
            val lebar = lebarKataSemua + jarakTanda * (kelompok.size - 1)
            val perluBaruKarenaJenis =
                baris.isNotEmpty() && baris.first().first().kepalaSurat != kelompok.first().kepalaSurat
            val tidakMuat = baris.isNotEmpty() && lebarBaris + jarakKata + lebar > lebarTersedia
            if (perluBaruKarenaJenis || tidakMuat || awalSurat != null) tutupBaris()
            if (baris.isEmpty()) awalSuratBaris = awalSurat
            lebarBaris = if (baris.isEmpty()) lebar else lebarBaris + jarakKata + lebar
            baris += listOf(kelompok)
        }

        private fun lebarKata(kata: KataTampil): Float =
            pengukur.lebar(kata.teks) + if (kata.akhirAyat != null) jarakKata + lebarPenandaAyat else 0f

        fun tutupBaris() {
            if (baris.isEmpty()) return
            selesai += BarisTersusun(baris, kepalaSurat = baris.first().first().kepalaSurat, awalSurat = awalSuratBaris)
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

/** Tanda rub' hizb (U+06DE): berdiri sendiri di depan kata pertama ayat, jadi ikut kata sesudahnya. */
private const val TANDA_RUB_HIZB = '\u06DE'

/** Token tanpa huruf = tanda waqaf, sajdah, atau rub' hizb; bukan kata (BR-01, ADR-0013). */
internal fun String.isTandaBerdiri(): Boolean = none { it.isLetter() }

private fun String.isTandaAwal(): Boolean = all { it == TANDA_RUB_HIZB }
