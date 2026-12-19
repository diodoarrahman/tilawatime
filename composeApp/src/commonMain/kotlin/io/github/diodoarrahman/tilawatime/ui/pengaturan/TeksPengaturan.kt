package io.github.diodoarrahman.tilawatime.ui.pengaturan

/**
 * Draf teks layar Pengaturan. Teks ke pengguna = keputusan produk (PERLU-DIODO), jadi dikumpulkan di satu tempat
 * dan didaftarkan di bagian "Butuh keputusan saya" PR.
 */
object TeksPengaturan {
    const val JUDUL = "Pengaturan"
    const val ATURAN_MAIN = "Aturan main"
    const val MENIT_PER_BAGIAN = "Menit per bagian"
    const val KETERANGAN_MENIT = "Waktu layar yang kamu dapat setiap menyelesaikan 1 bagian."
    const val KURANGI = "Kurangi menit per bagian"
    const val TAMBAH = "Tambah menit per bagian"
    const val APLIKASI_DIKUNCI = "Aplikasi yang dikunci"
    const val PRIVASI = "Privasi"
    const val ANALITIK = "Data pemakaian anonim"
    const val ANALITIK_KETERANGAN = "Membantu kami melihat fitur mana yang berguna. Mati sampai kamu menyalakannya."
    const val CRASH = "Laporan crash"
    const val CRASH_KETERANGAN = "Mengirim laporan bila aplikasi berhenti tiba-tiba. Mati sampai kamu menyalakannya."
    const val HAPUS = "Hapus semua data saya"
    const val HAPUS_KETERANGAN = "Tidak bisa dibatalkan"
    const val HAPUS_JUDUL_DIALOG = "Hapus semua data?"
    const val HAPUS_ISI_DIALOG =
        "Saldo, riwayat bacaan, daftar aplikasi yang dikunci, dan pengaturan dihapus dari HP ini. " +
            "Tidak bisa dibatalkan."
    const val HAPUS_YA = "Hapus"
    const val BATAL = "Batal"
    const val TENTANG = "Tentang"
    const val TENTANG_KETERANGAN = "Sumber teks, lisensi, dan laporan kesalahan"

    fun menit(menit: Int) = "$menit mnt"

    fun berlakuBesok(menit: Int) = "Berlaku mulai besok: $menit mnt"

    fun jumlahAplikasi(jumlah: Int) = "$jumlah aplikasi"
}
