package io.github.diodoarrahman.tilawatime.ui.komponen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.diodoarrahman.tilawatime.ui.theme.TilawaColors

private val SUDUT_KARTU = 20.dp
private val ISI_KARTU = 16.dp

/**
 * Kartu bergaya kaca (putih transparan + garis tepi tipis) untuk mengelompokkan isi layar:
 * Beranda, Progres, Pengaturan memakai kartu yang sama supaya tampilannya seragam (DESAIN.md).
 * [gelap] = kartu hutan pekat dengan huruf putih, untuk kartu utama seperti "Lanjut tilawah".
 */
@Composable
fun KartuKaca(
    modifier: Modifier = Modifier,
    gelap: Boolean = false,
    isi: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(SUDUT_KARTU),
        color = if (gelap) TilawaColors.Forest else TilawaColors.GlassFill,
        contentColor = if (gelap) Color.White else TilawaColors.ForestDeep,
        border = BorderStroke(1.dp, if (gelap) Color.Transparent else TilawaColors.GlassStroke),
    ) {
        Column(modifier = Modifier.padding(ISI_KARTU), content = isi)
    }
}
