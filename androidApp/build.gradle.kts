// Modul `androidApp`: pintu masuk aplikasi Android dan bagian khusus Android
// (penjaga blokir, layanan latar, perekam suara). Kotlin sudah bawaan AGP 9.
import java.net.URI
import java.security.MessageDigest

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
}

// M5 (ADR-0005, ADR-0018): berkas besar untuk verifikasi bacaan TIDAK di-commit. Diunduh saat build dan
// dicek sha256-nya; beda satu huruf pun = build gagal. Aplikasi sendiri tetap tanpa jaringan (L-04).
// Mengganti revisi atau versi berarti menghitung ulang sha256 dan menulis ADR baru.
val revisiModelVerifikasi = "a291b33fd5a31cc4f212363ee1ba2d56d9710b49" // Abdou/quran-asr-tiny di Hugging Face
val sha256ModelVerifikasi = "58de6db034bb4f6516b3bc1c68e7a0ac4e77abffe603a550ee87b39dcd0c7ac6"
val sha256DaftarHuruf = "75b53814499cee84a07c7b7a318524d30bcaf84273c0f8b28a04176023e8c74f"
val sha256PemotongSuara = "9e2449e1087496d8d4caba907f23e0bd3f78d91fa552479bb9c23ac09cbb1fd6" // silero_vad.onnx
val sha256Sherpa = "1a0408dd0b315e20c2f7a340476c56e5581e923f44e0dc38e9f7750640905efc" // sherpa-onnx-<versi>.aar

abstract class UnduhBerkas : DefaultTask() {
    /** Tiap baris: `nama|alamat|sha256`. `nama` boleh memuat subfolder. */
    @get:Input
    abstract val berkas: ListProperty<String>

    @get:OutputDirectory
    abstract val keluaran: DirectoryProperty

    @TaskAction
    fun unduh() {
        val folder = keluaran.get().asFile
        for (baris in berkas.get()) {
            val (nama, alamat, sha256Harapan) = baris.split("|")
            val tujuan = File(folder, nama)
            tujuan.parentFile.mkdirs()
            if (tujuan.exists() && sha256(tujuan) == sha256Harapan) continue
            logger.lifecycle("Mengunduh $nama")
            val sementara = File(folder, "$nama.bagian")
            URI(alamat).toURL().openStream().use { masuk -> sementara.outputStream().use { masuk.copyTo(it) } }
            val hasil = sha256(sementara)
            check(hasil == sha256Harapan) {
                sementara.delete()
                "sha256 $nama tidak cocok. Harapan $sha256Harapan, dapat $hasil."
            }
            tujuan.delete()
            check(sementara.renameTo(tujuan)) { "Gagal memindahkan $nama" }
        }
    }

    private fun sha256(berkas: File): String {
        val ringkasan = MessageDigest.getInstance("SHA-256")
        berkas.inputStream().use { masuk ->
            val buffer = ByteArray(BUFFER_BYTE)
            while (true) {
                val n = masuk.read(buffer)
                if (n < 0) break
                ringkasan.update(buffer, 0, n)
            }
        }
        return ringkasan.digest().joinToString("") { "%02x".format(it) }
    }

    private companion object {
        const val BUFFER_BYTE = 1 shl 16
    }
}

val versiSherpa =
    libs.versions.sherpa.onnx
        .get()
val alamatModel = "https://huggingface.co/Abdou/quran-asr-tiny/resolve/$revisiModelVerifikasi"
val berkasPustakaSherpa = "sherpa-onnx-$versiSherpa.aar"

val unduhPustakaVerifikasi =
    tasks.register<UnduhBerkas>("unduhPustakaVerifikasi") {
        group = "verifikasi"
        description = "Mengunduh pustaka sherpa-onnx (rilis resmi GitHub) dan mengecek sha256."
        berkas.set(
            listOf(
                "$berkasPustakaSherpa|https://github.com/k2-fsa/sherpa-onnx/releases/download/" +
                    "v$versiSherpa/$berkasPustakaSherpa|$sha256Sherpa",
            ),
        )
        keluaran.set(layout.buildDirectory.dir("unduhan/pustaka"))
    }

val unduhModelVerifikasi =
    tasks.register<UnduhBerkas>("unduhModelVerifikasi") {
        group = "verifikasi"
        description = "Mengunduh model pengenal bacaan + pemotong suara dan mengecek sha256."
        berkas.set(
            listOf(
                "verifikasi/model.int8.onnx|$alamatModel/model.int8.onnx|$sha256ModelVerifikasi",
                "verifikasi/tokens.txt|$alamatModel/tokens.txt|$sha256DaftarHuruf",
                "verifikasi/silero_vad.onnx|https://github.com/k2-fsa/sherpa-onnx/releases/download/" +
                    "asr-models/silero_vad.onnx|$sha256PemotongSuara",
            ),
        )
        keluaran.set(layout.buildDirectory.dir("unduhan/aset"))
    }

android {
    namespace = "io.github.diodoarrahman.tilawatime"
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

    defaultConfig {
        applicationId = "io.github.diodoarrahman.tilawatime"
        minSdk =
            libs.versions.android.minSdk
                .get()
                .toInt()
        targetSdk =
            libs.versions.android.targetSdk
                .get()
                .toInt()
        versionCode = 1
        versionName = "0.0.1"

        // HP target v1: 64 bit dan 32 bit ARM. x86_64 hanya untuk emulator (build debug).
        ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a") }

        // Nilai sha256 yang sama dipakai lagi saat aplikasi memuat model (ADR-0005).
        buildConfigField("String", "SHA256_MODEL_VERIFIKASI", "\"$sha256ModelVerifikasi\"")
        buildConfigField("String", "SHA256_DAFTAR_HURUF", "\"$sha256DaftarHuruf\"")
        buildConfigField("String", "SHA256_PEMOTONG_SUARA", "\"$sha256PemotongSuara\"")
    }

    buildTypes {
        debug {
            ndk { abiFilters += "x86_64" }
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    // Model ONNX dibaca sherpa-onnx langsung dari aset; tidak perlu dikompres.
    androidResources { noCompress += "onnx" }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

androidComponents {
    onVariants { varian ->
        varian.sources.assets?.addGeneratedSourceDirectory(unduhModelVerifikasi, UnduhBerkas::keluaran)
    }
}

dependencies {
    implementation(files(unduhPustakaVerifikasi.flatMap { it.keluaran.file(berkasPustakaSherpa) }))
    implementation(projects.composeApp)
    implementation(projects.shared)
    implementation(libs.androidx.activity.compose)
    implementation(libs.kotlinx.coroutines.core)
    implementation(compose.ui)
    implementation(compose.runtime)

    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
