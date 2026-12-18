package io.github.diodoarrahman.tilawatime.shared.data.mushaf

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

const val JUMLAH_SURAT = 114
const val JUMLAH_JUZ = 30

/** Satu surat: nama Arab dan Latin disalin dari metadata Tanzil (L-07), tidak diketik. */
data class Surat(
    val nomor: Int,
    val jumlahAyat: Int,
    val nama: String,
    val namaLatin: String,
)

/** Awal sebuah juz: ayat [ayat] di surat [surat]. */
data class AwalJuz(
    val juz: Int,
    val surat: Int,
    val ayat: Int,
)

/** Daftar isi mushaf: 114 surat dan 30 juz, dibaca dari `daftar.json` hasil `scripts/mushaf`. */
class DaftarIsi(
    val surat: List<Surat>,
    val juz: List<AwalJuz>,
) {
    companion object {
        fun baca(isi: String): DaftarIsi =
            try {
                bacaIsi(isi)
            } catch (e: IllegalArgumentException) {
                throw BundelMushafRusak(e.message ?: "Daftar isi rusak", e)
            }

        private fun bacaIsi(isi: String): DaftarIsi {
            val akar = Json.parseToJsonElement(isi).jsonObject
            val surat =
                requireNotNull(akar["surat"]) { "Bagian 'surat' tidak ada" }.jsonArray.map {
                    val satu = it.jsonObject
                    Surat(
                        nomor = requireNotNull(satu["nomor"]).jsonPrimitive.int,
                        jumlahAyat = requireNotNull(satu["ayat"]).jsonPrimitive.int,
                        nama = requireNotNull(satu["arab"]).jsonPrimitive.content,
                        namaLatin = requireNotNull(satu["latin"]).jsonPrimitive.content,
                    )
                }
            val juz =
                requireNotNull(akar["juz"]) { "Bagian 'juz' tidak ada" }.jsonArray.mapIndexed { indeks, pasangan ->
                    val dua = pasangan.jsonArray
                    AwalJuz(indeks + 1, dua[0].jsonPrimitive.int, dua[1].jsonPrimitive.int)
                }
            require(surat.size == JUMLAH_SURAT) { "Jumlah surat ${surat.size}, seharusnya $JUMLAH_SURAT" }
            require(juz.size == JUMLAH_JUZ) { "Jumlah juz ${juz.size}, seharusnya $JUMLAH_JUZ" }
            return DaftarIsi(surat, juz)
        }
    }
}
