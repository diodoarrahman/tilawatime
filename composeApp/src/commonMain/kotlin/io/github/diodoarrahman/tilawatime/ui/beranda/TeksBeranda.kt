package io.github.diodoarrahman.tilawatime.ui.beranda

/** Draf teks Beranda. Teks ke pengguna = keputusan produk (PERLU-DIODO). Tanpa nama: v1 tidak punya akun. */
object TeksBeranda {
    const val SAPAAN = "Assalamu'alaikum"
    const val AJAKAN = "Siap baca 1 bagian hari ini?"
    const val SALDO = "Saldo waktu layar"
    const val LANJUT = "Lanjut tilawah"
    const val TANPA_SUARA = "Tanpa suara"
    const val DZIKIR = "Dzikir"
    const val ATUR = "Atur"
    const val MEMUAT = "Memuat..."
    const val BELUM_ADA_PENANDA = "Mulai dari awal"

    fun menit(menit: Long) = "$menit mnt"

    fun bisaDitabung(maks: Int) = "Bisa ditabung sampai $maks"

    fun tambahMenit(menit: String) = "+$menit menit"

    fun halaman(nomor: Int) = "halaman $nomor"

    fun aplikasiDikunci(jumlah: Int) = "$jumlah aplikasi dikunci"
}
