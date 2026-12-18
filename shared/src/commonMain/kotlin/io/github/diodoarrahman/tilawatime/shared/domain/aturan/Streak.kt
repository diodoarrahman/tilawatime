package io.github.diodoarrahman.tilawatime.shared.domain.aturan

/**
 * Streak berjalan: jumlah hari kalender lokal berturut-turut yang punya minimal 1 unit selesai (BR-17).
 *
 * [hariSelesai] berisi nomor hari lokal (lihat [hariLokal]) yang punya unit selesai, suara maupun
 * tanpa suara. Yang dihitung hanya unit yang menambah menit
 * (`HasilUnit.Bertambah`, termasuk yang terpotong batas saldo). Bacaan ulang yang +0 tidak membuat hari itu "selesai".
 *
 * Hari ini yang belum ada unitnya belum memutus streak: hitungan dimulai dari kemarin. Streak baru putus
 * saat hari berganti tanpa ada unit. Hari di masa depan (jam dinding dimundurkan) diabaikan.
 * Analogi: rantai tanda centang di kalender; hari ini masih boleh kosong sampai tengah malam.
 */
fun streakBerjalan(
    hariSelesai: Set<Long>,
    hariIni: Long,
): Int {
    var hari = if (hariIni in hariSelesai) hariIni else hariIni - 1
    var panjang = 0
    while (hari in hariSelesai) {
        panjang++
        hari--
    }
    return panjang
}
