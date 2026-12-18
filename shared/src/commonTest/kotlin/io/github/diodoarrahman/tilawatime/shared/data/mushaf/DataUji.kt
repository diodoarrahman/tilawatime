package io.github.diodoarrahman.tilawatime.shared.data.mushaf

/** Data uji bertanda tiruan: kata1, kata2, ... Bukan teks Al-Qur'an. */
internal fun ayatTiruan(
    surat: Int,
    nomor: Int,
    jumlahKata: Int,
): Ayat = Ayat(surat, nomor, (1..jumlahKata).joinToString(" ") { "kata$it" })

internal fun halamanTiruan(
    vararg kataPerAyat: Int,
    surat: Int = 2,
    nomorAwal: Int = 2,
    nomorHalaman: Int = 1,
): Halaman =
    Halaman(
        nomorHalaman,
        kataPerAyat.mapIndexed { indeks, jumlah -> ayatTiruan(surat, nomorAwal + indeks, jumlah) },
    )

/** JSON bundel tiruan: 604 halaman, 6236 ayat (196 halaman berisi 11 ayat, sisanya 10). */
internal fun jsonBundelTiruan(
    format: Int = FORMAT_BUNDEL,
    jumlahHalaman: Int = JUMLAH_HALAMAN,
): String {
    val ayat =
        (0 until JUMLAH_AYAT).map {
            Triple(it / 100 + 1, it % 100 + 1, "kata$it kataB$it kataC$it kataD$it kataE$it")
        }
    val halamanAwal = mutableListOf<Int>()
    var indeks = 0
    repeat(jumlahHalaman) { nomor ->
        halamanAwal += indeks
        indeks += if (nomor < JUMLAH_AYAT - JUMLAH_HALAMAN * (JUMLAH_AYAT / JUMLAH_HALAMAN)) 11 else 10
    }
    val teksHalaman = halamanAwal.joinToString(",") { "[${ayat[it].first},${ayat[it].second}]" }
    val teksAyat = ayat.joinToString(",") { "[${it.first},${it.second},\"${it.third}\"]" }
    return """{"format":$format,"sumber":{},"halaman":[$teksHalaman],"ayat":[$teksAyat]}"""
}
