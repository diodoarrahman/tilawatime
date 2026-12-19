package io.github.diodoarrahman.tilawatime.ui.progres

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.github.diodoarrahman.tilawatime.shared.data.mushaf.unitPerJuz
import io.github.diodoarrahman.tilawatime.shared.data.statistik.RiwayatBaca
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.hariLokal
import io.github.diodoarrahman.tilawatime.shared.domain.progres.CatatanUnit
import io.github.diodoarrahman.tilawatime.shared.domain.progres.PetaMushaf
import io.github.diodoarrahman.tilawatime.shared.domain.progres.RingkasanProgres
import io.github.diodoarrahman.tilawatime.shared.domain.progres.ringkasanProgres
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.IdUnit
import io.github.diodoarrahman.tilawatime.ui.mushaf.MuatanMushaf
import io.github.diodoarrahman.tilawatime.ui.mushaf.StatusMuatan
import io.github.diodoarrahman.tilawatime.ui.mushaf.rememberStatusMuatan
import kotlinx.coroutines.flow.combine

/** Ringkasan Progres + halaman penanda (untuk "x dari 604 halaman"). */
class DataProgres(
    val ringkasan: RingkasanProgres,
    val halamanSaatIni: Int,
    val totalHalaman: Int,
    val hariIni: Long,
)

/** Mengubah riwayat buku kas menjadi catatan dengan hari lokal (BR-17). */
internal fun RiwayatBaca.catatan(hariDari: (Long) -> Long): List<CatatanUnit> =
    unitSelesai.map { CatatanUnit(it.unit, it.mode, hariDari(it.waktuDindingMs)) }

/**
 * Menggabungkan riwayat buku kas, penanda tilawah, dan data mushaf menjadi [DataProgres]; null selama memuat
 * atau bila sumbernya tidak ada. Dihitung ulang tiap buku kas atau penanda berubah.
 */
@Composable
fun rememberDataProgres(sumber: SumberProgres?): DataProgres? {
    val status = rememberStatusMuatan()
    var data by remember { mutableStateOf<DataProgres?>(null) }
    val muatan = (status as? StatusMuatan.Siap)?.muatan
    LaunchedEffect(sumber, muatan) {
        if (sumber == null || muatan == null) return@LaunchedEffect
        val peta = PetaMushaf(muatan.daftarUnit.jumlah, muatan.daftarUnit.unitPerJuz(muatan.daftarIsi))
        combine(sumber.statistik.amatiRiwayat(), sumber.penanda.penandaTilawah) { riwayat, penanda ->
            susunData(sumber, muatan, riwayat, penanda, peta)
        }.collect { data = it }
    }
    return data
}

private fun susunData(
    sumber: SumberProgres,
    muatan: MuatanMushaf,
    riwayat: RiwayatBaca,
    penanda: IdUnit,
    peta: PetaMushaf,
): DataProgres {
    val hariIni = hariLokal(sumber.jam.sekarang().dindingMs, sumber.zona)
    val ringkasan =
        ringkasanProgres(
            catatan = riwayat.catatan { hariLokal(it, sumber.zona) },
            hariJeda = riwayat.jedaDaruratMs.map { hariLokal(it, sumber.zona) },
            penandaTilawah = penanda.urutan,
            hariIni = hariIni,
            peta = peta,
        )
    val halaman = muatan.daftarUnit.unit(penanda)?.halaman ?: 1
    return DataProgres(ringkasan, halaman, muatan.mushaf.halaman.size, hariIni)
}
