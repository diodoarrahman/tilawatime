package io.github.diodoarrahman.tilawatime.ui.mushaf

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.diodoarrahman.tilawatime.ui.theme.TilawaColors

private const val LEBAR_LAMBANG_DP = 56
private const val UKURAN_LAMBANG_SP = 30

/** Lambang tanpa huruf dasar melayang di atas garis dasar; diturunkan supaya sejajar dengan teks artinya. */
private const val TURUN_LAMBANG_DP = 18

/** Lembar bawah berisi arti semua tanda waqaf, sajdah, dan rub' hizb (dibuka dari tombol "Tanda"). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegendaTandaSheet(onTutup: () -> Unit) {
    val keluarga = amiriQuranFamily()
    ModalBottomSheet(onDismissRequest = onTutup, containerColor = TilawaColors.Mist) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Arti tanda", style = MaterialTheme.typography.titleMedium, color = TilawaColors.ForestDeep)
            DAFTAR_ARTI_TANDA.forEach { (_, arti) ->
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = arti.lambang,
                        style = TextStyle(fontFamily = keluarga, fontSize = UKURAN_LAMBANG_SP.sp),
                        color = WARNA_TANDA,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(LEBAR_LAMBANG_DP.dp).offset(y = TURUN_LAMBANG_DP.dp),
                    )
                    Column {
                        Text(arti.ringkas, style = MaterialTheme.typography.bodyLarge, color = TilawaColors.ForestDeep)
                        Text(arti.nama, style = MaterialTheme.typography.bodySmall, color = TilawaColors.Moss)
                    }
                }
            }
        }
    }
}
