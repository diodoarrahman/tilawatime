package io.github.diodoarrahman.tilawatime.shared.data.db

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers

private const val NAMA_BERKAS_DATABASE = "tilawatime.db"

/**
 * Membuat database di penyimpanan privat aplikasi.
 * Sengaja TIDAK ada `fallbackToDestructiveMigration`: data pengguna tidak boleh hilang saat update (L-06).
 */
fun buatDatabase(context: Context): TilawaDatabase =
    Room
        .databaseBuilder<TilawaDatabase>(
            context = context,
            name = context.getDatabasePath(NAMA_BERKAS_DATABASE).absolutePath,
        ).setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
