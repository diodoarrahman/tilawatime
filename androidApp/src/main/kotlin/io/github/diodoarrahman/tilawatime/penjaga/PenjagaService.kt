package io.github.diodoarrahman.tilawatime.penjaga

import android.app.KeyguardManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.ServiceCompat
import io.github.diodoarrahman.tilawatime.TilawaApplication
import io.github.diodoarrahman.tilawatime.shared.data.db.KejadianPerlindunganEntity
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Momen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Selang pembacaan Usage Access. Menentukan keterlambatan deteksi (ADR-0003: ±1 detik). */
private const val SELANG_TIK_MS = 1_000L

/** Saat penjaga baru menyala, baca kejadian sejauh ini ke belakang untuk tahu aplikasi mana yang sudah terbuka. */
private const val JENDELA_AWAL_MS = 10 * 60 * 1_000L

/** Jendela baca biasa; cukup lebar bila layanan sempat tertahan. */
private const val JENDELA_BIASA_MS = 60_000L

private const val JENIS_IZIN_DICABUT = "IZIN_DICABUT"
private const val JENIS_LAYANAN_MATI = "LAYANAN_MATI"

/**
 * Penjaga blokir: layanan latar (foreground service) yang tiap ±1 detik bertanya "aplikasi apa yang tampil?"
 * lalu menyuruh [MesinPenjaga] memutuskan. Tipe `specialUse` (ADR-0014).
 */
class PenjagaService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var putaran: Job? = null
    private lateinit var overlay: PencegatOverlay

    private val app get() = application as TilawaApplication

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        overlay = PencegatOverlay(this) { paket -> scope.launch { jedaSelesai(paket) } }
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int,
    ): Int {
        NotifikasiPenjaga.siapkanKanal(this)
        ServiceCompat.startForeground(
            this,
            NotifikasiPenjaga.ID_TETAP,
            NotifikasiPenjaga.tetap(this),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
        )
        if (putaran?.isActive != true) putaran = scope.launch { jagaTerus() }
        return START_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        overlay.sembunyikan()
        if (StatusPenjaga(this).diinginkan) laporkanMati(JENIS_LAYANAN_MATI)
        super.onDestroy()
    }

    private suspend fun jagaTerus() {
        val pembaca = PembacaPeristiwaPemakaian(this)
        val izin = IzinPenjaga(this)
        val status = StatusPenjaga(this)
        val mesin = MesinPenjaga()
        var keadaan = KeadaanTampilan()
        var terakhirBacaMs: Long? = null
        var izinSedangMati = false
        var pertama = true

        while (scope.isActive) {
            val sekarang = app.jam.sekarang()
            status.detakTerakhirMs = sekarang.dindingMs
            val sehat = izin.intiLengkap()
            if (sehat != !izinSedangMati) {
                izinSedangMati = !sehat
                if (izinSedangMati) laporkanMati(JENIS_IZIN_DICABUT) else NotifikasiPenjaga.hapusNonaktif(this)
            }
            if (sehat) {
                val jendela = if (pertama) JENDELA_AWAL_MS else JENDELA_BIASA_MS
                val dari = JendelaBaca.awal(terakhirBacaMs, sekarang.dindingMs, jendela)
                keadaan = keadaan.terapkan(pembaca.baca(dari, sekarang.dindingMs))
                terakhirBacaMs = sekarang.dindingMs
                pertama = false
                keadaan = keadaan.selarasDenganSistem(this)
                jalankan(mesin, keadaan, sekarang)
            }
            delay(SELANG_TIK_MS)
        }
    }

    private suspend fun jalankan(
        mesin: MesinPenjaga,
        keadaan: KeadaanTampilan,
        sekarang: Momen,
    ) {
        val diblokir =
            app.database
                .daftarBlokirDao()
                .semua()
                .map { daftar -> daftar.map { it.paket }.toSet() }
                .first()
        val saldo =
            app.sumberSaldo.saldo
                .first()
                .detik
        val aksi =
            mesin.tik(
                MasukanPenjaga(
                    paketTampil = keadaan.paketTampil,
                    diblokir = diblokir,
                    dalamJeda = app.jedaAktif.yangAktif(sekarang),
                    saldoDetik = saldo,
                    sekarang = sekarang,
                ),
            )
        aksi.forEach { laksanakan(it) }
    }

    private suspend fun laksanakan(aksi: AksiPenjaga) {
        when (aksi) {
            is AksiPenjaga.CatatPemakaian -> app.pencatatSaldo.catatPemakaian(aksi.paket, aksi.mulai, aksi.selesai)
            is AksiPenjaga.TampilkanPencegat -> tampilkanPencegat(aksi.paket)
            AksiPenjaga.SembunyikanPencegat -> withContext(Dispatchers.Main) { overlay.sembunyikan() }
            AksiPenjaga.Peringatkan -> NotifikasiPenjaga.tampilkanSatuMenit(this)
        }
    }

    private suspend fun tampilkanPencegat(paket: String) {
        val nama =
            app.database
                .daftarBlokirDao()
                .semua()
                .first()
                .firstOrNull { it.paket == paket }
                ?.label ?: paket
        withContext(Dispatchers.Main) { overlay.tampilkan(paket, nama) }
        val lama = app.jedaDarurat.hitungMundurBerikutnya()
        withContext(Dispatchers.Main) { overlay.isiHitungMundur(lama) }
    }

    private suspend fun jedaSelesai(paket: String) {
        app.jedaDarurat.catatJeda(paket)
        app.jedaAktif.berikan(paket, app.jam.sekarang())
    }

    /** BR-14: notifikasi "Perlindungan nonaktif" + catatan kejadian. */
    private fun laporkanMati(jenis: String) {
        NotifikasiPenjaga.tampilkanNonaktif(this)
        val wm = app.jam.sekarang().dindingMs
        CoroutineScope(Dispatchers.IO).launch {
            val entri = KejadianPerlindunganEntity(jenis = jenis, waktuDindingMs = wm)
            app.database.kejadianPerlindunganDao().tambah(entri)
        }
    }

    companion object {
        /** Menyalakan penjaga (aman dipanggil berulang). */
        fun mulai(context: Context) {
            StatusPenjaga(context).diinginkan = true
            context.startForegroundService(Intent(context, PenjagaService::class.java))
        }

        /** Mematikan penjaga atas kemauan pengguna (daftar blokir kosong): bukan "mati" menurut BR-14. */
        fun hentikan(context: Context) {
            StatusPenjaga(context).diinginkan = false
            context.stopService(Intent(context, PenjagaService::class.java))
        }
    }
}

/** Status layar dari sistem lebih tepercaya daripada kejadian yang mungkin terlambat. */
private fun KeadaanTampilan.selarasDenganSistem(context: Context): KeadaanTampilan {
    val menyala = context.getSystemService(PowerManager::class.java)?.isInteractive ?: true
    val terkunci = context.getSystemService(KeyguardManager::class.java)?.isKeyguardLocked ?: false
    return copy(layarMenyala = menyala, kunciTampil = terkunci)
}
