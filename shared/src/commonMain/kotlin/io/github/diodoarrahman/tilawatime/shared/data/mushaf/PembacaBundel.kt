package io.github.diodoarrahman.tilawatime.shared.data.mushaf

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

const val FORMAT_BUNDEL = 1
const val JUMLAH_HALAMAN = 604
const val JUMLAH_AYAT = 6236

/** Satu ayat di bundel berupa tiga unsur: [surat, ayat, teks]. */
private const val UNSUR_AYAT = 3

class BundelMushafRusak(
    pesan: String,
    penyebab: Throwable? = null,
) : IllegalArgumentException(pesan, penyebab)

/**
 * Membaca `mushaf.json` hasil `scripts/mushaf` (ADR-0013). Teks disalin apa adanya; tidak ada yang diubah (L-07).
 * Isi berkas diberikan sebagai teks oleh layar, jadi lapisan ini tidak membaca berkas.
 */
object PembacaBundelMushaf {
    fun baca(isi: String): Mushaf =
        try {
            bacaIsi(isi)
        } catch (e: IllegalArgumentException) {
            throw BundelMushafRusak(e.message ?: "Bundel mushaf rusak", e)
        }

    private fun bacaIsi(isi: String): Mushaf {
        val akar = Json.parseToJsonElement(isi).jsonObject
        periksaFormat(akar)
        val awalHalaman = akar.larik("halaman").map { bacaPasangan(it.jsonArray) }
        val semuaAyat = akar.larik("ayat").map { bacaAyat(it.jsonArray) }
        periksaJumlah(awalHalaman.size, semuaAyat.size)
        return Mushaf(potongPerHalaman(awalHalaman, semuaAyat))
    }

    private fun periksaFormat(akar: JsonObject) {
        val format = akar["format"]?.jsonPrimitive?.int
        require(format == FORMAT_BUNDEL) { "Format bundel $format, seharusnya $FORMAT_BUNDEL" }
    }

    private fun periksaJumlah(
        jumlahHalaman: Int,
        jumlahAyat: Int,
    ) {
        require(jumlahHalaman == JUMLAH_HALAMAN) { "Jumlah halaman $jumlahHalaman, seharusnya $JUMLAH_HALAMAN" }
        require(jumlahAyat == JUMLAH_AYAT) { "Jumlah ayat $jumlahAyat, seharusnya $JUMLAH_AYAT" }
    }

    private fun bacaPasangan(dua: JsonArray): Pair<Int, Int> {
        require(dua.size == 2) { "Awal halaman harus [surat, ayat]" }
        return dua[0].jsonPrimitive.int to dua[1].jsonPrimitive.int
    }

    private fun bacaAyat(tiga: JsonArray): Ayat {
        require(tiga.size == UNSUR_AYAT) { "Ayat harus [surat, ayat, teks]" }
        return Ayat(tiga[0].jsonPrimitive.int, tiga[1].jsonPrimitive.int, tiga[2].jsonPrimitive.content)
    }

    private fun JsonObject.larik(nama: String): JsonArray =
        requireNotNull(this[nama]) {
            "Bagian '$nama' tidak ada"
        }.jsonArray

    private fun potongPerHalaman(
        awalHalaman: List<Pair<Int, Int>>,
        semuaAyat: List<Ayat>,
    ): List<Halaman> {
        val indeksAwal =
            awalHalaman.map { (surat, nomor) ->
                val indeks = semuaAyat.indexOfFirst { it.surat == surat && it.nomor == nomor }
                require(indeks >= 0) { "Halaman dimulai di ayat yang tidak ada: $surat:$nomor" }
                indeks
            }
        val berurutan = indeksAwal.first() == 0 && indeksAwal.zipWithNext().all { (a, b) -> b > a }
        require(berurutan) { "Awal halaman tidak berurutan" }
        return indeksAwal.mapIndexed { urutan, awal ->
            val akhir = indeksAwal.getOrElse(urutan + 1) { semuaAyat.size }
            Halaman(urutan + 1, semuaAyat.subList(awal, akhir))
        }
    }
}
