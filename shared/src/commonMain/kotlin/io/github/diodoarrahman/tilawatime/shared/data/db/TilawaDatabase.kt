package io.github.diodoarrahman.tilawatime.shared.data.db

import androidx.room3.AutoMigration
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor

/**
 * Lemari arsip utama aplikasi. Setiap perubahan skema wajib: naikkan `version`, tulis migrasi,
 * simpan skema JSON baru, dan tulis test migrasi (ADR-0007, L-06).
 */
@Database(
    entities = [EntriBukuKasEntity::class, DaftarBlokirEntity::class, KejadianPerlindunganEntity::class],
    version = 2,
    // v1 -> v2 hanya menambah dua tabel baru (M6), jadi Room boleh menulis migrasinya sendiri. Tetap dites.
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
@ConstructedBy(TilawaDatabaseConstructor::class)
abstract class TilawaDatabase : RoomDatabase() {
    abstract fun bukuKasDao(): BukuKasDao

    abstract fun daftarBlokirDao(): DaftarBlokirDao

    abstract fun kejadianPerlindunganDao(): KejadianPerlindunganDao
}

// Kode `actual`-nya ditulis otomatis oleh Room saat build, jadi peringatan "tanpa actual" bisa diabaikan.
@Suppress("KotlinNoActualForExpect")
expect object TilawaDatabaseConstructor : RoomDatabaseConstructor<TilawaDatabase> {
    override fun initialize(): TilawaDatabase
}
