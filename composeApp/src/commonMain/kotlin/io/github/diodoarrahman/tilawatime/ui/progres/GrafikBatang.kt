package io.github.diodoarrahman.tilawatime.ui.progres

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.diodoarrahman.tilawatime.shared.domain.progres.hariDalamPekan
import io.github.diodoarrahman.tilawatime.ui.theme.TilawaColors

private val TINGGI_GRAFIK = 96.dp
private const val LEBAR_BATANG = 0.5f
private const val TINGGI_MINIMAL_BATANG = 0.04f

/**
 * Grafik batang "Bagian per hari", digambar sendiri dengan `Canvas` (tanpa pustaka grafik).
 * [nilai] dari yang terlama sampai [hariIni] (elemen terakhir); nama hari ditulis di bawah tiap batang.
 */
@Composable
fun GrafikBatang(
    nilai: List<Int>,
    hariIni: Long,
    modifier: Modifier = Modifier,
) {
    val maks = (nilai.maxOrNull() ?: 0).coerceAtLeast(1)
    val warnaIsi = TilawaColors.Forest
    val warnaKosong = TilawaColors.MossPale
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(modifier = Modifier.fillMaxWidth().height(TINGGI_GRAFIK)) {
            val lebarSel = size.width / nilai.size
            nilai.forEachIndexed { indeks, jumlah ->
                val tinggi = size.height * maxOf(jumlah.toFloat() / maks, TINGGI_MINIMAL_BATANG)
                val lebar = lebarSel * LEBAR_BATANG
                drawRoundRect(
                    color = if (jumlah > 0) warnaIsi else warnaKosong,
                    topLeft = Offset(lebarSel * indeks + (lebarSel - lebar) / 2, size.height - tinggi),
                    size = Size(lebar, tinggi),
                    cornerRadius = CornerRadius(lebar / 2),
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            nilai.indices.forEach { indeks ->
                val hari = hariIni - (nilai.size - 1 - indeks)
                Text(
                    text = TeksProgres.NAMA_HARI[hariDalamPekan(hari)],
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
