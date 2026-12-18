package io.github.diodoarrahman.tilawatime.ui.progres

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.diodoarrahman.tilawatime.shared.domain.progres.Lencana
import io.github.diodoarrahman.tilawatime.shared.domain.progres.SEMUA_LENCANA
import io.github.diodoarrahman.tilawatime.ui.komponen.KartuKaca
import io.github.diodoarrahman.tilawatime.ui.komponen.LatarBercak
import io.github.diodoarrahman.tilawatime.ui.navigasi.RUANG_NAVBAR_DP
import io.github.diodoarrahman.tilawatime.ui.theme.TilawaColors

private const val PERSEN_PENUH = 100f

/** Layar Progres: menuju khatam, streak, bagian per minggu, jeda darurat, grafik 7 hari, dan lencana. */
@Composable
fun ProgresScreen() {
    ProgresContent(rememberDataProgres(LocalSumberProgres.current))
}

@Composable
fun ProgresContent(data: DataProgres?) {
    LatarBercak {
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
            Text(TeksProgres.JUDUL, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
            if (data == null) {
                Text(TeksProgres.MEMUAT, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                IsiProgres(data)
            }
        }
    }
}

@Composable
private fun IsiProgres(data: DataProgres) {
    val r = data.ringkasan
    KartuKaca {
        Text(TeksProgres.MENUJU_KHATAM, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(TeksProgres.persen(r.persenKhatam), fontSize = 36.sp, fontWeight = FontWeight.SemiBold)
        LinearProgressIndicator(
            progress = { r.persenKhatam / PERSEN_PENUH },
            modifier = Modifier.fillMaxWidth().height(8.dp),
            color = TilawaColors.Forest,
            trackColor = TilawaColors.MossPale,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            TeksProgres.halaman(data.halamanSaatIni, data.totalHalaman),
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        KartuAngka(TeksProgres.STREAK, TeksProgres.hari(r.streakBerjalan), Modifier.weight(1f))
        KartuAngka(TeksProgres.BAGIAN_PER_MINGGU, r.bagianMingguIni.toString(), Modifier.weight(1f))
    }
    KartuAngka(TeksProgres.JEDA_DARURAT, TeksProgres.kali(r.jedaDaruratMingguIni), Modifier.fillMaxWidth())
    KartuKaca {
        Text(TeksProgres.BAGIAN_PER_HARI, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(12.dp))
        GrafikBatang(r.bagianPerHari, data.hariIni)
    }
    KartuKaca {
        Text(TeksProgres.LENCANA, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        DeretLencana(r.lencana)
    }
}

@Composable
private fun KartuAngka(
    judul: String,
    nilai: String,
    modifier: Modifier,
) {
    KartuKaca(modifier = modifier) {
        Text(judul, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(nilai, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** Semua lencana: yang sudah tercapai pekat, yang belum samar. */
@Composable
private fun DeretLencana(tercapai: Set<Lencana>) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SEMUA_LENCANA.forEach { lencana ->
            val dapat = lencana in tercapai
            Surface(
                shape = RoundedCornerShape(50),
                color = if (dapat) TilawaColors.Forest else TilawaColors.MossPale.copy(alpha = 0.5f),
                contentColor = if (dapat) Color.White else TilawaColors.Moss,
            ) {
                Text(
                    TeksProgres.namaLencana(lencana),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    fontSize = 13.sp,
                )
            }
        }
    }
}
