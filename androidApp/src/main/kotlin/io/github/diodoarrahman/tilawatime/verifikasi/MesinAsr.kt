package io.github.diodoarrahman.tilawatime.verifikasi

/** Laju sampel yang diminta model pengenal bacaan: 16.000 sampel per detik, satu saluran (ADR-0005). */
const val LAJU_SAMPEL_HZ = 16_000

/**
 * Mesin pengubah suara menjadi teks huruf gundul (tanpa harakat). Hanya mengenali; membandingkan dengan ayat
 * adalah tugas `Pencocok` (ADR-0017).
 *
 * Analogi: juru ketik yang hanya mendengar lalu mengetik apa adanya, tanpa tahu apa yang seharusnya dibaca.
 */
interface MesinAsr : AutoCloseable {
    /**
     * Mengubah satu potongan suara menjadi teks.
     *
     * @param sampel suara 16 kHz mono, nilai -1..1. Dipanggil dari thread latar: proses ini berat.
     */
    fun ubahKeTeks(sampel: FloatArray): String
}

/** Mesin gagal dimuat: berkas model hilang atau rusak, atau pustaka native tidak cocok dengan HP. */
class MesinGagalDimuat(
    pesan: String,
    penyebab: Throwable? = null,
) : Exception(pesan, penyebab)
