package io.github.diodoarrahman.tilawatime.shared.data.mushaf

/** Jumlah kata basmalah yang ditempelkan Tanzil di depan ayat 1 (BR-21, ADR-0013 poin 6). */
const val JUMLAH_KATA_BASMALAH = 4

private const val SURAT_AL_FATIHAH = 1
private const val SURAT_AT_TAUBAH = 9

/** Surat yang ayat 1-nya tidak diawali basmalah tempelan: Al-Fatihah (basmalah adalah ayatnya) dan At-Taubah. */
private val SURAT_TANPA_BASMALAH_TEMPELAN = setOf(SURAT_AL_FATIHAH, SURAT_AT_TAUBAH)

/** Satu ayat persis seperti di sumber (L-07). [teks] tidak pernah diubah. */
data class Ayat(
    val surat: Int,
    val nomor: Int,
    val teks: String,
) {
    /** Kata = teks dipecah pada spasi (ADR-0013 poin 5). */
    val kata: List<String> get() = teks.split(KATA_PEMISAH)

    /** Banyak kata di awal ayat yang merupakan basmalah tempelan; ditampilkan sebagai kepala surat. */
    val jumlahKataBasmalah: Int
        get() = if (nomor == 1 && surat !in SURAT_TANPA_BASMALAH_TEMPELAN) JUMLAH_KATA_BASMALAH else 0

    /** Kata yang dihitung untuk pembagian unit: tanpa basmalah tempelan dan tanpa token tanpa huruf. */
    val jumlahKataHitung: Int
        get() = kata.drop(jumlahKataBasmalah).count { token -> token.any { it.isLetter() } }

    private companion object {
        const val KATA_PEMISAH = " "
    }
}

/** Satu halaman mushaf Madinah (1..604), berisi ayat yang dimulai di halaman itu. */
data class Halaman(
    val nomor: Int,
    val ayat: List<Ayat>,
)

/** Seluruh mushaf: 604 halaman berurutan. */
class Mushaf(
    val halaman: List<Halaman>,
) {
    init {
        require(halaman.withIndex().all { (indeks, satu) -> satu.nomor == indeks + 1 }) {
            "Nomor halaman harus berurutan dari 1"
        }
    }

    /** Halaman 1..[halaman].size. */
    fun halaman(nomor: Int): Halaman = halaman[nomor - 1]
}
