package io.github.diodoarrahman.tilawatime.ui.beranda

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.DETIK_PER_MENIT
import io.github.diodoarrahman.tilawatime.shared.domain.aturan.MAKS_SALDO_MENIT
import io.github.diodoarrahman.tilawatime.ui.komponen.KartuKaca
import io.github.diodoarrahman.tilawatime.ui.komponen.LatarBercak
import io.github.diodoarrahman.tilawatime.ui.navigasi.RUANG_NAVBAR_DP
import io.github.diodoarrahman.tilawatime.ui.res.Res
import io.github.diodoarrahman.tilawatime.ui.res.ic_pengaturan
import io.github.diodoarrahman.tilawatime.ui.theme.TilawaColors
import org.jetbrains.compose.resources.painterResource

private const val SAPUAN_PENUH = 360f
private const val SUDUT_AWAL = -90f

/** Tindakan di Beranda: tiap kartu membuka layar lain. */
class AksiBeranda(
    val onLanjutTilawah: () -> Unit = {},
    val onTanpaSuara: () -> Unit = {},
    val onKelolaAplikasi: () -> Unit = {},
    val onBukaPengaturan: () -> Unit = {},
)

/** Beranda: sapaan, baris 7 hari, saldo waktu layar, lanjut tilawah, mode tanpa suara, aplikasi yang dikunci. */
@Composable
fun BerandaScreen(aksi: AksiBeranda) {
    BerandaContent(rememberDataBeranda(LocalSumberBeranda.current), aksi)
}

@Composable
fun BerandaContent(
    data: DataBeranda?,
    aksi: AksiBeranda,
) {
    LatarBercak {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                        .padding(bottom = RUANG_NAVBAR_DP.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Salam(data?.tanggal)
                if (data == null) {
                    Text(TeksBeranda.MEMUAT, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    IsiBeranda(data, aksi)
                }
            }
            IconButton(
                onClick = aksi.onBukaPengaturan,
                modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(end = 8.dp),
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_pengaturan),
                    contentDescription = "Pengaturan",
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
        }
    }
}

@Composable
private fun Salam(tanggal: String?) {
    Column(modifier = Modifier.padding(end = 48.dp)) {
        Text(TeksBeranda.SAPAAN, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
        if (tanggal != null) {
            Text(tanggal, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun IsiBeranda(
    data: DataBeranda,
    aksi: AksiBeranda,
) {
    Text(TeksBeranda.AJAKAN, fontSize = 18.sp, fontWeight = FontWeight.Medium)
    BarisTujuhHari(data.tujuhHari)
    KartuSaldo(data)
    KartuLanjut(data, aksi.onLanjutTilawah)
    KartuKaca(modifier = Modifier.clickable(onClick = aksi.onTanpaSuara)) {
        Text(TeksBeranda.TANPA_SUARA, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            "${TeksBeranda.DZIKIR} · ${TeksBeranda.tambahMenit(data.menitTanpaSuara)}",
            fontWeight = FontWeight.SemiBold,
        )
    }
    KartuKaca(modifier = Modifier.clickable(onClick = aksi.onKelolaAplikasi)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                TeksBeranda.aplikasiDikunci(data.jumlahDikunci),
                modifier = Modifier.weight(1f),
                fontWeight = FontWeight.SemiBold,
            )
            Text(TeksBeranda.ATUR, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun BarisTujuhHari(hari: List<HariBaca>) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        hari.forEach { h ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier =
                        Modifier
                            .size(36.dp)
                            .background(if (h.selesai) TilawaColors.Forest else TilawaColors.MossPale, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (h.selesai) "✓" else "",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    h.huruf,
                    fontSize = 12.sp,
                    fontWeight = if (h.hariIni) FontWeight.Bold else FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun KartuSaldo(data: DataBeranda) {
    KartuKaca {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(TeksBeranda.SALDO, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    TeksBeranda.menit(data.saldoDetik / DETIK_PER_MENIT),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    TeksBeranda.bisaDitabung(MAKS_SALDO_MENIT),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            CincinSaldo(data.persenSaldo)
        }
    }
}

/** Cincin persen saldo terhadap batas 120 menit (BR-03), digambar dengan `Canvas`. */
@Composable
private fun CincinSaldo(persen: Float) {
    val isi = TilawaColors.Forest
    val latar = TilawaColors.MossPale
    Canvas(modifier = Modifier.size(64.dp)) {
        val tebal = 8.dp.toPx()
        val ukuran = Size(size.width - tebal, size.height - tebal)
        val awal = Offset(tebal / 2, tebal / 2)
        drawArc(latar, SUDUT_AWAL, SAPUAN_PENUH, false, awal, ukuran, style = Stroke(tebal))
        drawArc(
            isi,
            SUDUT_AWAL,
            SAPUAN_PENUH * persen,
            false,
            awal,
            ukuran,
            style = Stroke(tebal, cap = StrokeCap.Round),
        )
    }
}

@Composable
private fun KartuLanjut(
    data: DataBeranda,
    onKlik: () -> Unit,
) {
    KartuKaca(modifier = Modifier.clickable(onClick = onKlik), gelap = true) {
        Text(TeksBeranda.LANJUT, fontSize = 13.sp, color = Color.White.copy(alpha = 0.7f))
        Text(TeksBeranda.tambahMenit(data.menitSuara.toString()), fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        val lokasi =
            if (data.surat != null && data.halaman != null) {
                "${data.surat} · ${TeksBeranda.halaman(data.halaman)}"
            } else {
                TeksBeranda.BELUM_ADA_PENANDA
            }
        Text(lokasi, fontSize = 14.sp, color = Color.White.copy(alpha = 0.85f))
    }
}
