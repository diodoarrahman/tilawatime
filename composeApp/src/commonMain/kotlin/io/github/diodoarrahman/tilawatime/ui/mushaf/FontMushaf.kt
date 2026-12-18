package io.github.diodoarrahman.tilawatime.ui.mushaf

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import io.github.diodoarrahman.tilawatime.ui.res.Res
import io.github.diodoarrahman.tilawatime.ui.res.amiri_quran
import io.github.diodoarrahman.tilawatime.ui.res.aref_ruqaa_bold
import org.jetbrains.compose.resources.Font

/** Font teks Al-Qur'an: Amiri Quran, dipakai tanpa diubah (ADR-0013). */
@Composable
fun amiriQuranFamily(): FontFamily = FontFamily(Font(Res.font.amiri_quran))

/** Font kaligrafi (Ruqaa) untuk nama surat di pita awal surat. Hiasan judul, bukan teks ayat. */
@Composable
fun arefRuqaaFamily(): FontFamily = FontFamily(Font(Res.font.aref_ruqaa_bold))
