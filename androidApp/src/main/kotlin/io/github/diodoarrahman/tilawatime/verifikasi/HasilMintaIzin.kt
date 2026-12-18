package io.github.diodoarrahman.tilawatime.verifikasi

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.HasilIzinMikrofon

/**
 * Menerjemahkan jawaban dialog izin. Hanya berlaku SETELAH dialog muncul: sebelum izin pernah diminta,
 * Android juga melaporkan "tidak perlu penjelasan", jadi fungsi ini tidak boleh dipakai untuk menebak
 * status sebelum meminta.
 *
 * @param perluPenjelasan hasil `shouldShowRequestPermissionRationale` sesudah jawaban datang.
 */
fun hasilMintaIzin(
    diizinkan: Boolean,
    perluPenjelasan: Boolean,
): HasilIzinMikrofon =
    when {
        diizinkan -> HasilIzinMikrofon.DIIZINKAN
        perluPenjelasan -> HasilIzinMikrofon.DITOLAK
        else -> HasilIzinMikrofon.DITOLAK_PERMANEN
    }

/** `true` bila pengguna sudah mengizinkan aplikasi memakai mikrofon. */
fun izinMikrofonDiberikan(context: Context): Boolean =
    context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

/** Intent membuka halaman pengaturan aplikasi ini di HP, untuk pengguna yang menolak permanen. */
fun intentPengaturanAplikasi(context: Context): Intent =
    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
