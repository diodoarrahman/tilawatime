package io.github.diodoarrahman.tilawatime.ui.onboarding

/** Draf teks onboarding. Teks ke pengguna = keputusan produk (PERLU-DIODO). */
object TeksOnboarding {
    const val SAMBUTAN_JUDUL = "Baca dulu, baru scroll."
    const val SAMBUTAN_1 = "Aplikasi yang kamu pilih terkunci sampai kamu membaca."
    const val SAMBUTAN_2 = "Setiap 1 bagian yang kamu baca memberi menit waktu layar."
    const val SAMBUTAN_3 = "Semua berjalan di HP-mu, tanpa akun."
    const val MULAI = "Mulai"

    const val IZIN_JUDUL = "Beri izin penjaga"
    const val IZIN_KETERANGAN =
        "Penjaga butuh tiga izin ini untuk tahu aplikasi yang terbuka dan mengunci yang kamu pilih."
    const val IZIN_AKSES = "Akses penggunaan"
    const val IZIN_AKSES_KET = "Untuk tahu aplikasi apa yang sedang terbuka."
    const val IZIN_DI_ATAS = "Tampil di atas aplikasi lain"
    const val IZIN_DI_ATAS_KET = "Untuk menutup aplikasi yang terkunci dengan layar baca."
    const val IZIN_NOTIFIKASI = "Notifikasi"
    const val IZIN_NOTIFIKASI_KET = "Untuk peringatan 1 menit sebelum waktu habis dan bila perlindungan mati."
    const val AKTIFKAN = "Aktifkan"
    const val AKTIF = "Aktif"
    const val LANJUT_IZIN = "Lanjut setelah semua aktif"
    const val LANJUT_IZIN_INTI = "Lanjut"
    const val BATERAI_JUDUL = "Penghemat baterai"
    const val BATERAI_KETERANGAN =
        "Sebagian HP mematikan aplikasi latar untuk hemat baterai. Pilih TilawaTime sebagai \"tidak dibatasi\" " +
            "supaya penjaga tidak ikut mati."
    const val BATERAI_BUKA = "Buka pengaturan baterai"

    const val APP_JUDUL = "Pilih aplikasi yang dikunci"
    const val LANJUT = "Lanjut"

    const val UJI_JUDUL = "Uji baca"
    const val UJI_KETERANGAN = "Baca bagian pertama dengan suara untuk mendapat waktu layar awal."
    const val UJI_LEWATI = "Lewati, baca nanti"

    const val PERSETUJUAN_JUDUL = "Bantu perbaiki aplikasi?"
    const val PERSETUJUAN_KETERANGAN =
        "Keduanya mati sampai kamu menyalakannya, dan bisa diubah kapan saja di Pengaturan."
    const val ANALITIK = "Data pemakaian anonim"
    const val CRASH = "Laporan crash"
    const val SELESAI = "Selesai"

    /** Petunjuk penghemat baterai menurut merek HP (teks draf). */
    fun tipBaterai(merek: String): String {
        val m = merek.lowercase()
        return when {
            listOf("xiaomi", "redmi", "poco").any { it in m } -> {
                "Xiaomi/Redmi/POCO: Info aplikasi > Hemat baterai > Tanpa batasan, lalu kunci aplikasi di Recents."
            }

            "samsung" in m -> {
                "Samsung: Baterai > Batas penggunaan di latar > hapus TilawaTime dari daftar \"tidur\"."
            }

            listOf("oppo", "realme", "oneplus").any { it in m } -> {
                "OPPO/Realme/OnePlus: Info aplikasi > Penggunaan baterai > izinkan aktivitas latar dan mulai otomatis."
            }

            "vivo" in m || "iqoo" in m -> {
                "Vivo: Baterai > Konsumsi latar > izinkan aktivitas latar untuk TilawaTime."
            }

            listOf("huawei", "honor").any { it in m } -> {
                "Huawei/Honor: Peluncuran aplikasi > TilawaTime > kelola manual, nyalakan semua."
            }

            else -> {
                "Cari TilawaTime di daftar lalu pilih \"Tidak dibatasi\" atau \"Jangan optimalkan\"."
            }
        }
    }
}
