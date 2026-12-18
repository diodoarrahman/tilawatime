package io.github.diodoarrahman.tilawatime.ui.komponen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import io.github.diodoarrahman.tilawatime.ui.theme.TilawaColors

/**
 * Latar semua layar terang: dasar `Mist` dengan 3 bercak warna lembut (Sage, SageLight, Lemon).
 * Bercaknya tetap dan tidak bergerak, jadi cukup digambar dengan gradasi tanpa efek blur (DESAIN.md).
 */
@Composable
fun LatarBercak(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier = modifier.fillMaxSize().background(TilawaColors.Mist)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            bercak(TilawaColors.Sage, pusatX = 0.10f, pusatY = 0.12f, jari = 0.85f, pekat = 0.45f)
            bercak(TilawaColors.SageLight, pusatX = 0.95f, pusatY = 0.45f, jari = 0.70f, pekat = 0.40f)
            bercak(TilawaColors.Lemon, pusatX = 0.30f, pusatY = 0.95f, jari = 0.80f, pekat = 0.55f)
        }
        content()
    }
}

/** Satu bercak: lingkaran gradasi dari warna pekat di tengah sampai bening di tepi. */
private fun DrawScope.bercak(
    warna: Color,
    pusatX: Float,
    pusatY: Float,
    jari: Float,
    pekat: Float,
) {
    val pusat = Offset(x = size.width * pusatX, y = size.height * pusatY)
    drawRect(
        brush =
            Brush.radialGradient(
                colors = listOf(warna.copy(alpha = pekat), warna.copy(alpha = 0f)),
                center = pusat,
                radius = size.width * jari,
            ),
    )
}
