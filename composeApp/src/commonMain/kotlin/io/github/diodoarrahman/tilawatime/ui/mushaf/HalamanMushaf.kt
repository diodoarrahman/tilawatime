package io.github.diodoarrahman.tilawatime.ui.mushaf

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.diodoarrahman.tilawatime.shared.data.mushaf.BarisTersusun
import io.github.diodoarrahman.tilawatime.shared.data.mushaf.Halaman
import io.github.diodoarrahman.tilawatime.shared.data.mushaf.KataTampil
import io.github.diodoarrahman.tilawatime.shared.data.mushaf.PengukurKata
import io.github.diodoarrahman.tilawatime.shared.data.mushaf.PenyusunLebarLayar
import io.github.diodoarrahman.tilawatime.shared.data.mushaf.UnitBaca
import io.github.diodoarrahman.tilawatime.ui.theme.TilawaColors

/** Ukuran huruf dasar (skala 1x) dan jarak antar kata, dalam sp. Bukan aturan main, hanya tampilan. */
private const val UKURAN_HURUF_DASAR_SP = 26f
private const val RASIO_TINGGI_BARIS = 1.9f
private const val RASIO_JARAK_KATA = 0.28f
private const val RASIO_PENANDA_AYAT = 0.95f
private const val RASIO_ANGKA_PENANDA = 0.42f
private const val RASIO_NAMA_SURAT = 0.9f
private const val LEBAR_SISI_DP = 16
private const val SUDUT_SOROT_DP = 8

/**
 * Satu halaman: kata-kata disusun ulang menurut lebar layar dan [skala] (ADR-0013),
 * tanpa mengubah satu kata pun (L-07).
 * Kata di [unitAktif] disorot (kartu putih). Teks Arab selalu di atas Cream yang jernih (DESAIN.md).
 */
@Composable
fun HalamanMushaf(
    halaman: Halaman,
    unitAktif: UnitBaca?,
    skala: Float,
    namaSurat: (Int) -> String,
    modifier: Modifier = Modifier,
) {
    val keluarga = amiriQuranFamily()
    val pengukurTeks = rememberTextMeasurer()
    val warnaTeks = MaterialTheme.colorScheme.onBackground
    val ukuran = (UKURAN_HURUF_DASAR_SP * skala).sp
    val gaya =
        TextStyle(fontFamily = keluarga, fontSize = ukuran, lineHeight = ukuran * RASIO_TINGGI_BARIS, color = warnaTeks)
    val aktif =
        remember(unitAktif) {
            unitAktif
                ?.ayat
                ?.map { it.surat to it.nomor }
                ?.toSet()
                .orEmpty()
        }

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val kerapatan = LocalDensity.current
        val lebarPx = constraints.maxWidth - with(kerapatan) { (LEBAR_SISI_DP * 2).dp.toPx() }
        val jarakPx = with(kerapatan) { ukuran.toPx() * RASIO_JARAK_KATA }
        val penandaPx = with(kerapatan) { ukuran.toPx() * RASIO_PENANDA_AYAT }
        val baris =
            remember(halaman, skala, lebarPx, keluarga, penandaPx) {
                val pengukur =
                    PengukurKata {
                        pengukurTeks
                            .measure(it, gaya)
                            .size.width
                            .toFloat()
                    }
                PenyusunLebarLayar(jarakKata = jarakPx, lebarPenandaAyat = penandaPx).susun(halaman, lebarPx, pengukur)
            }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = LEBAR_SISI_DP.dp)) {
                baris.forEachIndexed { urutan, satu ->
                    val berikut = baris.getOrNull(urutan + 1)
                    val rata = berikut != null && !berikut.kepalaSurat && berikut.awalSurat == null && !satu.kepalaSurat
                    satu.awalSurat?.let { PitaSurat(namaSurat(it), gaya) }
                    BarisMushaf(satu, rata, aktif, gaya)
                }
            }
        }
    }
}

@Composable
private fun BarisMushaf(
    baris: BarisTersusun,
    rataKananKiri: Boolean,
    aktif: Set<Pair<Int, Int>>,
    gaya: TextStyle,
) {
    val penuhAktif = !baris.kepalaSurat && baris.kata.all { (it.surat to it.ayat) in aktif }
    val pembungkus =
        Modifier
            .fillMaxWidth()
            .then(if (penuhAktif) Modifier.background(Color.White, RoundedCornerShape(SUDUT_SOROT_DP.dp)) else Modifier)
    Row(
        modifier = pembungkus,
        horizontalArrangement =
            when {
                baris.kepalaSurat -> Arrangement.Center
                rataKananKiri -> Arrangement.SpaceBetween
                else -> Arrangement.Start
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        baris.kata.forEach { kata ->
            KataMushaf(kata, sorot = !penuhAktif && (kata.surat to kata.ayat) in aktif, gaya = gaya)
        }
    }
}

@Composable
private fun KataMushaf(
    kata: KataTampil,
    sorot: Boolean,
    gaya: TextStyle,
) {
    val warna = if (kata.kepalaSurat) TilawaColors.Moss else gaya.color
    Row(
        modifier = if (sorot) Modifier.background(Color.White, RoundedCornerShape(SUDUT_SOROT_DP.dp)) else Modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = kata.teks, style = gaya.copy(color = warna))
        kata.akhirAyat?.let { PenandaAkhirAyat(it, gaya) }
    }
}

/** Lingkaran bernomor di akhir ayat. Hiasan gambar, bukan teks Al-Qur'an. */
@Composable
private fun PenandaAkhirAyat(
    nomor: Int,
    gaya: TextStyle,
) {
    val kerapatan = LocalDensity.current
    val garis = with(kerapatan) { (gaya.fontSize * RASIO_PENANDA_AYAT).toDp() }
    Box(
        modifier =
            Modifier
                .padding(start = with(kerapatan) { (gaya.fontSize * RASIO_JARAK_KATA).toDp() })
                .size(garis)
                .border(width = 1.dp, color = TilawaColors.Sage, shape = CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
                text = nomor.toString(),
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = gaya.fontSize * RASIO_ANGKA_PENANDA),
                color = TilawaColors.Moss,
            )
        }
    }
}

/** Kata "surat" di depan nama pada pita: label hiasan, bukan teks Al-Qur'an. Namanya dari data sumber. */
private const val LABEL_SURAT = "سورة"
private const val UKURAN_HIASAN_DP = 8
private const val SUDUT_PITA_DP = 12

/** Pita kaligrafi di awal tiap surat: bingkai ganda, nama surat dari metadata sumber, dan hiasan belah ketupat. */
@Composable
private fun PitaSurat(
    nama: String,
    gaya: TextStyle,
) {
    val bentuk = RoundedCornerShape(SUDUT_PITA_DP.dp)
    val gayaNama =
        gaya.copy(
            fontFamily = arefRuqaaFamily(),
            fontSize = gaya.fontSize * RASIO_NAMA_SURAT,
            color = TilawaColors.ForestDeep,
        )
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .background(TilawaColors.Leaf, bentuk)
                .border(width = 1.5.dp, color = TilawaColors.Sage, shape = bentuk)
                .padding(4.dp)
                .border(width = 1.dp, color = TilawaColors.Sage.copy(alpha = 0.6f), shape = bentuk)
                .padding(vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            HiasanBelahKetupat()
            Text(text = "$LABEL_SURAT $nama", style = gayaNama)
            HiasanBelahKetupat()
        }
    }
}

@Composable
private fun HiasanBelahKetupat() {
    Box(modifier = Modifier.size(UKURAN_HIASAN_DP.dp).rotate(45f).background(TilawaColors.Sage))
}
