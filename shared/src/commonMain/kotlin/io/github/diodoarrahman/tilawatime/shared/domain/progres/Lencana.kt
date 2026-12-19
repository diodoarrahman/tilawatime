package io.github.diodoarrahman.tilawatime.shared.domain.progres

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.ModeBaca

// Ambang lencana (BR-23), diberi nama supaya angka aturan main tidak "ajaib".
private const val STREAK_TINGKAT_1 = 3
private const val STREAK_TINGKAT_2 = 7
private const val STREAK_TINGKAT_3 = 30
private const val STREAK_TINGKAT_4 = 100
private const val JUZ_TINGKAT_1 = 1
private const val JUZ_TINGKAT_2 = 5
private const val JUZ_TINGKAT_3 = 10
private const val JUZ_TINGKAT_4 = 20

/** Ambang lencana streak, dalam hari (BR-23). */
val AMBANG_LENCANA_STREAK = listOf(STREAK_TINGKAT_1, STREAK_TINGKAT_2, STREAK_TINGKAT_3, STREAK_TINGKAT_4)

/** Ambang lencana juz, dalam jumlah juz selesai (BR-23). */
val AMBANG_LENCANA_JUZ = listOf(JUZ_TINGKAT_1, JUZ_TINGKAT_2, JUZ_TINGKAT_3, JUZ_TINGKAT_4)

/** Satu lencana (BR-23). Data class/objek biasa: dihitung ulang dari buku kas, tidak pernah disimpan. */
sealed interface Lencana {
    /** Streak terpanjang pernah mencapai [hari] hari (BR-17). */
    data class Streak(
        val hari: Int,
    ) : Lencana

    /** Pernah menyelesaikan [jumlah] juz penuh dengan suara. */
    data class Juz(
        val jumlah: Int,
    ) : Lencana

    /** Pernah khatam (BR-22). */
    data object Khatam : Lencana
}

/** Semua lencana yang ada, berurutan: streak, juz, khatam. Dipakai untuk menampilkan deret lencana. */
val SEMUA_LENCANA: List<Lencana> =
    AMBANG_LENCANA_STREAK.map { Lencana.Streak(it) } + AMBANG_LENCANA_JUZ.map { Lencana.Juz(it) } + Lencana.Khatam

/**
 * Lencana yang sudah tercapai dari [catatan] (BR-23):
 * - streak: dari streak terpanjang, suara dan tanpa suara (BR-17);
 * - juz dan khatam: hanya dari bacaan bersuara. Khatam = unit terakhir ([jumlahUnit]) pernah selesai bersuara (BR-22).
 */
fun lencanaTercapai(
    catatan: List<CatatanUnit>,
    unitPerJuz: List<Set<Int>>,
    jumlahUnit: Int,
): Set<Lencana> {
    val terpanjang = streakTerpanjang(hariDenganUnit(catatan))
    val juz = juzSelesai(catatan, unitPerJuz)
    val pernahKhatam = catatan.any { it.mode == ModeBaca.SUARA && it.unit.urutan == jumlahUnit }
    return SEMUA_LENCANA
        .filter { lencana ->
            when (lencana) {
                is Lencana.Streak -> terpanjang >= lencana.hari
                is Lencana.Juz -> juz >= lencana.jumlah
                Lencana.Khatam -> pernahKhatam
            }
        }.toSet()
}

/** Lencana yang baru didapat: ada di [sesudah] tetapi belum ada di [sebelum] (untuk pemberitahuan "Lencana baru"). */
fun lencanaBaru(
    sebelum: Set<Lencana>,
    sesudah: Set<Lencana>,
): List<Lencana> = SEMUA_LENCANA.filter { it in sesudah && it !in sebelum }
