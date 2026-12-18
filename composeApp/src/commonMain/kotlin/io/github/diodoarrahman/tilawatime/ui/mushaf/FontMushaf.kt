package io.github.diodoarrahman.tilawatime.ui.mushaf

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import io.github.diodoarrahman.tilawatime.ui.res.Res
import io.github.diodoarrahman.tilawatime.ui.res.amiri_quran
import org.jetbrains.compose.resources.Font

/** Font teks Al-Qur'an: Amiri Quran, dipakai tanpa diubah (ADR-0013). */
@Composable
fun amiriQuranFamily(): FontFamily = FontFamily(Font(Res.font.amiri_quran))
