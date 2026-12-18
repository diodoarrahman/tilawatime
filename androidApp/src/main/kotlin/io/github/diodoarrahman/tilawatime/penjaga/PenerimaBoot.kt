package io.github.diodoarrahman.tilawatime.penjaga

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Menyalakan lagi penjaga setelah HP restart atau aplikasi diperbarui.
 *
 * Sesi pemakaian yang terbuka saat HP mati tidak perlu "ditutup" secara khusus (ADR-0006): sesi hanya hidup
 * di memori [MesinPenjaga], jadi mesin baru otomatis mulai bersih. Sisa paling banyak [SELANG_CATAT_MS]
 * pemakaian terakhir tidak tercatat, ke arah menguntungkan pengguna.
 */
class PenerimaBoot : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        val aksi = intent.action
        if (aksi != Intent.ACTION_BOOT_COMPLETED && aksi != Intent.ACTION_MY_PACKAGE_REPLACED) return
        PengawasPenjaga.jadwalkan(context)
        if (StatusPenjaga(context).diinginkan) PenjagaService.mulai(context)
    }
}
