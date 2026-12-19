package io.github.diodoarrahman.tilawatime.shared.domain.progres

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.IdUnit
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.ModeBaca

/** Lebar "minggu" di layar Progres: 7 hari terakhir termasuk hari ini (bergulir, bukan Senin-Minggu). */
const val HARI_DALAM_MINGGU = 7

/** Jumlah hari di grafik "Bagian per hari". */
const val HARI_GRAFIK = 7

private const val PERSEN_PENUH = 100

/**
 * Satu unit selesai, bahan mentah semua rumus progres. [hari] = nomor hari lokal (epoch day) saat selesai,
 * dihitung pemanggil dari jam dinding + zona waktu (BR-17). Tanpa database: rumus di berkas ini murni.
 */
data class CatatanUnit(
    val unit: IdUnit,
    val mode: ModeBaca,
    val hari: Long,
)

/**
 * Persen menuju khatam, dibulatkan ke bawah: [bagianSelesai] dari [jumlahUnit] (penanda tilawah - 1).
 * Selalu dalam 0..100.
 */
fun persenMenujuKhatam(
    bagianSelesai: Int,
    jumlahUnit: Int,
): Int = if (jumlahUnit <= 0) 0 else (bagianSelesai.coerceIn(0, jumlahUnit) * PERSEN_PENUH) / jumlahUnit

/**
 * Banyak bagian (unit, suara maupun tanpa suara, BR-17) per hari untuk [jumlahHari] hari terakhir,
 * dari yang terlama sampai [hariIni] (elemen terakhir). Hari tanpa unit = 0.
 */
fun bagianPerHari(
    catatan: List<CatatanUnit>,
    hariIni: Long,
    jumlahHari: Int = HARI_GRAFIK,
): List<Int> {
    val perHari = catatan.groupingBy { it.hari }.eachCount()
    return (jumlahHari - 1 downTo 0).map { mundur -> perHari[hariIni - mundur] ?: 0 }
}

/** Banyak bagian dalam [HARI_DALAM_MINGGU] hari terakhir termasuk [hariIni]. */
fun bagianMingguIni(
    catatan: List<CatatanUnit>,
    hariIni: Long,
): Int = bagianPerHari(catatan, hariIni, HARI_DALAM_MINGGU).sum()

/** Banyak jeda darurat dalam [HARI_DALAM_MINGGU] hari terakhir termasuk [hariIni]; [hariJeda] = hari lokal jeda. */
fun jedaDaruratMingguIni(
    hariJeda: List<Long>,
    hariIni: Long,
): Int = hariJeda.count { it in (hariIni - HARI_DALAM_MINGGU + 1)..hariIni }

/** Hari-hari yang punya minimal satu unit selesai, suara maupun tanpa suara (BR-17). */
fun hariDenganUnit(catatan: List<CatatanUnit>): Set<Long> = catatan.map { it.hari }.toSet()

/**
 * Streak terpanjang yang pernah dicapai: deret hari berturut-turut terpanjang di [hariSelesai] (BR-17).
 * Dipakai lencana streak (BR-23): sekali tercapai tidak hilang walau streak berjalan putus.
 */
fun streakTerpanjang(hariSelesai: Set<Long>): Int {
    var terpanjang = 0
    for (hari in hariSelesai) {
        if (hari - 1 in hariSelesai) continue // bukan awal deret
        var panjang = 1
        while (hari + panjang in hariSelesai) panjang++
        if (panjang > terpanjang) terpanjang = panjang
    }
    return terpanjang
}

/**
 * Jumlah juz yang seluruh unitnya pernah selesai dengan suara (BR-23). [unitPerJuz] = untuk tiap juz, nomor urut
 * semua unit yang memuat ayat juz itu. Unit tanpa suara tidak dihitung.
 */
fun juzSelesai(
    catatan: List<CatatanUnit>,
    unitPerJuz: List<Set<Int>>,
): Int {
    val selesaiSuara = catatan.filter { it.mode == ModeBaca.SUARA }.map { it.unit.urutan }.toSet()
    return unitPerJuz.count { unit -> unit.isNotEmpty() && selesaiSuara.containsAll(unit) }
}
