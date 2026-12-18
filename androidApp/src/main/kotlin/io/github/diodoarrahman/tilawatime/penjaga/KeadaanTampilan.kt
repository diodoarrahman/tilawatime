package io.github.diodoarrahman.tilawatime.penjaga

/**
 * Gambaran "apa yang sedang terlihat di layar" dari kejadian Usage Access.
 * Fungsi murni: dapat dites tanpa HP.
 *
 * Analogi: papan skor. Tiap kejadian ("aplikasi X masuk", "layar mati") mengubah papan; papan itulah yang ditanyai
 * penjaga, bukan tumpukan kejadiannya.
 */
data class KeadaanTampilan(
    val paketDiDepan: String? = null,
    val layarMenyala: Boolean = true,
    val kunciTampil: Boolean = false,
) {
    /**
     * Aplikasi yang benar-benar dilihat pengguna, atau null. Layar mati atau layar kunci = tidak ada (BR-07).
     */
    val paketTampil: String?
        get() = paketDiDepan.takeIf { layarMenyala && !kunciTampil }

    /** Menerapkan [peristiwa] berurutan waktu. Kejadian yang datang dua kali (tumpang tindih) tidak merusak hasil. */
    fun terapkan(peristiwa: List<PeristiwaPemakaian>): KeadaanTampilan =
        peristiwa.sortedBy { it.waktuDindingMs }.fold(this) { keadaan, kejadian -> keadaan.terapkan(kejadian) }

    private fun terapkan(kejadian: PeristiwaPemakaian): KeadaanTampilan =
        when (kejadian.jenis) {
            JenisPeristiwa.KE_DEPAN -> copy(paketDiDepan = kejadian.paket)
            JenisPeristiwa.KE_LATAR -> tutup(kejadian.paket)
            JenisPeristiwa.LAYAR_MENYALA -> copy(layarMenyala = true)
            JenisPeristiwa.LAYAR_MATI -> copy(layarMenyala = false)
            JenisPeristiwa.KUNCI_TAMPIL -> copy(kunciTampil = true)
            JenisPeristiwa.KUNCI_HILANG -> copy(kunciTampil = false)
        }

    // Hanya aplikasi yang sedang di depan yang bisa "turun"; kabar turun dari aplikasi lama diabaikan.
    private fun tutup(paket: String?): KeadaanTampilan = if (paket == paketDiDepan) copy(paketDiDepan = null) else this
}

/** Menentukan dari kapan kejadian dibaca pada putaran berikutnya. */
object JendelaBaca {
    /** Dibaca ulang sedikit ke belakang agar kejadian yang terlambat dicatat sistem tidak terlewat. */
    const val TUMPANG_TINDIH_MS = 2_000L

    /**
     * Awal jendela baca. Bila jam dinding dimundurkan pengguna ([terakhirMs] ada di masa depan), jendela
     * dimulai ulang dari [jendelaMaksMs] ke belakang supaya penjaga tidak buta (BR-12).
     */
    fun awal(
        terakhirMs: Long?,
        sekarangMs: Long,
        jendelaMaksMs: Long,
    ): Long {
        val batasBawah = sekarangMs - jendelaMaksMs
        return when {
            terakhirMs == null -> batasBawah
            terakhirMs > sekarangMs -> batasBawah
            else -> maxOf(batasBawah, terakhirMs - TUMPANG_TINDIH_MS)
        }
    }
}
