package io.github.diodoarrahman.tilawatime.penjaga

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context

/**
 * Membaca kejadian dari `UsageStatsManager` (izin Usage Access, ADR-0003) lalu menerjemahkannya ke
 * [PeristiwaPemakaian]. Hanya bagian tipis di atas Android; aturannya ada di [KeadaanTampilan].
 */
class PembacaPeristiwaPemakaian(
    context: Context,
) {
    private val manajer = context.getSystemService(UsageStatsManager::class.java)

    /** Kejadian antara [dariMs] dan [sampaiMs] (jam dinding). Kosong bila izin belum diberikan. */
    fun baca(
        dariMs: Long,
        sampaiMs: Long,
    ): List<PeristiwaPemakaian> {
        val kejadian = manajer?.queryEvents(dariMs, sampaiMs) ?: return emptyList()
        val hasil = mutableListOf<PeristiwaPemakaian>()
        val event = UsageEvents.Event()
        while (kejadian.hasNextEvent()) {
            kejadian.getNextEvent(event)
            val jenis = terjemahkan(event.eventType) ?: continue
            hasil += PeristiwaPemakaian(jenis, event.packageName, event.timeStamp)
        }
        return hasil
    }

    private fun terjemahkan(tipe: Int): JenisPeristiwa? =
        when (tipe) {
            UsageEvents.Event.ACTIVITY_RESUMED -> JenisPeristiwa.KE_DEPAN
            UsageEvents.Event.ACTIVITY_PAUSED -> JenisPeristiwa.KE_LATAR
            UsageEvents.Event.SCREEN_INTERACTIVE -> JenisPeristiwa.LAYAR_MENYALA
            UsageEvents.Event.SCREEN_NON_INTERACTIVE -> JenisPeristiwa.LAYAR_MATI
            UsageEvents.Event.KEYGUARD_SHOWN -> JenisPeristiwa.KUNCI_TAMPIL
            UsageEvents.Event.KEYGUARD_HIDDEN -> JenisPeristiwa.KUNCI_HILANG
            else -> null
        }
}
