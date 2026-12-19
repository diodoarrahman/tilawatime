package io.github.diodoarrahman.tilawatime.shared.verifikasi.pencocok

/**
 * Jarak edit (Levenshtein): jumlah sisip, hapus, atau ganti huruf paling sedikit untuk mengubah [a] menjadi [b].
 * Analogi: berapa kali harus menghapus atau mengganti huruf agar "kitten" menjadi "sitting" (jawabannya 3).
 */
fun jarakEdit(
    a: String,
    b: String,
): Int {
    if (a.isEmpty() || b.isEmpty()) return maxOf(a.length, b.length)
    var sebelumnya = IntArray(b.length + 1) { it }
    var sekarang = IntArray(b.length + 1)
    for (i in 1..a.length) {
        sekarang[0] = i
        for (j in 1..b.length) {
            val ganti = sebelumnya[j - 1] + if (a[i - 1] == b[j - 1]) 0 else 1
            sekarang[j] = minOf(sebelumnya[j] + 1, sekarang[j - 1] + 1, ganti)
        }
        val tukar = sebelumnya
        sebelumnya = sekarang
        sekarang = tukar
    }
    return sebelumnya[b.length]
}

/**
 * Kemiripan dua kata, 0..1 (1 = identik): 1 dikurangi jarak edit yang dibagi panjang kata terpanjang.
 * Dua kata kosong dianggap identik.
 */
fun kemiripanKata(
    a: String,
    b: String,
): Float {
    val terpanjang = maxOf(a.length, b.length)
    return if (terpanjang == 0) 1f else 1f - jarakEdit(a, b).toFloat() / terpanjang
}
