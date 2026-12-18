package io.github.diodoarrahman.tilawatime.shared.verifikasi.pencocok

import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.HasilCocok
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.Pencocok
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.PermintaanPeriksa

/** Persentase ayat yang harus terverifikasi agar unit dihitung selesai. BR-04. */
const val AMBANG_AYAT_UNIT_PERSEN = 80

private const val PERSEN_PENUH = 100

/**
 * SEMENTARA sampai uji akurasi di aplikasi (PR 7, ADR-0018): dua kata dianggap sama bila kemiripan hurufnya
 * minimal sebesar ini. 0,75 memaafkan satu huruf salah dengar pada kata empat huruf.
 */
const val AMBANG_KEMIRIPAN_KATA_SEMENTARA = 0.75f

/** SEMENTARA (keputusan Diodo 18 Des 2026): ayat dengan kata sebanyak ini atau lebih disebut panjang. */
const val KATA_AYAT_PANJANG_MIN_SEMENTARA = 5

/** SEMENTARA: di ayat panjang sebanyak ini kata boleh terlewat; ayat pendek harus utuh. Batas v1 (ADR-0018). */
const val KATA_TERLEWAT_BOLEH_SEMENTARA = 1

/**
 * Pencocok bacaan berbasis kata. Fungsi murni: dipanggil ulang tiap ada potongan suara baru dengan SEMUA teks
 * yang sudah didengar sejak mulai.
 *
 * Langkah:
 * 1. Teks didengar dan kata ayat diubah ke kerangka huruf (lihat [kataKerangka]).
 * 2. Semua kata ayat unit disambung berurutan, lalu dicocokkan dengan kata didengar (lihat [sejajarkanKata]).
 *    Pencocokan mengikuti urutan, jadi kata dari ayat lain tidak bisa "mencuri" ayat yang diminta.
 * 3. Satu ayat terverifikasi bila kata yang cocok di dalamnya cukup banyak ([KATA_TERLEWAT_BOLEH_SEMENTARA]).
 * 4. Unit lulus bila minimal [AMBANG_AYAT_UNIT_PERSEN] persen ayat terverifikasi (BR-04).
 *
 * BR-21: ta'awudz dan basmalah di awal tidak perlu dibuang secara khusus. Kata didengar yang tidak punya
 * pasangan diabaikan, jadi bacaan dengan atau tanpa keduanya menghasilkan keputusan yang sama. Pada Al-Fatihah
 * ayat 1, basmalah adalah kata rujukan sendiri, sehingga bila tidak dibaca ayat itu tidak terverifikasi.
 */
class PencocokKata(
    private val ambangKemiripan: Float = AMBANG_KEMIRIPAN_KATA_SEMENTARA,
) : Pencocok {
    override fun cocokkan(
        permintaan: PermintaanPeriksa,
        potonganDidengar: List<String>,
    ): HasilCocok {
        val didengar = potonganDidengar.flatMap { kataKerangka(it) }
        val kataPerAyat = permintaan.ayat.map { ayat -> ayat.kata.flatMap { kataKerangka(it) } }
        val rujukan = kataPerAyat.flatten()
        val cocok = sejajarkanKata(didengar, rujukan, ambangKemiripan)

        val terverifikasi = mutableSetOf<Int>()
        var awal = 0
        kataPerAyat.forEachIndexed { indeks, kata ->
            val terlewat = (awal until awal + kata.size).count { !cocok[it] }
            if (terlewat <= kataBolehTerlewat(kata.size)) terverifikasi += indeks
            awal += kata.size
        }
        val lulus =
            permintaan.ayat.isNotEmpty() &&
                terverifikasi.size * PERSEN_PENUH >= permintaan.ayat.size * AMBANG_AYAT_UNIT_PERSEN
        return HasilCocok(ayatTerverifikasi = terverifikasi, unitLulus = lulus)
    }

    private fun kataBolehTerlewat(jumlahKata: Int): Int =
        if (jumlahKata >= KATA_AYAT_PANJANG_MIN_SEMENTARA) KATA_TERLEWAT_BOLEH_SEMENTARA else 0
}
