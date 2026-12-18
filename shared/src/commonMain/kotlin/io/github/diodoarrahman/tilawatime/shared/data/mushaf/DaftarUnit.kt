package io.github.diodoarrahman.tilawatime.shared.data.mushaf

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.IdUnit

/** Satu unit baca: rentang ayat berurutan di satu halaman, dengan nomor urut global [id]. */
data class UnitBaca(
    val id: IdUnit,
    val halaman: Int,
    val ayat: List<Ayat>,
)

/**
 * Jumlah unit di data bundel v1 (BR-01, ADR-0013). Dipakai pemasangan buku kas untuk khatam (BR-22) tanpa memuat
 * mushaf di awal proses. Dijaga test `MushafAsliTest` terhadap data asli: bila data berubah, test gagal.
 */
const val JUMLAH_UNIT_MUSHAF = 1810

/**
 * Semua unit di seluruh mushaf, bernomor dari 1 (kontrak [IdUnit], ADR-0012/0013).
 * Jumlah total ditentukan dari data, bukan dari rumus 604 x 3.
 */
class DaftarUnit(
    mushaf: Mushaf,
) {
    private val semua: List<UnitBaca>
    private val indeksAyat: Map<Pair<Int, Int>, Int>

    init {
        val daftar = mutableListOf<UnitBaca>()
        mushaf.halaman.forEach { halaman ->
            PembagiUnit.bagi(halaman).forEach { ayat ->
                daftar += UnitBaca(IdUnit(daftar.size + 1), halaman.nomor, ayat)
            }
        }
        semua = daftar
        indeksAyat =
            daftar
                .flatMapIndexed { indeks, unit -> unit.ayat.map { (it.surat to it.nomor) to indeks } }
                .toMap()
    }

    val jumlah: Int get() = semua.size

    /** Unit dengan nomor [id], atau null bila di luar 1..[jumlah]. */
    fun unit(id: IdUnit): UnitBaca? = semua.getOrNull(id.urutan - 1)

    /** Unit tempat ayat [surat]:[nomor] berada. */
    fun unitDiAyat(
        surat: Int,
        nomor: Int,
    ): UnitBaca? = indeksAyat[surat to nomor]?.let { semua[it] }

    fun unitDiHalaman(halaman: Int): List<UnitBaca> = semua.filter { it.halaman == halaman }
}
