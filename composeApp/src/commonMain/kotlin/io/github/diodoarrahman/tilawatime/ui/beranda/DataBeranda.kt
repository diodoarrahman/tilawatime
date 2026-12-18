package io.github.diodoarrahman.tilawatime.ui.beranda

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.github.diodoarrahman.tilawatime.shared.data.pengaturan.PengaturanPengguna
import io.github.diodoarrahman.tilawatime.shared.data.statistik.RiwayatBaca
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.DETIK_PER_MENIT
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.MAKS_SALDO_DETIK
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.MenitPerUnit
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.detikPerUnit
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.hariLokal
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.IdUnit
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.ModeBaca
import io.github.diodoarrahman.tilawatime.ui.mushaf.MuatanMushaf
import io.github.diodoarrahman.tilawatime.ui.mushaf.StatusMuatan
import io.github.diodoarrahman.tilawatime.ui.mushaf.rememberStatusMuatan
import kotlinx.coroutines.flow.combine

/** Satu lingkaran di baris 7 hari: huruf hari dan apakah hari itu ada bagian yang selesai (BR-17). */
data class HariBaca(
    val huruf: String,
    val selesai: Boolean,
    val hariIni: Boolean,
)

/** Semua yang ditampilkan Beranda. */
data class DataBeranda(
    val tanggal: String,
    val tujuhHari: List<HariBaca>,
    val saldoDetik: Long,
    val persenSaldo: Float,
    val menitSuara: Long,
    val menitTanpaSuara: String,
    val surat: String?,
    val halaman: Int?,
    val jumlahDikunci: Int,
)

private const val JUMLAH_HARI_BARIS = 7

/** Hari mana saja (dari terlama sampai [hariIni]) yang punya minimal satu bagian selesai (BR-17). */
internal fun tujuhHariSelesai(
    hariDenganUnit: Set<Long>,
    hariIni: Long,
): List<Boolean> = (JUMLAH_HARI_BARIS - 1 downTo 0).map { (hariIni - it) in hariDenganUnit }

/** Menggabungkan saldo, penanda, riwayat, dan pengaturan menjadi [DataBeranda]; null selama belum siap. */
@Composable
fun rememberDataBeranda(sumber: SumberBeranda?): DataBeranda? {
    val status = rememberStatusMuatan()
    var data by remember { mutableStateOf<DataBeranda?>(null) }
    val muatan = (status as? StatusMuatan.Siap)?.muatan
    LaunchedEffect(sumber, muatan) {
        if (sumber == null || muatan == null) return@LaunchedEffect
        combine(
            sumber.saldo.saldo,
            sumber.penanda.penandaTilawah,
            sumber.statistik.amatiRiwayat(),
            sumber.jumlahDikunci,
            sumber.pengaturan.amati(),
        ) { saldo, penanda, riwayat, dikunci, pengaturan ->
            susun(sumber, muatan, Masukan(saldo.detik, penanda, riwayat, dikunci, pengaturan))
        }.collect { data = it }
    }
    return data
}

private class Masukan(
    val saldoDetik: Long,
    val penanda: IdUnit,
    val riwayat: RiwayatBaca,
    val dikunci: Int,
    val pengaturan: PengaturanPengguna,
)

private fun susun(
    sumber: SumberBeranda,
    muatan: MuatanMushaf,
    masukan: Masukan,
): DataBeranda {
    val hariIni =
        hariLokal(
            sumber.waktu.jam
                .sekarang()
                .dindingMs,
            sumber.waktu.zona,
        )
    val hariSelesai =
        masukan.riwayat.unitSelesai
            .map { hariLokal(it.waktuDindingMs, sumber.waktu.zona) }
            .toSet()
    val selesai = tujuhHariSelesai(hariSelesai, hariIni)
    val tujuh =
        selesai.mapIndexed { indeks, ya ->
            val hari = hariIni - (selesai.size - 1 - indeks)
            HariBaca(sumber.waktu.format.hariSingkat(hari), ya, hariIni = indeks == selesai.size - 1)
        }
    val menit = MenitPerUnit.atau(masukan.pengaturan.menitBerlaku) ?: MenitPerUnit.Bawaan
    val unit = muatan.daftarUnit.unit(masukan.penanda)
    val surat =
        unit?.ayat?.firstOrNull()?.surat?.let { nomor ->
            muatan.daftarIsi.surat.firstOrNull { it.nomor == nomor }
        }
    return DataBeranda(
        tanggal = sumber.waktu.format.tanggalPanjang(hariIni),
        tujuhHari = tujuh,
        saldoDetik = masukan.saldoDetik,
        persenSaldo = (masukan.saldoDetik.toFloat() / MAKS_SALDO_DETIK).coerceIn(0f, 1f),
        menitSuara = detikPerUnit(menit, ModeBaca.SUARA) / DETIK_PER_MENIT,
        menitTanpaSuara = menitTeks(detikPerUnit(menit, ModeBaca.TANPA_SUARA)),
        surat = surat?.namaLatin,
        halaman = unit?.halaman,
        jumlahDikunci = masukan.dikunci,
    )
}

/** 300 detik -> "5", 150 detik -> "2,5": angka menit untuk "+N menit". */
internal fun menitTeks(detik: Long): String {
    val menit = detik / DETIK_PER_MENIT
    return if (detik % DETIK_PER_MENIT == 0L) "$menit" else "$menit,5"
}
