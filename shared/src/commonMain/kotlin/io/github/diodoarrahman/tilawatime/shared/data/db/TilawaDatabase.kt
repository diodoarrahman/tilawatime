package io.github.diodoarrahman.tilawatime.shared.data.db

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor

/**
 * Lemari arsip utama aplikasi. Setiap perubahan skema wajib: naikkan `version`, tulis migrasi,
 * simpan skema JSON baru, dan tulis test migrasi (ADR-0007, L-06).
 */
@Database(entities = [EntriBukuKasEntity::class], version = 1)
@ConstructedBy(TilawaDatabaseConstructor::class)
abstract class TilawaDatabase : RoomDatabase() {
    abstract fun bukuKasDao(): BukuKasDao
}

// Kode `actual`-nya ditulis otomatis oleh Room saat build, jadi peringatan "tanpa actual" bisa diabaikan.
@Suppress("KotlinNoActualForExpect")
expect object TilawaDatabaseConstructor : RoomDatabaseConstructor<TilawaDatabase> {
    override fun initialize(): TilawaDatabase
}
