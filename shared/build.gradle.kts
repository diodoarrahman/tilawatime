// Modul `shared`: otak aturan (domain) dan data. Tidak boleh bergantung pada UI.
// Ditulis untuk Kotlin Multiplatform supaya bisa dipakai ulang di iOS (v2).
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.kover)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room3)
}

kotlin {
    android {
        namespace = "io.github.diodoarrahman.tilawatime.shared"
        compileSdk {
            version =
                release(
                    libs.versions.android.compileSdk
                        .get()
                        .toInt(),
                ) {
                    minorApiLevel =
                        libs.versions.android.compileSdkMinor
                            .get()
                            .toInt()
                }
        }
        minSdk =
            libs.versions.android.minSdk
                .get()
                .toInt()

        withHostTest { }

        // Test yang berjalan di emulator/HP sungguhan: dipakai untuk database (SQLite Android asli).
        withDeviceTest {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            api(libs.room3.runtime)
            implementation(libs.androidx.sqlite.bundled)
        }
        getByName("androidDeviceTest").dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.androidx.test.core)
            implementation(libs.androidx.test.runner)
            implementation(libs.androidx.test.ext.junit)
            implementation(libs.room3.testing)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

// Skema database diekspor sebagai JSON dan ikut di-commit (ADR-0007): dasar test migrasi.
room3 {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    // KSP = mesin fotokopi: menulis kode Room yang membosankan saat build.
    add("kspAndroid", libs.room3.compiler)
}

// Cakupan test minimal 80% untuk otak aturan (CLAUDE.md). Kode buatan Room (*_Impl) dan perakit database
// Android tidak ikut dihitung: mereka diuji di emulator (androidDeviceTest), bukan di laptop.
kover {
    reports {
        filters {
            excludes {
                classes(
                    "*_Impl",
                    "*_Impl\$*",
                    "*DatabaseConstructor",
                    "*.BuatDatabaseKt",
                    "*.TilawaDatabase",
                )
            }
        }
        verify {
            rule {
                minBound(80)
            }
        }
    }
}
