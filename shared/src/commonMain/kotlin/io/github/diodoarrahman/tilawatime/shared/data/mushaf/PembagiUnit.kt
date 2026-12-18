package io.github.diodoarrahman.tilawatime.shared.data.mushaf

import kotlin.math.abs

/** Banyak unit paling banyak per halaman (BR-01). */
const val MAKS_UNIT_PER_HALAMAN = 3

/**
 * Membagi satu halaman menjadi paling banyak [MAKS_UNIT_PER_HALAMAN] unit menurut jumlah kata (BR-01, ADR-0013 poin 5).
 *
 * Halaman dengan kurang dari 3 ayat: satu ayat satu unit. Selebihnya selalu 3 unit, dipotong di akhir ayat yang
 * jumlah kata kumulatifnya paling dekat ke 1/3 dan 2/3 total; bila sama dekat, ayat yang lebih awal.
 * Perbandingan memakai bilangan bulat (tanpa pecahan): |3*C - T| dan |3*C - 2T|.
 */
object PembagiUnit {
    fun bagi(halaman: Halaman): List<List<Ayat>> {
        val ayat = halaman.ayat
        if (ayat.size < MAKS_UNIT_PER_HALAMAN) return ayat.map { listOf(it) }

        val kumulatif = ayat.runningFold(0) { jumlah, satu -> jumlah + satu.jumlahKataHitung }.drop(1)
        val total = kumulatif.last()
        val potong1 = terdekat(kumulatif, kisaran = 1..ayat.size - 2, sasaran = total)
        val potong2 = terdekat(kumulatif, kisaran = potong1 + 1..ayat.size - 1, sasaran = 2 * total)
        return listOf(ayat.subList(0, potong1), ayat.subList(potong1, potong2), ayat.subList(potong2, ayat.size))
    }

    /** Ayat ke-i (1..n) di [kisaran] dengan |3*kumulatif[i-1] - sasaran| terkecil; seri: i terkecil. */
    private fun terdekat(
        kumulatif: List<Int>,
        kisaran: IntRange,
        sasaran: Int,
    ): Int = kisaran.minWith(compareBy({ abs(SEPERTIGA_PEMBAGI * kumulatif[it - 1] - sasaran) }, { it }))

    private const val SEPERTIGA_PEMBAGI = 3
}
