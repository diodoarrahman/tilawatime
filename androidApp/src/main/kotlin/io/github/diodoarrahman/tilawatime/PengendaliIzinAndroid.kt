package io.github.diodoarrahman.tilawatime

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import io.github.diodoarrahman.tilawatime.penjaga.IzinPenjaga
import io.github.diodoarrahman.tilawatime.penjaga.IzinUsageAccess
import io.github.diodoarrahman.tilawatime.penjaga.PengawasPenjaga
import io.github.diodoarrahman.tilawatime.penjaga.PenjagaService
import io.github.diodoarrahman.tilawatime.penjaga.ZonaWaktuAndroid
import io.github.diodoarrahman.tilawatime.shared.data.pengaturan.PenyimpananPengaturan
import io.github.diodoarrahman.tilawatime.ui.onboarding.JenisIzin
import io.github.diodoarrahman.tilawatime.ui.onboarding.PengendaliIzin
import io.github.diodoarrahman.tilawatime.ui.onboarding.StatusIzin
import io.github.diodoarrahman.tilawatime.ui.onboarding.SumberOnboarding

/**
 * Jembatan layar onboarding ke Android: membaca status tiga izin lewat [IzinPenjaga] dan membuka layar pengaturan
 * sistem yang sesuai. Optimasi baterai hanya dibuka sebagai daftar sistem, tanpa izin khusus (ADR-0014).
 */
private class PengendaliIzinAndroid(
    private val app: TilawaApplication,
) : PengendaliIzin {
    private val izinPenjaga = IzinPenjaga(app)

    override val merek: String get() = Build.MANUFACTURER.orEmpty()

    override fun status(): StatusIzin =
        StatusIzin(
            aksesPenggunaan = izinPenjaga.usageDiberikan(),
            tampilDiAtas = izinPenjaga.overlayDiberikan(),
            notifikasi = izinPenjaga.notifikasiDiberikan(),
        )

    override fun bukaPengaturan(izin: JenisIzin) {
        val intent =
            when (izin) {
                JenisIzin.AKSES_PENGGUNAAN -> {
                    IzinUsageAccess(app).intentPengaturan()
                }

                JenisIzin.TAMPIL_DI_ATAS -> {
                    Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${app.packageName}"))
                }

                JenisIzin.NOTIFIKASI -> {
                    Intent(
                        Settings.ACTION_APP_NOTIFICATION_SETTINGS,
                    ).putExtra(Settings.EXTRA_APP_PACKAGE, app.packageName)
                }
            }
        app.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    override fun bukaPengaturanBaterai() {
        val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
        app.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    override fun mulaiPenjaga() {
        PenjagaService.mulai(app)
        PengawasPenjaga.jadwalkan(app)
    }
}

/** Merakit yang dibutuhkan onboarding: penyimpanan pengaturan (status selesai, persetujuan BR-19) dan izin. */
fun buatSumberOnboarding(app: TilawaApplication): SumberOnboarding =
    SumberOnboarding(PenyimpananPengaturan(app.database.pengaturanDao(), app.jam, ZonaWaktuAndroid))

fun buatPengendaliIzin(app: TilawaApplication): PengendaliIzin = PengendaliIzinAndroid(app)
