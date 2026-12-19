package io.github.diodoarrahman.tilawatime.shared.data.mushaf

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.IdUnit

/**
 * Untuk tiap juz (indeks 0 = juz 1), nomor urut semua unit yang memuat minimal satu ayat juz itu (BR-23).
 * Unit yang melintasi batas juz dihitung di kedua juz: juz dianggap selesai bila seluruh ayatnya sudah terbaca,
 * jadi semua unit yang menyentuhnya harus selesai. Ayat milik juz terakhir yang awalnya <= ayat itu.
 */
fun DaftarUnit.unitPerJuz(isi: DaftarIsi): List<Set<Int>> {
    val hasil = List(isi.juz.size) { mutableSetOf<Int>() }
    for (urutan in 1..jumlah) {
        val unit = unit(IdUnit(urutan)) ?: continue
        unit.ayat.forEach { ayat ->
            val indeksJuz =
                isi.juz.indexOfLast {
                    it.surat < ayat.surat ||
                        (it.surat == ayat.surat && it.ayat <= ayat.nomor)
                }
            if (indeksJuz >= 0) hasil[indeksJuz] += urutan
        }
    }
    return hasil
}
