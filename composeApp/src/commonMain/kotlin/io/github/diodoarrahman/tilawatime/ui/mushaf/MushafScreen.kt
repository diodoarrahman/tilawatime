package io.github.diodoarrahman.tilawatime.ui.mushaf

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.diodoarrahman.tilawatime.shared.data.mushaf.JUMLAH_HALAMAN
import io.github.diodoarrahman.tilawatime.shared.data.mushaf.UnitBaca
import io.github.diodoarrahman.tilawatime.shared.data.mushaf.membuatKhatam
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.HasilUnit
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.IdUnit
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.ModeBaca
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Momen
import io.github.diodoarrahman.tilawatime.shared.verifikasi.KendaliPemeriksaan
import io.github.diodoarrahman.tilawatime.shared.verifikasi.keBahanPeriksa
import io.github.diodoarrahman.tilawatime.ui.komponen.LatarBercak
import io.github.diodoarrahman.tilawatime.ui.navigasi.RUANG_NAVBAR_DP
import io.github.diodoarrahman.tilawatime.ui.theme.TilawaColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private const val LAMA_HASIL_TAMPIL_MS = 4_000L
private const val SUDUT_HALAMAN_DP = 20

/** Tombol bar atas dirapatkan supaya tiga tombol muat di layar sempit tanpa patah baris. */
private val PADDING_TOMBOL_BAR = PaddingValues(horizontal = 10.dp, vertical = 8.dp)

/**
 * Tab Mushaf: halaman mushaf offline, terbuka di unit penanda tilawah, dengan zoom dan daftar surat/juz.
 * [sumber] = kontrak saldo (ADR-0012), diberikan aplikasi dari `TilawaApplication`.
 */
@Composable
fun MushafScreen(sumber: SumberBaca) {
    LatarBercak {
        when (val status = rememberStatusMuatan()) {
            StatusMuatan.Memuat -> PesanTengah("Memuat mushaf…")
            is StatusMuatan.Gagal -> PesanTengah(status.pesan)
            is StatusMuatan.Siap -> LayarBaca(status.muatan, sumber)
        }
    }
}

@Composable
private fun PesanTengah(pesan: String) {
    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Text(pesan, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
    }
}

@Composable
private fun LayarBaca(
    muatan: MuatanMushaf,
    sumber: SumberBaca,
) {
    val penandaAwal by produceState<IdUnit?>(initialValue = null, sumber) {
        value = sumber.penanda.penandaTilawah.first()
    }
    val awal = penandaAwal ?: return
    val unitAwal = muatan.daftarUnit.unit(awal)
    val halamanAwal = unitAwal?.halaman ?: 1
    val pager = rememberPagerState(initialPage = halamanAwal - 1, pageCount = { JUMLAH_HALAMAN })
    var skala by rememberSaveable { mutableFloatStateOf(SKALA_MINIMAL) }
    var daftarTerbuka by remember { mutableStateOf(false) }
    var legendaTerbuka by remember { mutableStateOf(false) }
    var khatamTerbuka by remember { mutableStateOf(false) }
    val penanda by sumber.penanda.penandaTilawah.collectAsState(initial = awal)
    val unitPenanda = muatan.daftarUnit.unit(penanda)
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize()) {
        BarAtas(
            muatan = muatan,
            halaman = pager.currentPage + 1,
            onDaftar = { daftarTerbuka = true },
            onLegenda = { legendaTerbuka = true },
            onKePenanda = { unitPenanda?.let { scope.launch { pager.animateScrollToPage(it.halaman - 1) } } },
        )
        Box(modifier = Modifier.weight(1f)) {
            HalamanPager(muatan, pager, unitPenanda, skala) { skala = it }
            KontrolUnit(
                unit = unitPenanda,
                sedangTampil = unitPenanda != null && unitPenanda.halaman == pager.currentPage + 1,
                sumber = sumber,
                jumlahUnit = muatan.daftarUnit.jumlah,
                onKhatam = { khatamTerbuka = true },
                modifier =
                    Modifier
                        .align(
                            Alignment.BottomCenter,
                        ).padding(start = 16.dp, end = 16.dp, bottom = (RUANG_NAVBAR_DP + 12).dp),
            )
        }
    }
    if (khatamTerbuka) LayarKhatam(onTutup = { khatamTerbuka = false })
    if (legendaTerbuka) LegendaTandaSheet(onTutup = { legendaTerbuka = false })
    if (daftarTerbuka) {
        DaftarIsiSheet(
            muatan = muatan,
            onPilihHalaman = { halaman ->
                daftarTerbuka = false
                scope.launch { pager.scrollToPage(halaman - 1) }
            },
            onTutup = { daftarTerbuka = false },
        )
    }
    IkutiPenanda(pager, unitPenanda, penanda != awal)
}

/** Setelah unit selesai, penanda maju: ikuti ke halaman unit berikutnya. */
@Composable
private fun IkutiPenanda(
    pager: PagerState,
    unitPenanda: UnitBaca?,
    sudahBergeser: Boolean,
) {
    LaunchedEffect(unitPenanda?.id) {
        unitPenanda?.let {
            if (it.halaman != pager.currentPage + 1 && sudahBergeser) pager.animateScrollToPage(it.halaman - 1)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BarAtas(
    muatan: MuatanMushaf,
    halaman: Int,
    onDaftar: () -> Unit,
    onLegenda: () -> Unit,
    onKePenanda: () -> Unit,
) {
    val surat =
        muatan.mushaf
            .halaman(halaman)
            .ayat
            .first()
            .surat
    val juz = muatan.daftarIsi.juz.count { (muatan.daftarUnit.unitDiAyat(it.surat, it.ayat)?.halaman ?: 1) <= halaman }
    // FlowRow: di layar sempit tombol pindah ke baris bawah, judul surat tidak terhimpit.
    FlowRow(
        modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(start = 20.dp, end = 8.dp, top = 8.dp),
        verticalArrangement = Arrangement.Center,
        horizontalArrangement = Arrangement.SpaceBetween,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                muatan.daftarIsi.surat[surat - 1].namaLatin,
                style = MaterialTheme.typography.titleLarge,
                color = TilawaColors.ForestDeep,
            )
            Text("Halaman $halaman · Juz $juz", style = MaterialTheme.typography.bodyMedium, color = TilawaColors.Moss)
        }
        Row {
            TextButton(onClick = onLegenda, contentPadding = PADDING_TOMBOL_BAR) { Text("Tanda", maxLines = 1) }
            TextButton(onClick = onKePenanda, contentPadding = PADDING_TOMBOL_BAR) { Text("Penanda", maxLines = 1) }
            TextButton(onClick = onDaftar, contentPadding = PADDING_TOMBOL_BAR) { Text("Daftar", maxLines = 1) }
        }
    }
}

@Composable
private fun HalamanPager(
    muatan: MuatanMushaf,
    pager: PagerState,
    unitPenanda: UnitBaca?,
    skala: Float,
    onSkala: (Float) -> Unit,
) {
    // Halaman 1 di kanan, seperti buku Arab: geser ke kanan = halaman berikutnya.
    HorizontalPager(
        state = pager,
        reverseLayout = true,
        modifier = Modifier.fillMaxSize(),
        beyondViewportPageCount = 1,
    ) { indeks ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .zoomCubit(skala, onSkala)
                    .padding(horizontal = 12.dp, vertical = 12.dp)
                    .background(TilawaColors.Cream.copy(alpha = 0.8f), RoundedCornerShape(SUDUT_HALAMAN_DP.dp))
                    .border(1.dp, TilawaColors.Sage.copy(alpha = 0.5f), RoundedCornerShape(SUDUT_HALAMAN_DP.dp))
                    .padding(vertical = 16.dp)
                    .padding(bottom = (RUANG_NAVBAR_DP + 90).dp),
        ) {
            val halaman = muatan.mushaf.halaman(indeks + 1)
            HalamanMushaf(
                halaman = halaman,
                unitAktif = unitPenanda?.takeIf { it.halaman == halaman.nomor },
                skala = skala,
                namaSurat = { muatan.daftarIsi.surat[it - 1].nama },
            )
            Text(
                "${halaman.nomor}",
                style = MaterialTheme.typography.bodyMedium,
                color = TilawaColors.Moss,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 12.dp),
            )
        }
    }
}

/** Kartu membaca dan keadaan pemeriksaannya. Mengurus Momen mulai/selesai dan memanggil kontrak saldo. */
@Composable
private fun KontrolUnit(
    unit: UnitBaca?,
    sedangTampil: Boolean,
    sumber: SumberBaca,
    jumlahUnit: Int,
    onKhatam: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (unit == null || !sedangTampil) return
    var mulai by remember(unit.id) { mutableStateOf<Momen?>(null) }
    var hasil by remember { mutableStateOf<HasilUnit?>(null) }
    val scope = rememberCoroutineScope()
    val catatSelesai by rememberUpdatedState {
        val dari = mulai
        if (dari != null) {
            scope.launch {
                val catatan = sumber.pencatat.catatUnitSelesai(unit.id, ModeBaca.SUARA, dari, sumber.jam.sekarang())
                hasil = catatan
                if (membuatKhatam(unit, catatan, jumlahUnit)) onKhatam()
            }
        }
    }
    val kendali =
        remember(unit.id) {
            KendaliPemeriksaan(sumber.pemeriksa, sumber.mikrofon, unit.keBahanPeriksa(), scope) { catatSelesai() }
        }
    val tampilan by kendali.tampilan.collectAsState()
    DisposableEffect(kendali) { onDispose { kendali.batal() } }

    LaunchedEffect(unit.id) { mulai = mulai ?: sumber.jam.sekarang() }
    LaunchedEffect(hasil) {
        if (hasil != null) {
            delay(LAMA_HASIL_TAMPIL_MS)
            hasil = null
        }
    }
    KartuUnit(
        unit = unit,
        tampilan = tampilan,
        hasil = hasil,
        modifier = modifier,
        aksi =
            AksiKartu(
                mikrofon = kendali::tekanMikrofon,
                selesai = kendali::selesai,
                setujuiIzin = kendali::setujuiPenjelasanIzin,
                tutupPesan = kendali::tutupPesan,
                bukaPengaturan = kendali::bukaPengaturan,
                modeTanpaSuara = sumber.bukaModeTanpaSuara,
            ),
    )
}
