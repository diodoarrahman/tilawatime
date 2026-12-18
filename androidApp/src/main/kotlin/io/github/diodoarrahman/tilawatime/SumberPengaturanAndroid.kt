package io.github.diodoarrahman.tilawatime

import io.github.diodoarrahman.tilawatime.penjaga.PenjagaService
import io.github.diodoarrahman.tilawatime.penjaga.ZonaWaktuAndroid
import io.github.diodoarrahman.tilawatime.shared.data.pengaturan.HapusSemuaData
import io.github.diodoarrahman.tilawatime.shared.data.pengaturan.PenyimpananPengaturan
import io.github.diodoarrahman.tilawatime.ui.pengaturan.SumberPengaturan
import kotlinx.coroutines.flow.map

/**
 * Merakit [SumberPengaturan] dari objek-objek aplikasi: penyimpanan pengaturan, jumlah aplikasi yang dikunci,
 * dan "Hapus semua data" (hentikan penjaga lalu kosongkan database, BR-18).
 */
fun buatSumberPengaturan(app: TilawaApplication): SumberPengaturan {
    val penyimpanan = buatPenyimpananPengaturan(app)
    val hapus = HapusSemuaData(app.database) { PenjagaService.hentikan(app) }
    return SumberPengaturan(
        penyimpanan = penyimpanan,
        jumlahDikunci =
            app.database
                .daftarBlokirDao()
                .semua()
                .map { it.size },
        hapusSemuaData = hapus::jalankan,
        versiAplikasi = versiAplikasi(app),
    )
}

/**
 * Penyimpanan pengaturan di atas database aplikasi. Tanpa keadaan sendiri (semua ada di Room), jadi aman dibuat
 * lebih dari satu kali: layar Pengaturan dan saldo membaca baris yang sama.
 */
fun buatPenyimpananPengaturan(app: TilawaApplication): PenyimpananPengaturan =
    PenyimpananPengaturan(app.database.pengaturanDao(), app.jam, ZonaWaktuAndroid)

private fun versiAplikasi(app: TilawaApplication): String =
    runCatching { app.packageManager.getPackageInfo(app.packageName, 0).versionName }.getOrNull().orEmpty()
