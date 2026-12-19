package io.github.diodoarrahman.tilawatime

import io.github.diodoarrahman.tilawatime.penjaga.ZonaWaktuAndroid
import io.github.diodoarrahman.tilawatime.shared.data.pengaturan.PenyimpananPengaturan
import io.github.diodoarrahman.tilawatime.ui.tanpasuara.SumberTanpaSuara

/** Merakit [SumberTanpaSuara] dari kontrak saldo yang sama dengan layar mushaf dan penjaga (ADR-0012). */
fun buatSumberTanpaSuara(app: TilawaApplication): SumberTanpaSuara =
    SumberTanpaSuara(
        penanda = app.sumberPenanda,
        pencatat = app.pencatatSaldo,
        jam = app.jam,
        pengaturan = PenyimpananPengaturan(app.database.pengaturanDao(), app.jam, ZonaWaktuAndroid),
    )
