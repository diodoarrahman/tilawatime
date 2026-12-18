package io.github.diodoarrahman.tilawatime.penjaga

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Momen

/** Lama satu jeda darurat berlaku: 5 menit (BR-08, keputusan F-001). */
const val LAMA_JEDA_DARURAT_MS = 5 * 60 * 1_000L

/**
 * Aplikasi yang sedang dalam jeda darurat (BR-08): tidak dicegat dan tidak memakai saldo selama
 * [LAMA_JEDA_DARURAT_MS]. Habisnya jeda dihitung dengan jam monotonik (BR-12), jadi memundurkan jam HP tidak
 * memperpanjangnya. Hanya di memori: restart HP mengakhiri jeda.
 */
class JedaAktif {
    private val berakhirMonotonikMs = mutableMapOf<String, Long>()

    @Synchronized
    fun berikan(
        paket: String,
        sekarang: Momen,
    ) {
        berakhirMonotonikMs[paket] = sekarang.monotonikMs + LAMA_JEDA_DARURAT_MS
    }

    /** Paket yang jedanya masih berlaku pada [sekarang]. */
    @Synchronized
    fun yangAktif(sekarang: Momen): Set<String> {
        berakhirMonotonikMs.entries.removeAll { it.value <= sekarang.monotonikMs }
        return berakhirMonotonikMs.keys.toSet()
    }
}
