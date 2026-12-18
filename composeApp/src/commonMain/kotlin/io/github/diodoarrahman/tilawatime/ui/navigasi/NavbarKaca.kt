package io.github.diodoarrahman.tilawatime.ui.navigasi

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import io.github.diodoarrahman.tilawatime.ui.theme.TilawaColors
import org.jetbrains.compose.resources.painterResource

/** Ukuran navbar dari docs/DESAIN.md (satuan dp). */
const val TINGGI_NAVBAR_DP = 64
const val JARAK_BAWAH_NAVBAR_DP = 22

/** Ruang yang disisakan layar di bawah isinya: navbar + jaraknya + sedikit napas. */
const val RUANG_NAVBAR_DP = 108

private const val BURAM_DP = 20
private const val UKURAN_TOMBOL_DP = 48
private const val UKURAN_IKON_DP = 22

/**
 * Navbar pil melayang bergaya kaca. Tab aktif = pil gelap berlabel; tab lain = ikon bulat.
 * Efek buram memakai Haze; di Android < 12 otomatis jatuh ke versi tanpa buram (DESAIN.md).
 */
@Composable
fun NavbarKaca(
    tabAktif: Tab,
    hazeState: HazeState,
    onPilih: (Tab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .navigationBarsPadding()
                .padding(bottom = JARAK_BAWAH_NAVBAR_DP.dp)
                .height(TINGGI_NAVBAR_DP.dp)
                .clip(CircleShape)
                .hazeBlur(
                    input = HazeInput.Sources(hazeState),
                    style =
                        HazeBlurStyle {
                            backgroundColor(TilawaColors.Mist)
                            colorEffects(listOf(HazeColorEffect.tint(TilawaColors.GlassFill)))
                            blurRadius(BURAM_DP.dp)
                        },
                ).border(width = 1.dp, color = TilawaColors.GlassStroke, shape = CircleShape)
                .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Tab.entries.forEach { tab ->
            ItemTab(tab = tab, aktif = tab == tabAktif, onPilih = { onPilih(tab) })
        }
    }
}

@Composable
private fun ItemTab(
    tab: Tab,
    aktif: Boolean,
    onPilih: () -> Unit,
) {
    if (aktif) {
        Row(
            modifier =
                Modifier
                    .height(UKURAN_TOMBOL_DP.dp)
                    .clip(CircleShape)
                    .background(TilawaColors.ForestDeep)
                    .clickable(role = Role.Tab, onClick = onPilih)
                    .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(tab.ikon),
                // Label teks di sebelahnya sudah menjelaskan ikon ini.
                contentDescription = null,
                tint = TilawaColors.Lemon,
                modifier = Modifier.size(UKURAN_IKON_DP.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = tab.label,
                style = MaterialTheme.typography.labelLarge,
                color = TilawaColors.Lemon,
            )
        }
    } else {
        Box(
            modifier =
                Modifier
                    .size(UKURAN_TOMBOL_DP.dp)
                    .clip(CircleShape)
                    .background(TilawaColors.Leaf)
                    .clickable(role = Role.Tab, onClick = onPilih),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(tab.ikon),
                contentDescription = tab.label,
                tint = TilawaColors.Forest,
                modifier = Modifier.size(UKURAN_IKON_DP.dp),
            )
        }
    }
}
