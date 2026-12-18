package io.github.diodoarrahman.tilawatime.ui.mushaf

/**
 * Arti tanda waqaf, sajdah, dan rub' hizb untuk tooltip dan legenda.
 * Teks ke pengguna = keputusan Diodo; isi di bawah USULAN dan menunggu persetujuan serta tinjauan ustadz.
 */
data class ArtiTanda(
    val lambang: String,
    val nama: String,
    val ringkas: String,
)

/** Urutan tampil di legenda. Kunci = karakter tanda persis seperti di teks sumber (L-07). */
val DAFTAR_ARTI_TANDA: List<Pair<Char, ArtiTanda>> =
    listOf(
        '\u06D8' to ArtiTanda("\u06D8", "Mim", "Berhenti dianjurkan"),
        '\u06D9' to ArtiTanda("\u06D9", "Lam-alif", "Jangan berhenti"),
        '\u06DA' to ArtiTanda("\u06DA", "Jim", "Boleh berhenti atau lanjut"),
        '\u06D7' to ArtiTanda("\u06D7", "Qaf-lam-ya", "Lebih baik berhenti"),
        '\u06D6' to ArtiTanda("\u06D6", "Sad-lam-ya", "Lebih baik lanjut"),
        '\u06DB' to ArtiTanda("\u06DB", "Tiga titik", "Berhenti di salah satu dari dua tempat bertanda"),
        '\u06DC' to ArtiTanda("\u06DC", "Sin (sakta)", "Berhenti sejenak tanpa bernapas"),
        '\u06E9' to ArtiTanda("\u06E9", "Sajdah", "Ayat sajdah"),
        '\u06DE' to ArtiTanda("\u06DE", "Rub' hizb", "Penanda seperempat hizb"),
    )

private val ARTI_PER_KARAKTER: Map<Char, ArtiTanda> = DAFTAR_ARTI_TANDA.toMap()

/** Arti tanda untuk token [teks] yang hanya berisi satu tanda, atau null bila bukan tanda yang dikenal. */
fun artiTanda(teks: String): ArtiTanda? = teks.singleOrNull()?.let { ARTI_PER_KARAKTER[it] }
