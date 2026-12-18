package io.github.diodoarrahman.tilawatime

import android.app.Application
import io.github.diodoarrahman.tilawatime.shared.data.db.TilawaDatabase
import io.github.diodoarrahman.tilawatime.shared.data.db.buatDatabase

/**
 * Pintu masuk proses aplikasi, dan satu-satunya tempat yang membuat objek penting lalu membagikannya
 * ("DI manual", ADR-0011): seperti meteran listrik rumah, ada satu dan semua kamar memakai yang sama.
 */
class TilawaApplication : Application() {
    /** Dibuat saat pertama dipakai (lazy), jadi tidak memperlambat aplikasi saat dibuka. */
    val database: TilawaDatabase by lazy { buatDatabase(this) }
}
