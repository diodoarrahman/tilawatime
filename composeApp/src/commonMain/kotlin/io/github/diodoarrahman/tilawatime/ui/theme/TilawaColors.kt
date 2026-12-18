package io.github.diodoarrahman.tilawatime.ui.theme

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Warna mentah gaya v2 (nilainya sama dengan tabel token di docs/DESAIN.md).
 * Layar memakai `MaterialTheme.colorScheme`, bukan objek ini langsung.
 *
 * Warna ditulis per komponen merah/hijau/biru dengan argumen bernama supaya terbaca dan tidak
 * dianggap "angka ajaib" oleh detekt (angka aturan main tetap wajib punya nama konstanta).
 */
object TilawaColors {
    // Palet dasar
    val Sage = Color(red = 0x7B, green = 0x92, blue = 0x68)
    val SageLight = Color(red = 0x9C, green = 0xB6, blue = 0x87)
    val Lemon = Color(red = 0xF2, green = 0xF0, blue = 0x98)
    val Cream = Color(red = 0xFB, green = 0xF9, blue = 0xCA)

    // Turunan untuk latar & teks
    val Mist = Color(red = 0xF4, green = 0xF5, blue = 0xEC)
    val Forest = Color(red = 0x2F, green = 0x3F, blue = 0x27)
    val ForestDeep = Color(red = 0x1F, green = 0x2A, blue = 0x18)
    val Moss = Color(red = 0x4A, green = 0x5A, blue = 0x3E)
    val MossPale = Color(red = 0xD7, green = 0xE2, blue = 0xCC)
    val Leaf = Color(red = 0xE6, green = 0xEE, blue = 0xDC)
    val Danger = Color(red = 0xB4, green = 0x23, blue = 0x18)

    // Kaca: putih dengan tingkat transparansi berbeda
    val GlassFill = Color.White.copy(alpha = 0.55f)
    val GlassStroke = Color.White.copy(alpha = 0.90f)
    val GlassFillDark = Color.White.copy(alpha = 0.08f)
}

/**
 * Memetakan warna kita ke "slot" Material 3, supaya komponen bawaan (Button, Switch, dll.)
 * otomatis memakai warna yang benar.
 */
internal val TerangScheme =
    lightColorScheme(
        primary = TilawaColors.Forest,
        onPrimary = Color.White,
        primaryContainer = TilawaColors.Leaf,
        onPrimaryContainer = TilawaColors.ForestDeep,
        secondary = TilawaColors.Lemon,
        onSecondary = TilawaColors.ForestDeep,
        tertiary = TilawaColors.Sage,
        background = TilawaColors.Mist,
        onBackground = TilawaColors.ForestDeep,
        surface = TilawaColors.Mist,
        onSurface = TilawaColors.ForestDeep,
        surfaceVariant = TilawaColors.Cream,
        onSurfaceVariant = TilawaColors.Moss,
        error = TilawaColors.Danger,
    )
