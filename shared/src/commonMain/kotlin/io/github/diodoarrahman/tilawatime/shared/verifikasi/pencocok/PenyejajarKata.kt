package io.github.diodoarrahman.tilawatime.shared.verifikasi.pencocok

/**
 * Mencocokkan deret kata yang DIDENGAR dengan deret kata RUJUKAN (kata yang seharusnya dibaca), sambil tetap
 * mengikuti urutan. Kata didengar yang berlebih (ulangan, ta'awudz, basmalah, salah ucap) diabaikan, dan kata
 * rujukan yang tidak terdengar dibiarkan tanpa pasangan.
 *
 * Caranya pemrograman dinamis ala "bandingkan dua dokumen": tabel `skor[i][j]` menyimpan nilai terbaik bila kita
 * memakai i kata didengar pertama dan j kata rujukan pertama. Tiap sel memilih yang terbaik dari: melewati satu
 * kata didengar, melewati satu kata rujukan, atau memasangkan keduanya bila cukup mirip.
 *
 * @param ambangKemiripan kata hanya dipasangkan bila kemiripannya minimal sebesar ini.
 * @return untuk tiap kata rujukan, `true` bila ada pasangan kata didengar.
 */
fun sejajarkanKata(
    didengar: List<String>,
    rujukan: List<String>,
    ambangKemiripan: Float,
): BooleanArray {
    val skor = Array(didengar.size + 1) { FloatArray(rujukan.size + 1) }
    val kemiripan =
        Array(didengar.size) { i -> FloatArray(rujukan.size) { j -> kemiripanKata(didengar[i], rujukan[j]) } }
    for (i in 1..didengar.size) {
        for (j in 1..rujukan.size) {
            val mirip = kemiripan[i - 1][j - 1]
            val pasang = if (mirip >= ambangKemiripan) skor[i - 1][j - 1] + mirip else Float.NEGATIVE_INFINITY
            skor[i][j] = maxOf(skor[i - 1][j], skor[i][j - 1], pasang)
        }
    }
    return telusuriPasangan(skor, kemiripan, ambangKemiripan, rujukan.size)
}

private fun telusuriPasangan(
    skor: Array<FloatArray>,
    kemiripan: Array<FloatArray>,
    ambangKemiripan: Float,
    jumlahRujukan: Int,
): BooleanArray {
    val cocok = BooleanArray(jumlahRujukan)
    var i = skor.size - 1
    var j = jumlahRujukan
    while (i > 0 && j > 0) {
        val mirip = kemiripan[i - 1][j - 1]
        when {
            mirip >= ambangKemiripan && skor[i][j] == skor[i - 1][j - 1] + mirip -> {
                cocok[j - 1] = true
                i--
                j--
            }

            skor[i][j] == skor[i - 1][j] -> {
                i--
            }

            else -> {
                j--
            }
        }
    }
    return cocok
}
