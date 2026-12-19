package io.github.diodoarrahman.tilawatime.ui.onboarding

import androidx.compose.runtime.staticCompositionLocalOf
import io.github.diodoarrahman.tilawatime.shared.data.pengaturan.PenyimpananPengaturan

/** Yang dibutuhkan onboarding selain izin: penyimpanan pengaturan (status selesai dan persetujuan, BR-19). */
class SumberOnboarding(
    val penyimpanan: PenyimpananPengaturan,
)

/** Diisi pintu masuk Android. Null di pratinjau. */
val LocalSumberOnboarding = staticCompositionLocalOf<SumberOnboarding?> { null }
