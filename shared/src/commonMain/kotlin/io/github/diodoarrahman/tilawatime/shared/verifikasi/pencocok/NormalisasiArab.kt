package io.github.diodoarrahman.tilawatime.shared.verifikasi.pencocok

/*
 * Normalisasi teks Arab: port dari tools/asr-test/asrtest/text.py (uji mini M0), supaya aplikasi menilai dengan
 * aturan yang sama dengan yang dipakai saat memilih model.
 *
 * Model mengeluarkan huruf gundul berejaan Utsmani ("السموت"), sedangkan data mushaf berejaan imla'i berharakat
 * ("السماوات"). Agar adil, keduanya diubah ke "kerangka huruf" yang sama: harakat dan tanda waqaf dibuang, variasi
 * hamzah disatukan, dan alif dibuang seluruhnya (beda Utsmani vs imla'i paling banyak ada di alif).
 */

private const val HARAKAT_AWAL_1 = 0x0610
private const val HARAKAT_AKHIR_1 = 0x061A
private const val HARAKAT_AWAL_2 = 0x064B
private const val HARAKAT_AKHIR_2 = 0x065F
private const val ALIF_KECIL = 0x0670
private const val TANDA_QURAN_AWAL = 0x06D6
private const val TANDA_QURAN_AKHIR = 0x06ED
private const val TATWEEL = 0x0640
private const val TAMBAHAN_AWAL = 0x08D3
private const val TAMBAHAN_AKHIR = 0x08FF

private const val HURUF_AWAL = 0x0621 // hamzah
private const val HURUF_AKHIR = 0x064A // ya
private const val ALIF_WASLA = 0x0671
private const val KAF_PERSIA = 0x06A9
private const val YA_PERSIA = 0x06CC

private const val HAMZAH_DI_ALIF_ATAS = '\u0623'
private const val HAMZAH_DI_ALIF_BAWAH = '\u0625'
private const val ALIF_MADDAH = '\u0622'
private const val ALIF_WASLA_HURUF = '\u0671'
private const val ALIF = '\u0627'
private const val HAMZAH = '\u0621'
private const val HAMZAH_DI_WAU = '\u0624'
private const val HAMZAH_DI_YA = '\u0626'
private const val ALIF_MAKSURA = '\u0649'
private const val TA_MARBUTAH = '\u0629'
private const val WAU = '\u0648'
private const val YA = '\u064A'
private const val HA = '\u0647'
private const val KAF = '\u0643'

/** Harakat, tanda Qur'ani kecil, tatweel, dan alif kecil: dibuang tanpa meninggalkan spasi. */
private fun Char.diakritik(): Boolean {
    val kode = code
    return kode in HARAKAT_AWAL_1..HARAKAT_AKHIR_1 ||
        kode in HARAKAT_AWAL_2..HARAKAT_AKHIR_2 ||
        kode == ALIF_KECIL ||
        kode in TANDA_QURAN_AWAL..TANDA_QURAN_AKHIR ||
        kode == TATWEEL ||
        kode in TAMBAHAN_AWAL..TAMBAHAN_AKHIR
}

private fun Char.hurufArab(): Boolean {
    val kode = code
    return kode in HURUF_AWAL..HURUF_AKHIR || kode == ALIF_WASLA || kode == KAF_PERSIA || kode == YA_PERSIA
}

/** Huruf penyusun kerangka: alif dan hamzah menghilang, variasi lain disatukan; selainnya apa adanya. */
private fun Char.keKerangka(): Char? =
    when (this) {
        HAMZAH_DI_ALIF_ATAS, HAMZAH_DI_ALIF_BAWAH, ALIF_MADDAH, ALIF_WASLA_HURUF, ALIF, HAMZAH -> null
        HAMZAH_DI_WAU -> WAU
        HAMZAH_DI_YA, ALIF_MAKSURA -> YA
        TA_MARBUTAH -> HA
        YA_PERSIA.toChar() -> YA
        KAF_PERSIA.toChar() -> KAF
        else -> this
    }

/**
 * Mengubah teks Arab menjadi daftar kata berkerangka huruf. Tanda baca, angka, dan huruf non-Arab menjadi
 * pemisah kata. Kata yang habis (misalnya hanya berisi alif) dibuang.
 */
fun kataKerangka(teks: String): List<String> {
    val tanpaHarakat = teks.filterNot { it.diakritik() }
    val bersih = tanpaHarakat.map { if (it.hurufArab()) it else ' ' }.joinToString("")
    return bersih
        .split(' ')
        .map { kata -> kata.mapNotNull { it.keKerangka() }.joinToString("") }
        .filter { it.isNotEmpty() }
}
