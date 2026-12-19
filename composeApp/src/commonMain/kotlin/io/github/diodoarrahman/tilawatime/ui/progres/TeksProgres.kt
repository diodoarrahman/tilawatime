package io.github.diodoarrahman.tilawatime.ui.progres

import io.github.diodoarrahman.tilawatime.shared.domain.progres.Lencana

/** Draf teks layar Progres. Teks ke pengguna = keputusan produk (PERLU-DIODO). */
object TeksProgres {
    const val JUDUL = "Progres"
    const val MENUJU_KHATAM = "Menuju khatam"
    const val STREAK = "Streak"
    const val BAGIAN_PER_MINGGU = "Bagian/minggu"
    const val JEDA_DARURAT = "Jeda darurat"
    const val BAGIAN_PER_HARI = "Bagian per hari"
    const val LENCANA = "Lencana"
    const val HARI_INI = "Hari ini"
    const val MEMUAT = "Memuat..."
    const val LENCANA_BARU_JUDUL = "Lencana baru!"
    const val LENCANA_BARU_TUTUP = "Oke"
    val NAMA_HARI = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

    fun halaman(
        sekarang: Int,
        total: Int,
    ) = "$sekarang dari $total halaman"

    fun persen(persen: Int) = "$persen%"

    fun hari(jumlah: Int) = "$jumlah hari"

    fun kali(jumlah: Int) = "$jumlah kali"

    fun namaLencana(lencana: Lencana): String =
        when (lencana) {
            is Lencana.Streak -> "Streak ${lencana.hari} hari"
            is Lencana.Juz -> "${lencana.jumlah} juz"
            Lencana.Khatam -> "Khatam"
        }
}
