package io.github.diodoarrahman.tilawatime.verifikasi

/**
 * Satu baris catatan debug per potongan suara yang selesai diproses. HANYA ANGKA: tidak ada audio, tidak ada
 * teks bacaan pengguna (L-03). Dipakai untuk menilai ambang di PR 7 (ADR-0018).
 *
 * @property urutan nomor potongan dalam satu sesi, mulai 1
 * @property durasiAudioMs lama potongan suara
 * @property prosesMs waktu mesin memproses potongan itu
 * @property jumlahKataDidengar banyak kata yang dikenali dari potongan itu
 * @property ayatTerverifikasi banyak ayat terverifikasi sampai potongan ini
 * @property jumlahAyat banyak ayat dalam unit
 * @property unitLulus apakah BR-04 terpenuhi sampai potongan ini
 */
data class BarisSkor(
    val urutan: Int,
    val durasiAudioMs: Long,
    val prosesMs: Long,
    val jumlahKataDidengar: Int,
    val ayatTerverifikasi: Int,
    val jumlahAyat: Int,
    val unitLulus: Boolean,
)

/** Tempat mencatat [BarisSkor]. Rilis memakai [Kosong]; build debug memakai [CatatanSkorMemori]. */
fun interface CatatanSkor {
    fun catat(baris: BarisSkor)

    companion object {
        val Kosong = CatatanSkor { }
    }
}

/** Catatan di memori untuk build debug; dibuang saat aplikasi mati. Aman dipakai dari beberapa utas. */
class CatatanSkorMemori : CatatanSkor {
    private val isi = mutableListOf<BarisSkor>()

    @Synchronized
    override fun catat(baris: BarisSkor) {
        isi += baris
    }

    @Synchronized
    fun semua(): List<BarisSkor> = isi.toList()

    @Synchronized
    fun kosongkan() = isi.clear()

    /** Isi catatan sebagai CSV (untuk dibagikan lewat share sheet). Satu baris judul lalu satu baris per potongan. */
    fun keCsv(): String =
        (
            listOf(JUDUL_CSV) +
                semua().map {
                    listOf(
                        it.urutan,
                        it.durasiAudioMs,
                        it.prosesMs,
                        it.jumlahKataDidengar,
                        it.ayatTerverifikasi,
                        it.jumlahAyat,
                        it.unitLulus,
                    ).joinToString(",")
                }
        ).joinToString("\n")

    private companion object {
        const val JUDUL_CSV =
            "urutan,durasi_audio_ms,proses_ms,kata_didengar,ayat_terverifikasi,jumlah_ayat,unit_lulus"
    }
}
