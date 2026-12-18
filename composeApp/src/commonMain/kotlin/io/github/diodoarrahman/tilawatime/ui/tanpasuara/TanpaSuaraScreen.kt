package io.github.diodoarrahman.tilawatime.ui.tanpasuara

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.diodoarrahman.tilawatime.shared.data.pengaturan.PengaturanPengguna
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.MenitPerUnit
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.WAKTU_MINIMAL_TANPA_SUARA_DETIK
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.detikPerUnit
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.HasilUnit
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.ModeBaca
import io.github.diodoarrahman.tilawatime.ui.komponen.KartuKaca
import io.github.diodoarrahman.tilawatime.ui.komponen.LatarBercak
import io.github.diodoarrahman.tilawatime.ui.navigasi.RUANG_NAVBAR_DP
import io.github.diodoarrahman.tilawatime.ui.res.Res
import io.github.diodoarrahman.tilawatime.ui.res.aref_ruqaa_bold
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.Font

private const val SELANG_TIK_MS = 250L

/**
 * Layar mode tanpa suara: lima kartu dzikir, hitung mundur waktu minimal, lalu mencatat satu unit lewat kontrak
 * saldo. Tidak menampilkan teks mushaf (L-02) dan tidak menggeser penanda tilawah (BR-11).
 */
@Composable
fun TanpaSuaraRoute(sumber: SumberTanpaSuara?) {
    val scope = rememberCoroutineScope()
    var mulai by remember(sumber) { mutableStateOf(sumber?.jam?.sekarang()) }
    var sisa by remember(sumber) { mutableStateOf(WAKTU_MINIMAL_TANPA_SUARA_DETIK) }
    var hasil by remember(sumber) { mutableStateOf<HasilUnit?>(null) }
    val pengaturan by remember(sumber) { sumber?.pengaturan?.amati() ?: flowOf(PengaturanPengguna()) }
        .collectAsState(PengaturanPengguna())
    val detikDiperoleh =
        detikPerUnit(MenitPerUnit.atau(pengaturan.menitBerlaku) ?: MenitPerUnit.Bawaan, ModeBaca.TANPA_SUARA)

    // Hitung mundur dari jam monotonik (BR-12); berhenti saat hasil sudah ada.
    LaunchedEffect(sumber, mulai, hasil) {
        val awal = mulai ?: return@LaunchedEffect
        while (hasil == null && sumber != null) {
            sisa = sisaDetikMinimal(awal, sumber.jam.sekarang())
            if (sisa == 0L) break
            delay(SELANG_TIK_MS)
        }
    }

    TanpaSuaraContent(
        detikDiperoleh = detikDiperoleh,
        sisaDetik = sisa,
        hasil = hasil,
        onSelesai = {
            val awal = mulai
            if (sumber != null && awal != null) {
                scope.launch {
                    val unit = sumber.penanda.penandaTanpaSuara.first()
                    hasil = selesaikanUnitTanpaSuara(sumber.pencatat, unit, awal, sumber.jam.sekarang())
                }
            }
        },
        onUlang = {
            hasil = null
            mulai = sumber?.jam?.sekarang()
        },
    )
}

@Composable
fun TanpaSuaraContent(
    detikDiperoleh: Long,
    sisaDetik: Long,
    hasil: HasilUnit?,
    onSelesai: () -> Unit,
    onUlang: () -> Unit,
) {
    val pager = rememberPagerState(pageCount = { TeksDzikir.DAFTAR.size })
    val scope = rememberCoroutineScope()
    LatarBercak {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .padding(bottom = RUANG_NAVBAR_DP.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                TeksTanpaSuara.judul(detikDiperoleh),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(TeksTanpaSuara.KETERANGAN, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                TeksTanpaSuara.urutan(pager.currentPage + 1, TeksDzikir.DAFTAR.size),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            HorizontalPager(state = pager, modifier = Modifier.fillMaxWidth().weight(1f)) { halaman ->
                KartuDzikir(TeksDzikir.DAFTAR[halaman])
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    enabled = pager.currentPage > 0,
                    onClick = { scope.launch { pager.animateScrollToPage(pager.currentPage - 1) } },
                ) { Text(TeksTanpaSuara.SEBELUMNYA) }
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    enabled = pager.currentPage < TeksDzikir.DAFTAR.size - 1,
                    onClick = { scope.launch { pager.animateScrollToPage(pager.currentPage + 1) } },
                ) { Text(TeksTanpaSuara.BERIKUTNYA) }
            }
            BagianSelesai(sisaDetik, hasil, onSelesai, onUlang)
        }
    }
}

@Composable
private fun KartuDzikir(dzikir: TeksDzikir.Dzikir) {
    KartuKaca(modifier = Modifier.padding(horizontal = 4.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                dzikir.arab,
                fontSize = 36.sp,
                fontFamily = FontFamily(Font(Res.font.aref_ruqaa_bold)),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(16.dp))
            Text(dzikir.latin, fontSize = 18.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
            Text(
                dzikir.arti,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun BagianSelesai(
    sisaDetik: Long,
    hasil: HasilUnit?,
    onSelesai: () -> Unit,
    onUlang: () -> Unit,
) {
    if (hasil == null) {
        Button(modifier = Modifier.fillMaxWidth(), enabled = sisaDetik == 0L, onClick = onSelesai) {
            Text(if (sisaDetik == 0L) TeksTanpaSuara.SELESAI else TeksTanpaSuara.tunggu(sisaDetik))
        }
    } else {
        KartuKaca {
            Text(TeksTanpaSuara.hasil(hasil), fontWeight = FontWeight.SemiBold)
        }
        OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = onUlang) { Text(TeksTanpaSuara.DZIKIR_LAGI) }
    }
}
