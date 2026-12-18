package io.github.diodoarrahman.tilawatime

import android.app.Application
import io.github.diodoarrahman.tilawatime.penjaga.JamAndroid
import io.github.diodoarrahman.tilawatime.penjaga.JedaAktif
import io.github.diodoarrahman.tilawatime.penjaga.ZonaWaktuAndroid
import io.github.diodoarrahman.tilawatime.shared.data.db.TilawaDatabase
import io.github.diodoarrahman.tilawatime.shared.data.db.buatDatabase
import io.github.diodoarrahman.tilawatime.shared.data.mushaf.JUMLAH_UNIT_MUSHAF
import io.github.diodoarrahman.tilawatime.shared.data.saldo.BukuKasSaldo
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.Jam
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.JedaDarurat
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.PencatatSaldo
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.SumberPenanda
import io.github.diodoarrahman.tilawatime.shared.domain.saldo.SumberSaldo
import io.github.diodoarrahman.tilawatime.shared.verifikasi.kontrak.PemeriksaBacaan
import io.github.diodoarrahman.tilawatime.shared.verifikasi.sementara.PemeriksaSementara

/**
 * Pintu masuk proses aplikasi, dan satu-satunya tempat yang membuat objek penting lalu membagikannya
 * ("DI manual", ADR-0011): seperti meteran listrik rumah, ada satu dan semua kamar memakai yang sama.
 */
class TilawaApplication : Application() {
    /** Dibuat saat pertama dipakai (lazy), jadi tidak memperlambat aplikasi saat dibuka. */
    val database: TilawaDatabase by lazy { buatDatabase(this) }

    val jam: Jam = JamAndroid

    // Satu objek mengisi seluruh kontrak saldo (ADR-0012), di atas buku kas Room (ADR-0006).
    private val bukuKasSaldo by lazy {
        BukuKasSaldo(database.bukuKasDao(), jam, ZonaWaktuAndroid, jumlahUnit = JUMLAH_UNIT_MUSHAF)
    }
    val pencatatSaldo: PencatatSaldo get() = bukuKasSaldo
    val sumberSaldo: SumberSaldo get() = bukuKasSaldo
    val jedaDarurat: JedaDarurat get() = bukuKasSaldo
    val sumberPenanda: SumberPenanda get() = bukuKasSaldo

    /** Pemeriksa bacaan (ADR-0017). SEMENTARA: hanya menunggu waktu minimal; diganti pemeriksa suara (F-007). */
    val pemeriksa: PemeriksaBacaan = PemeriksaSementara(jam)

    /** Aplikasi yang sedang dalam jeda darurat 5 menit (BR-08); hidup selama proses. */
    val jedaAktif = JedaAktif()
}
