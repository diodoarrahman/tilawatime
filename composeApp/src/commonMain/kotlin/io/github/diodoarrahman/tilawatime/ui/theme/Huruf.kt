package io.github.diodoarrahman.tilawatime.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.github.diodoarrahman.tilawatime.ui.res.Res
import io.github.diodoarrahman.tilawatime.ui.res.outfit_variable
import org.jetbrains.compose.resources.Font

private const val BERAT_TIPIS = 300
private const val BERAT_BIASA = 400
private const val BERAT_TEBAL = 600

/**
 * Keluarga huruf Outfit. Google Fonts hanya menyediakan satu berkas "variabel" (satu berkas yang
 * ketebalannya bisa diatur), jadi tiga ketebalan diambil dari berkas yang sama.
 */
@Composable
fun outfitFamily(): FontFamily =
    FontFamily(
        outfit(FontWeight.Light, BERAT_TIPIS),
        outfit(FontWeight.Normal, BERAT_BIASA),
        outfit(FontWeight.SemiBold, BERAT_TEBAL),
    )

@Composable
private fun outfit(
    bobot: FontWeight,
    berat: Int,
) = Font(
    resource = Res.font.outfit_variable,
    weight = bobot,
    variationSettings = FontVariation.Settings(FontVariation.weight(berat)),
)

/** Tabel huruf mengikuti docs/DESAIN.md. */
@Composable
fun tilawaTypography(): Typography {
    val outfit = outfitFamily()
    return Typography(
        // angka besar
        displayLarge = TextStyle(fontFamily = outfit, fontWeight = FontWeight.SemiBold, fontSize = 56.sp),
        headlineLarge =
            TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.Light,
                fontSize = 36.sp,
                lineHeight = 42.sp,
            ),
        titleLarge = TextStyle(fontFamily = outfit, fontWeight = FontWeight.SemiBold, fontSize = 22.sp),
        bodyLarge =
            TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                lineHeight = 24.sp,
            ),
        bodyMedium = TextStyle(fontFamily = outfit, fontWeight = FontWeight.Normal, fontSize = 14.sp),
        // tombol
        labelLarge = TextStyle(fontFamily = outfit, fontWeight = FontWeight.SemiBold, fontSize = 17.sp),
    )
}
