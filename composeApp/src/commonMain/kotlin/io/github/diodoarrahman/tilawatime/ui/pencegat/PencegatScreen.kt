package io.github.diodoarrahman.tilawatime.ui.pencegat

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.diodoarrahman.tilawatime.ui.theme.TilawaColors
import kotlinx.coroutines.delay
import kotlin.time.Duration

private const val MS_PER_DETIK = 1_000L

/**
 * Teks layar pencegat. DRAF: teks ke pengguna adalah keputusan produk (PERLU-DIODO), jadi semuanya
 * dikumpulkan di sini supaya mudah diganti.
 */
object TeksPencegat {
    const val JUDUL = "Waktu layar habis"
    const val KETERANGAN = "Baca 1 bagian Al-Qur'an untuk membuka %s lagi."
    const val BACA = "Baca sekarang"
    const val JEDA = "Jeda darurat"
    const val MENUNGGU = "Jeda darurat aktif dalam %d detik"
    const val BATAL = "Batal"
    const val BUKA = "Buka aplikasi"
}

/**
 * Layar pencegat (gelap, momen "berhenti" di DESAIN.md). Tidak tahu apa pun tentang Android:
 * pemasangnya (overlay di androidApp) memberi nama aplikasi, lama hitung mundur (BR-08), dan aksi.
 *
 * @param lamaHitungMundur hitung mundur jeda darurat; null = belum selesai dimuat (tombol jeda nonaktif)
 * @param onBacaSekarang pengguna memilih membaca (membuka tab Mushaf)
 * @param onJedaSelesai pengguna menekan "Buka aplikasi" setelah hitung mundur habis; pemasang mencatat jeda
 */
@Composable
fun PencegatScreen(
    namaAplikasi: String,
    lamaHitungMundur: Duration?,
    onBacaSekarang: () -> Unit,
    onJedaSelesai: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var sisaDetik by remember { mutableStateOf<Long?>(null) }
    val sisa = sisaDetik

    LaunchedEffect(sisa != null) {
        while (sisaDetik?.let { it > 0 } == true) {
            delay(MS_PER_DETIK)
            sisaDetik = sisaDetik?.minus(1)
        }
    }

    Box(modifier = modifier.fillMaxSize().background(TilawaColors.ForestDeep)) {
        BercakGelap()
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 48.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = TeksPencegat.JUDUL,
                color = TilawaColors.Cream,
                fontSize = 34.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = TeksPencegat.KETERANGAN.replace("%s", namaAplikasi),
                color = TilawaColors.MossPale,
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(40.dp))
            Button(
                onClick = onBacaSekarang,
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = RoundedCornerShape(percent = 50),
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = TilawaColors.Lemon,
                        contentColor = TilawaColors.ForestDeep,
                    ),
            ) {
                Text(TeksPencegat.BACA, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(16.dp))
            AreaJeda(
                sisaDetik = sisa,
                bisaMulai = lamaHitungMundur != null,
                onMulai = { sisaDetik = lamaHitungMundur?.inWholeSeconds },
                onBatal = { sisaDetik = null },
                onBuka = onJedaSelesai,
            )
        }
    }
}

/** Satu bercak Sage di sudut kanan atas (DESAIN.md: layar gelap = ForestDeep + bercak Sage). */
@Composable
private fun BercakGelap() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush =
                Brush.radialGradient(
                    colors = listOf(TilawaColors.Sage.copy(alpha = 0.35f), TilawaColors.Sage.copy(alpha = 0f)),
                    center = Offset(size.width * 0.85f, size.height * 0.1f),
                    radius = size.width,
                ),
        )
    }
}

@Composable
private fun AreaJeda(
    sisaDetik: Long?,
    bisaMulai: Boolean,
    onMulai: () -> Unit,
    onBatal: () -> Unit,
    onBuka: () -> Unit,
) {
    val warnaTeks = TilawaColors.MossPale
    when {
        sisaDetik == null -> {
            OutlinedButton(
                onClick = onMulai,
                enabled = bisaMulai,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(percent = 50),
            ) { Text(TeksPencegat.JEDA, color = warnaTeks, fontSize = 16.sp) }
        }

        sisaDetik > 0 -> {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(TeksPencegat.MENUNGGU.replace("%d", sisaDetik.toString()), color = warnaTeks, fontSize = 16.sp)
                OutlinedButton(onClick = onBatal, shape = RoundedCornerShape(percent = 50)) {
                    Text(TeksPencegat.BATAL, color = warnaTeks)
                }
            }
        }

        else -> {
            OutlinedButton(
                onClick = onBuka,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(percent = 50),
            ) { Text(TeksPencegat.BUKA, color = warnaTeks, fontSize = 16.sp) }
        }
    }
}
