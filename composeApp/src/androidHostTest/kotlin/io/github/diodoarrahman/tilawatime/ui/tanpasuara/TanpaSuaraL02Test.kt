package io.github.diodoarrahman.tilawatime.ui.tanpasuara

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

/** Kata yang tidak boleh muncul di kode layar tanpa suara: tanda memakai teks atau data mushaf (L-02). */
private val TERLARANG =
    listOf("ui.mushaf", "shared.data.mushaf", "mushaf.json", "amiriQuranFamily", "PembacaBundelMushaf")

/**
 * L-02: layar mode tanpa suara tidak memuat komponen teks mushaf. Test ini memindai seluruh berkas sumber layar
 * `ui/tanpasuara` (berjalan dari folder modul `composeApp`) dan gagal bila ada yang memakai teks atau data mushaf.
 */
class TanpaSuaraL02Test {
    private val folder = File("src/commonMain/kotlin/io/github/diodoarrahman/tilawatime/ui/tanpasuara")

    @Test
    fun l02LayarTanpaSuaraTidakMemakaiKomponenAtauDataMushaf() {
        val berkas = folder.listFiles { f -> f.extension == "kt" }.orEmpty()
        assertTrue(berkas.isNotEmpty(), "folder layar tanpa suara tidak ditemukan: ${folder.absolutePath}")
        berkas.forEach { f ->
            val isi = f.readText(Charsets.UTF_8)
            TERLARANG.forEach { kata ->
                assertTrue(kata !in isi, "${f.name} memuat '$kata' (L-02)")
            }
        }
    }
}
