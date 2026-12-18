package io.github.diodoarrahman.tilawatime.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

/**
 * Tema aplikasi: "seragam" yang dipakai semua layar. Layar bertanya ke tema
 * (`MaterialTheme.colorScheme.primary`), bukan memilih warna sendiri.
 */
@Composable
fun TilawaTheme(content: @Composable () -> Unit) {
    // Mode gelap ditunda ke v1.1: nanti tambahkan GelapScheme + isSystemInDarkTheme().
    MaterialTheme(
        colorScheme = TerangScheme,
        typography = tilawaTypography(),
        content = content,
    )
}
