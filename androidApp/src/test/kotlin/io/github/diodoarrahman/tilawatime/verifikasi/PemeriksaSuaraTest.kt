package io.github.diodoarrahman.tilawatime.verifikasi

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.IdUnit
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.AyatDiperiksa
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.HasilCocok
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.KeadaanPeriksa
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.Kesiapan
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.MasalahPeriksa
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.Pencocok
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.PermintaanPeriksa
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val POTONG_SAMPEL = LAJU_SAMPEL_HZ / 10 // 100 ms
private const val POTONG_PER_DUA_DETIK = 20
private const val POTONG_PER_DELAPAN_DETIK = 80

/** Potongan "ucapan selesai": sampel pertama 1, sampel kedua = nomor ucapan (dibaca [MesinPalsu]). */
private fun ucapan(nomor: Int) =
    FloatArray(POTONG_SAMPEL).also {
        it[0] = 1f
        it[1] = nomor.toFloat()
    }

private fun hening() = FloatArray(POTONG_SAMPEL)

private class PemotongPalsu : PemotongSuara {
    override val sedangBicara = false
    var dilepas = false

    override fun masukkan(potongan: FloatArray): List<FloatArray> =
        if (potongan[0] == 1f) listOf(floatArrayOf(potongan[1])) else emptyList()

    override fun selesai(): List<FloatArray> = emptyList()

    override fun lepas() {
        dilepas = true
    }
}

private class MesinPalsu(
    private val teks: Map<Int, String>,
    private val gagalDiNomor: Int? = null,
) : MesinAsr {
    override fun ubahKeTeks(sampel: FloatArray): String {
        if (sampel.size > 1) return "" // uji kecepatan
        val nomor = sampel[0].toInt()
        check(nomor != gagalDiNomor) { "mesin rusak" }
        return teks.getValue(nomor)
    }

    override fun close() = Unit
}

/** Setiap potongan yang didengar mencentang satu ayat; lulus bila sudah [lulusPada] potongan. */
private class PencocokPalsu(
    private val lulusPada: Int,
) : Pencocok {
    override fun cocokkan(
        permintaan: PermintaanPeriksa,
        potonganDidengar: List<String>,
    ) = HasilCocok(
        ayatTerverifikasi = (0 until minOf(potonganDidengar.size, permintaan.ayat.size)).toSet(),
        unitLulus = potonganDidengar.size >= lulusPada,
    )
}

@OptIn(ExperimentalCoroutinesApi::class)
class PemeriksaSuaraTest {
    private val permintaan =
        PermintaanPeriksa(IdUnit(1), (1..3).map { AyatDiperiksa(2, it, listOf("kata$it")) })

    // Dibuat ulang untuk tiap test (JUnit membuat satu objek test per test).
    private val pemotong = PemotongPalsu()
    private var catatan: CatatanSkor = CatatanSkor.Kosong
    private var ukur: () -> Long = { 0L }

    private fun TestScope.buat(
        sumber: Flow<FloatArray>,
        izin: Boolean = true,
        muat: () -> MesinAsr = { MesinPalsu(mapOf(1 to "satu", 2 to "dua", 3 to "tiga")) },
        lulusPada: Int = 2,
    ) = PemeriksaSuara(
        perangkat = PerangkatSuara({ sumber }, muat, { pemotong }),
        pencocok = PencocokPalsu(lulusPada),
        izinDiberikan = { izin },
        catatan = catatan,
        ukurMs = ukur,
        dispatcherKerja = StandardTestDispatcher(testScheduler),
    )

    private fun berakhir(vararg potongan: FloatArray) = flow { potongan.forEach { emit(it) } }

    private fun menggantung(vararg potongan: FloatArray) =
        flow {
            potongan.forEach { emit(it) }
            awaitCancellation()
        }

    @Test
    fun ucapanDicentangBertahapDanUnitLulusBilaCukup() =
        runTest {
            val hasil = buat(berakhir(ucapan(1), ucapan(2))).periksa(permintaan).toList()
            assertEquals(setOf(0), hasil.first { it.ayatTerverifikasi.isNotEmpty() }.ayatTerverifikasi)
            assertEquals(setOf(0, 1), hasil.last().ayatTerverifikasi)
            assertTrue(hasil.last().bolehSelesai)
            assertTrue(pemotong.dilepas)
        }

    @Test
    fun belumLulusSebelumCukupAyatTerverifikasi() =
        runTest {
            val hasil = buat(berakhir(ucapan(1)), lulusPada = 3).periksa(permintaan).toList()
            assertFalse(hasil.last().bolehSelesai)
        }

    @Test
    fun berhentiMenutupAlirDanMelepasMikrofon() =
        runTest {
            val pemeriksa = buat(menggantung(ucapan(1)))
            val hasil = mutableListOf<KeadaanPeriksa>()
            val pengumpul = launch { pemeriksa.periksa(permintaan).collect { hasil += it } }
            testScheduler.advanceUntilIdle()
            assertTrue(pengumpul.isActive)
            pemeriksa.berhenti()
            testScheduler.advanceUntilIdle()
            assertFalse(pengumpul.isActive)
            assertEquals(setOf(0), hasil.last().ayatTerverifikasi)
        }

    @Test
    fun selesaiSendiriBilaLulusLaluPenggunaDiam() =
        runTest {
            val diam = Array(POTONG_PER_DUA_DETIK + 1) { hening() }
            val hasil = buat(menggantung(ucapan(1), ucapan(2), *diam)).periksa(permintaan).toList()
            assertTrue(hasil.last().bolehSelesai)
        }

    @Test
    fun tidakSelesaiSendiriSebelumLulusWalauPenggunaDiam() =
        runTest {
            val diam = Array(POTONG_PER_DUA_DETIK * 2) { hening() }
            val pemeriksa = buat(menggantung(ucapan(1), *diam), lulusPada = 3)
            val pengumpul = launch { pemeriksa.periksa(permintaan).collect { } }
            testScheduler.advanceUntilIdle()
            assertTrue(pengumpul.isActive)
            pemeriksa.berhenti()
            testScheduler.advanceUntilIdle()
        }

    @Test
    fun sunyiTerlaluLamaMenampilkanSuaraTidakTerdengar() =
        runTest {
            val diam = Array(POTONG_PER_DELAPAN_DETIK) { hening() }
            val pemeriksa = buat(menggantung(*diam))
            val hasil = mutableListOf<KeadaanPeriksa>()
            val pengumpul = launch { pemeriksa.periksa(permintaan).collect { hasil += it } }
            testScheduler.advanceUntilIdle()
            assertEquals(MasalahPeriksa.SUARA_TIDAK_TERDENGAR, hasil.last().masalah)
            pemeriksa.berhenti()
            testScheduler.advanceUntilIdle()
            assertFalse(pengumpul.isActive)
        }

    @Test
    fun mesinRusakSaatMemprosesMenampilkanMesinGagal() =
        runTest {
            val rusak = { MesinPalsu(mapOf(1 to "satu"), gagalDiNomor = 1) }
            val hasil = buat(berakhir(ucapan(1)), muat = rusak).periksa(permintaan).toList()
            assertEquals(MasalahPeriksa.MESIN_GAGAL, hasil.last().masalah)
        }

    @Test
    fun mikrofonGagalMenampilkanMikrofonTidakTersedia() =
        runTest {
            val rusak = flow<FloatArray> { throw MikrofonTidakTersedia("dipakai aplikasi lain") }
            val hasil = buat(rusak).periksa(permintaan).toList()
            assertEquals(MasalahPeriksa.MIKROFON_TIDAK_TERSEDIA, hasil.last().masalah)
        }

    @Test
    fun tanpaIzinPeriksaLangsungMelaporkanMasalah() =
        runTest {
            val hasil = buat(berakhir(ucapan(1)), izin = false).periksa(permintaan).toList()
            assertEquals(MasalahPeriksa.MIKROFON_TIDAK_TERSEDIA, hasil.single().masalah)
        }

    @Test
    fun kesiapanTanpaIzinMintaIzin() =
        runTest {
            assertEquals(Kesiapan.BUTUH_IZIN_MIKROFON, buat(berakhir(), izin = false).kesiapan())
        }

    @Test
    fun kesiapanSiapBilaMesinSehat() =
        runTest {
            assertEquals(Kesiapan.SIAP, buat(berakhir()).kesiapan())
        }

    @Test
    fun kesiapanTidakDidukungBilaMesinGagalDimuat() =
        runTest {
            val gagal = { throw MesinGagalDimuat("rusak") }
            assertEquals(Kesiapan.TIDAK_DIDUKUNG, buat(berakhir(), muat = gagal).kesiapan())
        }

    @Test
    fun kesiapanTidakDidukungBilaUjiKecepatanTerlaluLambat() =
        runTest {
            var jam = 0L
            ukur = { jam.also { jam += BATAS_UJI_KECEPATAN_MS + 1 } }
            assertEquals(Kesiapan.TIDAK_DIDUKUNG, buat(berakhir()).kesiapan())
        }

    @Test
    fun mesinDimuatSekaliSajaWalauKesiapanDitanyaBerulang() =
        runTest {
            var dimuat = 0
            val pemeriksa =
                buat(berakhir(), muat = {
                    dimuat++
                    MesinPalsu(emptyMap())
                })
            pemeriksa.kesiapan()
            pemeriksa.kesiapan()
            assertEquals(1, dimuat)
        }

    @Test
    fun catatanSkorHanyaBerisiAngkaDanBisaDiubahKeCsv() =
        runTest {
            val memori = CatatanSkorMemori()
            catatan = memori
            buat(berakhir(ucapan(1), ucapan(2))).periksa(permintaan).toList()
            val baris = memori.semua()
            assertEquals(listOf(1, 2), baris.map { it.urutan })
            assertEquals(listOf(1, 2), baris.map { it.ayatTerverifikasi })
            val csv = memori.keCsv().lines()
            assertEquals(3, csv.size)
            assertTrue(csv.first().startsWith("urutan,durasi_audio_ms"))
            assertNull(csv.firstOrNull { "satu" in it })
        }
}
