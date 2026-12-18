package io.github.diodoarrahman.tilawatime

import io.github.diodoarrahman.tilawatime.penjaga.ZonaWaktuAndroid
import io.github.diodoarrahman.tilawatime.shared.data.pengaturan.PenyimpananPengaturan
import io.github.diodoarrahman.tilawatime.shared.data.statistik.SumberStatistik
import io.github.diodoarrahman.tilawatime.ui.beranda.FormatTanggal
import io.github.diodoarrahman.tilawatime.ui.beranda.SumberBeranda
import io.github.diodoarrahman.tilawatime.ui.beranda.WaktuLokal
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val LOKAL_INDONESIA = Locale.forLanguageTag("id-ID")
private val POLA_TANGGAL = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", LOKAL_INDONESIA)

/** Tanggal dan nama hari dalam bahasa Indonesia dari nomor hari lokal (epoch day). */
private object FormatTanggalAndroid : FormatTanggal {
    override fun tanggalPanjang(hari: Long): String = LocalDate.ofEpochDay(hari).format(POLA_TANGGAL)

    override fun hariSingkat(hari: Long): String =
        LocalDate.ofEpochDay(hari).dayOfWeek.getDisplayName(TextStyle.NARROW, LOKAL_INDONESIA)
}

/** Merakit [SumberBeranda]: saldo, penanda, riwayat, pengaturan, jumlah aplikasi dikunci, jam, dan format tanggal. */
fun buatSumberBeranda(app: TilawaApplication): SumberBeranda =
    SumberBeranda(
        saldo = app.sumberSaldo,
        penanda = app.sumberPenanda,
        statistik = SumberStatistik(app.database.statistikDao()),
        pengaturan = PenyimpananPengaturan(app.database.pengaturanDao(), app.jam, ZonaWaktuAndroid),
        jumlahDikunci =
            app.database
                .daftarBlokirDao()
                .semua()
                .map { it.size },
        waktu = WaktuLokal(app.jam, ZonaWaktuAndroid, FormatTanggalAndroid),
    )
