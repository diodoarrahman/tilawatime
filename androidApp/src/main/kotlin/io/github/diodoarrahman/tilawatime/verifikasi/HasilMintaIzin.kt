package io.github.diodoarrahman.tilawatime.verifikasi

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings

/** Hasil pengguna menjawab dialog izin mikrofon. */
enum class HasilMintaIzin {
    DIIZINKAN,

    /** Ditolak, tetapi dialog masih boleh muncul lagi: jelaskan dulu kenapa mikrofon dibutuhkan. */
    DITOLAK,

    /** Ditolak dengan "jangan tanya lagi": satu-satunya jalan lewat pengaturan HP, atau mode tanpa suara. */
    DITOLAK_PERMANEN,
}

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
): HasilMintaIzin =
    when {
        diizinkan -> HasilMintaIzin.DIIZINKAN
        perluPenjelasan -> HasilMintaIzin.DITOLAK
        else -> HasilMintaIzin.DITOLAK_PERMANEN
    }

/** `true` bila pengguna sudah mengizinkan aplikasi memakai mikrofon. */
fun izinMikrofonDiberikan(context: Context): Boolean =
    context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

/** Intent membuka halaman pengaturan aplikasi ini di HP, untuk pengguna yang menolak permanen. */
fun intentPengaturanAplikasi(context: Context): Intent =
    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
