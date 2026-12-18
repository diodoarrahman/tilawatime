package io.github.diodoarrahman.tilawatime.penjaga

/**
 * Menyaring daftar aplikasi yang boleh dipilih untuk diblokir. Fungsi murni: tidak menyentuh Android,
 * jadi bisa dites tanpa HP.
 *
 * BR-09: telepon, SMS, dan Pengaturan HP tidak pernah bisa diblokir (jalur darurat dan jalan pulang
 * pengguna). TilawaTime sendiri juga tidak boleh memblokir dirinya.
 */
object PenyaringAplikasi {
    /**
     * @param semua seluruh aplikasi berikon peluncur
     * @param terlindungi paket yang dilarang diblokir (BR-09), dari [PembacaPaketTerlindungi]
     * @param paketSendiri paket TilawaTime
     * @return aplikasi yang boleh dicentang, tanpa duplikat, urut abjad nama
     */
    fun yangBisaDipilih(
        semua: List<AplikasiPeluncur>,
        terlindungi: Set<String>,
        paketSendiri: String,
    ): List<AplikasiPeluncur> =
        semua
            .filter { it.paket != paketSendiri && it.paket !in terlindungi }
            .distinctBy { it.paket }
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.label })
}
