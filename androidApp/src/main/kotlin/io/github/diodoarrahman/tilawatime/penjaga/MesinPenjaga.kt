package io.github.diodoarrahman.tilawatime.penjaga

import io.github.diodoarrahman.tilawatime.shared.domain.aturan.perluPeringatan
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Momen
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Saldo

/** Selang pencatatan pemakaian ke buku kas selama aplikasi diblokir tampil (BR-07; ADR-0006 menyarankan 5-10 detik). */
const val SELANG_CATAT_MS = 5_000L

private const val MS_PER_DETIK = 1_000L

/** Data yang dibaca penjaga tiap putaran (±1 detik). */
data class MasukanPenjaga(
    /** Aplikasi yang benar-benar tampil di layar sekarang (lihat [KeadaanTampilan.paketTampil]). */
    val paketTampil: String?,
    val diblokir: Set<String>,
    /** Aplikasi yang sedang dalam jeda darurat; tidak dihitung dan tidak dicegat. */
    val dalamJeda: Set<String>,
    val saldoDetik: Long,
    val sekarang: Momen,
)

/** Perintah yang diminta mesin; pelaksananya (layanan Android) yang menjalankan. */
sealed interface AksiPenjaga {
    /** Catat pemakaian [paket] dari [mulai] sampai [selesai] ke buku kas (BR-07, BR-12). */
    data class CatatPemakaian(
        val paket: String,
        val mulai: Momen,
        val selesai: Momen,
    ) : AksiPenjaga

    /** Saldo habis dan aplikasi diblokir tampil: tutupi dengan layar pencegat. */
    data class TampilkanPencegat(
        val paket: String,
    ) : AksiPenjaga

    /** Saldo tinggal 1 menit (BR-07). Dikirim sekali per "turun ke bawah ambang". */
    data object Peringatkan : AksiPenjaga

    /** Aplikasi yang diblokir tidak lagi tampil: pencegat (bila ada) harus dilepas. */
    data object SembunyikanPencegat : AksiPenjaga
}

/**
 * Otak kecil penjaga: dari "apa yang tampil" + "saldo" memutuskan apa yang harus dilakukan.
 * Fungsi murni berkeadaan (tanpa Android), dites di test unit. TIDAK memuat aturan saldo: pengurangan
 * saldo dikerjakan `PencatatSaldo` milik M4; mesin ini hanya melaporkan lama aplikasi tampil.
 *
 * Analogi: petugas parkir bermeteran. Ia hanya menyalakan meteran saat mobil tertentu ada di tempat dan
 * melapor tiap beberapa detik; tarifnya urusan kasir (M4).
 */
class MesinPenjaga {
    private var paketAktif: String? = null
    private var mulaiPotongan: Momen? = null
    private var pencegatUntuk: String? = null

    // Saldo pada putaran sebelumnya; peringatan BR-07 muncul saat saldo MELEWATI ambang (aturan M4: perluPeringatan).
    private var saldoSebelumnya = Long.MAX_VALUE

    fun tik(masukan: MasukanPenjaga): List<AksiPenjaga> {
        val sasaran = masukan.paketTampil?.takeIf { it in masukan.diblokir && it !in masukan.dalamJeda }
        val aksi = mutableListOf<AksiPenjaga>()
        val sudahBerjalan = if (sasaran == paketAktif) detikBerjalan(masukan.sekarang) else 0L

        if (sasaran != paketAktif) tutupPotongan(masukan.sekarang)?.let(aksi::add)
        when {
            sasaran == null -> {
                aksi += lepasPencegat()
            }

            masukan.saldoDetik - sudahBerjalan <= 0L -> {
                tutupPotongan(masukan.sekarang)?.let(aksi::add)
                aksi += tampilkanPencegat(sasaran)
            }

            else -> {
                aksi += hitungPemakaian(sasaran, masukan, sudahBerjalan)
            }
        }
        return aksi
    }

    /** Aplikasi diblokir tampil dan saldo masih ada: lanjutkan potongan, catat bila sudah cukup lama. */
    private fun hitungPemakaian(
        sasaran: String,
        masukan: MasukanPenjaga,
        sudahBerjalan: Long,
    ): List<AksiPenjaga> {
        val aksi = mutableListOf<AksiPenjaga>()
        pencegatUntuk = null
        if (paketAktif == null) {
            paketAktif = sasaran
            mulaiPotongan = masukan.sekarang
        } else if (selangTerlampaui(masukan.sekarang)) {
            tutupPotongan(masukan.sekarang)?.let(aksi::add)
            paketAktif = sasaran
            mulaiPotongan = masukan.sekarang
        }
        aksi += peringatanBila(masukan.saldoDetik - sudahBerjalan)
        return aksi
    }

    private fun detikBerjalan(sekarang: Momen): Long =
        mulaiPotongan?.let { (sekarang.monotonikMs - it.monotonikMs) / MS_PER_DETIK } ?: 0L

    private fun selangTerlampaui(sekarang: Momen): Boolean =
        mulaiPotongan?.let { sekarang.monotonikMs - it.monotonikMs >= SELANG_CATAT_MS } ?: false

    /** Menutup potongan yang berjalan; mengembalikan perintah catat bila ada isinya. */
    private fun tutupPotongan(selesai: Momen): AksiPenjaga.CatatPemakaian? {
        val paket = paketAktif
        val mulai = mulaiPotongan
        paketAktif = null
        mulaiPotongan = null
        return if (paket != null && mulai != null && selesai.monotonikMs > mulai.monotonikMs) {
            AksiPenjaga.CatatPemakaian(paket, mulai, selesai)
        } else {
            null
        }
    }

    private fun tampilkanPencegat(paket: String): List<AksiPenjaga> =
        if (pencegatUntuk == paket) {
            emptyList()
        } else {
            pencegatUntuk = paket
            listOf(AksiPenjaga.TampilkanPencegat(paket))
        }

    private fun lepasPencegat(): List<AksiPenjaga> =
        if (pencegatUntuk != null) {
            pencegatUntuk = null
            listOf(AksiPenjaga.SembunyikanPencegat)
        } else {
            emptyList()
        }

    private fun peringatanBila(saldoSisa: Long): List<AksiPenjaga> {
        val perlu = perluPeringatan(Saldo(saldoSebelumnya), Saldo(saldoSisa))
        saldoSebelumnya = saldoSisa
        return if (perlu) listOf(AksiPenjaga.Peringatkan) else emptyList()
    }
}
