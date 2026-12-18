package io.github.diodoarrahman.tilawatime.penjaga

import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Momen
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class JedaAktifTest {
    private val ig = "com.instagram.android"

    private fun momen(
        monotonikMs: Long,
        dindingMs: Long = 0,
    ) = Momen(dindingMs, monotonikMs)

    @Test
    fun br08JedaBerlakuLimaMenitLaluHabis() {
        val jeda = JedaAktif()
        jeda.berikan(ig, momen(1_000))
        assertEquals(setOf(ig), jeda.yangAktif(momen(1_000 + LAMA_JEDA_DARURAT_MS - 1)))
        assertTrue(jeda.yangAktif(momen(1_000 + LAMA_JEDA_DARURAT_MS)).isEmpty())
    }

    @Test
    fun br08LamaJedaLimaMenit() {
        assertEquals(300_000L, LAMA_JEDA_DARURAT_MS)
    }

    @Test
    fun br12MemundurkanJamDindingTidakMemperpanjangJeda() {
        val jeda = JedaAktif()
        jeda.berikan(ig, momen(monotonikMs = 0, dindingMs = 5_000_000))
        val setelahMundur = momen(monotonikMs = LAMA_JEDA_DARURAT_MS, dindingMs = 1_000)
        assertTrue(jeda.yangAktif(setelahMundur).isEmpty())
    }

    @Test
    fun jedaAplikasiLainTidakMemengaruhi() {
        val jeda = JedaAktif()
        jeda.berikan(ig, momen(0))
        assertTrue("com.tiktok" !in jeda.yangAktif(momen(1)))
    }
}
