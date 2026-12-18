package io.github.diodoarrahman.tilawatime.verifikasi

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private const val DURASI_PENDEK_DETIK = 5
private const val DURASI_ACUAN_DETIK = 10
private const val DURASI_PANJANG_DETIK = 20
private val DURASI_UJI_DETIK = listOf(DURASI_PENDEK_DETIK, DURASI_ACUAN_DETIK, DURASI_PANJANG_DETIK)
private const val UKURAN_TEKS = 14f
private const val DUA_PI = 2 * PI
private const val DURASI_PEMANASAN_DETIK = 2
private const val NADA_DASAR_HZ = 180.0
private const val NADA_ATAS_HZ = 1_300.0
private const val AMPLITUDO_NADA = 0.2
private const val AMPLITUDO_DERAU = 0.05f
private const val TENGAH_DERAU = 0.5f
private const val NANO_PER_MILI = 1_000_000.0
private const val MILI_PER_DETIK = 1_000.0
private const val BATAS_LAMBAT_DETIK_10 = 2.0
private const val PADDING_LAYAR = 32
private const val BENIH_ACAK = 7

/**
 * Alat ukur kecepatan mesin ASR, hanya di build debug. Memakai sinyal buatan (nada + derau), jadi teks hasilnya
 * tidak bermakna; yang diukur hanya waktu. Tidak menyimpan atau mengirim apa pun (L-03, L-04).
 *
 * Cara baca: "rasio" = waktu proses / lama audio. Di bawah 1 berarti lebih cepat dari suara; batas keputusan
 * ADR-0005 adalah proses 10 detik audio di bawah 2 detik.
 */
class LayarUjiKecepatan : Activity() {
    private lateinit var keluaran: TextView
    private var mesin: MesinAsrSherpa? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        keluaran = TextView(this).apply { textSize = UKURAN_TEKS }
        val tombol =
            Button(this).apply {
                text = "Mulai uji (${DURASI_UJI_DETIK.joinToString(" / ")} detik)"
                setOnClickListener {
                    isEnabled = false
                    Thread {
                        jalankanUji()
                        runOnUiThread { isEnabled = true }
                    }.start()
                }
            }
        val tombolBagikan =
            Button(this).apply {
                text = "Bagikan catatan skor (CSV)"
                setOnClickListener { bagikanCatatan() }
            }
        val isi =
            LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(PADDING_LAYAR, PADDING_LAYAR, PADDING_LAYAR, PADDING_LAYAR)
                addView(tombol)
                addView(tombolBagikan)
                addView(keluaran)
            }
        setContentView(
            ScrollView(this).apply {
                addView(isi, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            },
        )
    }

    override fun onDestroy() {
        mesin?.close()
        mesin = null
        super.onDestroy()
    }

    private fun jalankanUji() {
        tulis("Memuat model...")
        val mulaiMuat = System.nanoTime()
        val dimuat =
            try {
                mesin ?: MesinAsrSherpa.muat(this).also { mesin = it }
            } catch (galat: MesinGagalDimuat) {
                tulis("GAGAL: ${galat.message} (${galat.cause})")
                return
            }
        tulis("Waktu muat: ${ms(System.nanoTime() - mulaiMuat)} ms")
        dimuat.ubahKeTeks(sinyalBuatan(DURASI_PEMANASAN_DETIK))
        tulis("Pemanasan selesai.")
        for (detik in DURASI_UJI_DETIK) {
            val sampel = sinyalBuatan(detik)
            val mulai = System.nanoTime()
            dimuat.ubahKeTeks(sampel)
            val prosesMs = ms(System.nanoTime() - mulai)
            val rasio = prosesMs / (detik * MILI_PER_DETIK)
            tulis("Audio $detik detik: proses $prosesMs ms, rasio ${"%.2f".format(rasio)}")
            if (detik == DURASI_ACUAN_DETIK && prosesMs / MILI_PER_DETIK > BATAS_LAMBAT_DETIK_10) {
                tulis("!! 10 detik audio butuh lebih dari 2 detik: lapor ke Diodo (ADR-0005).")
            }
        }
        tulis("Selesai.")
    }

    private fun sinyalBuatan(detik: Int): FloatArray {
        val acak = Random(BENIH_ACAK)
        return FloatArray(detik * LAJU_SAMPEL_HZ) { i ->
            val t = i.toDouble() / LAJU_SAMPEL_HZ
            val nada = sin(DUA_PI * NADA_DASAR_HZ * t) + sin(DUA_PI * NADA_ATAS_HZ * t)
            (AMPLITUDO_NADA * nada).toFloat() + (acak.nextFloat() - TENGAH_DERAU) * AMPLITUDO_DERAU
        }
    }

    /** Membagikan catatan skor sebagai teks CSV lewat share sheet. Hanya angka, tanpa audio (L-03). */
    private fun bagikanCatatan() {
        val kirim =
            Intent(Intent.ACTION_SEND)
                .setType("text/csv")
                .putExtra(Intent.EXTRA_SUBJECT, "Catatan skor verifikasi TilawaTime")
                .putExtra(Intent.EXTRA_TEXT, CatatanDebug.memori.keCsv())
        startActivity(Intent.createChooser(kirim, "Bagikan catatan skor"))
    }

    private fun ms(nano: Long): Long = (nano / NANO_PER_MILI).toLong()

    private fun tulis(baris: String) = runOnUiThread { keluaran.append(baris + "\n") }
}
