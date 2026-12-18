package io.github.diodoarrahman.tilawatime.ui

import androidx.compose.runtime.Composable
import io.github.diodoarrahman.tilawatime.ui.mushaf.SumberBaca
import io.github.diodoarrahman.tilawatime.ui.navigasi.PermintaanTab
import io.github.diodoarrahman.tilawatime.ui.navigasi.TilawaNavHost
import io.github.diodoarrahman.tilawatime.ui.theme.TilawaTheme

/** Akar tampilan aplikasi: tema + navigasi 3 tab (Beranda, Mushaf, Progres). */
@Composable
fun App(
    permintaanTab: PermintaanTab? = null,
    sumberBaca: SumberBaca? = null,
) {
    TilawaTheme {
        TilawaNavHost(permintaanTab, sumberBaca)
    }
}
