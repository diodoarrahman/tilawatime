package io.github.diodoarrahman.tilawatime

import io.github.diodoarrahman.tilawatime.penjaga.ZonaWaktuAndroid
import io.github.diodoarrahman.tilawatime.shared.data.statistik.SumberStatistik
import io.github.diodoarrahman.tilawatime.ui.progres.SumberProgres

/** Merakit [SumberProgres]: riwayat dari buku kas, penanda tilawah, jam, dan zona waktu perangkat. */
fun buatSumberProgres(app: TilawaApplication): SumberProgres =
    SumberProgres(
        statistik = SumberStatistik(app.database.statistikDao()),
        penanda = app.sumberPenanda,
        jam = app.jam,
        zona = ZonaWaktuAndroid,
    )
