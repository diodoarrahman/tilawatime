package io.github.diodoarrahman.tilawatime.ui.mushaf

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput

const val SKALA_MINIMAL = 1f
const val SKALA_MAKSIMAL = 2.5f
private const val JUMLAH_JARI_ZOOM = 2

/**
 * Zoom ala DESAIN.md: cubit dua jari mengubah skala huruf 1x..2,5x, ketuk dua kali kembali 1x.
 * Gerakan satu jari tidak disentuh, jadi gulir dan geser halaman tetap jalan.
 * Pasang SETELAH `verticalScroll` di rantai modifier supaya cubit diproses lebih dulu dan tidak ikut menggulir.
 */
@Composable
fun Modifier.zoomCubit(
    skala: Float,
    onSkala: (Float) -> Unit,
): Modifier {
    val skalaKini by rememberUpdatedState(skala)
    val onSkalaKini by rememberUpdatedState(onSkala)
    return this
        .pointerInput(Unit) {
            detectTapGestures(onDoubleTap = { onSkalaKini(SKALA_MINIMAL) })
        }.pointerInput(Unit) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false)
                do {
                    val kejadian = awaitPointerEvent()
                    if (kejadian.changes.count { it.pressed } >= JUMLAH_JARI_ZOOM) {
                        val zoom = kejadian.calculateZoom()
                        if (zoom != 1f) {
                            onSkalaKini((skalaKini * zoom).coerceIn(SKALA_MINIMAL, SKALA_MAKSIMAL))
                            kejadian.changes.forEach { it.consume() }
                        }
                    }
                } while (kejadian.changes.any { it.pressed })
            }
        }
}
