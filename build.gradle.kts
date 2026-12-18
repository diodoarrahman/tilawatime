plugins {
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.kmp.library) apply false
    alias(libs.plugins.compose.multiplatform) apply false
    alias(libs.plugins.kover) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.room3) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.ktlint) apply false
    alias(libs.plugins.detekt) apply false
}

val ktlintPluginId =
    libs.plugins.ktlint
        .get()
        .pluginId
val detektPluginId =
    libs.plugins.detekt
        .get()
        .pluginId
val ktlintVersion = libs.versions.ktlint.get()

// Pemeriksa gaya (ktlint) dan pemeriksa kualitas (detekt) dipasang di semua modul.
// Keduanya ikut dijalankan oleh `./gradlew check`, jadi CI merah bila ada pelanggaran.
subprojects {
    apply(plugin = ktlintPluginId)
    apply(plugin = detektPluginId)

    extensions.configure<org.jlleitschuh.gradle.ktlint.KtlintExtension> {
        version.set(ktlintVersion)
        // Kode buatan generator (mis. kelas `Res` dari Compose Resources) ada di build/ dan bukan
        // tulisan kita, jadi tidak diperiksa gayanya. Semua kode di src/ tetap diperiksa penuh.
        filter {
            exclude { it.file.invariantSeparatorsPath.contains("/build/") }
        }
    }

    extensions.configure<io.gitlab.arturbosch.detekt.extensions.DetektExtension> {
        buildUponDefaultConfig = true
        config.setFrom(rootProject.files("config/detekt/detekt.yml"))
        source.setFrom(files("src"))
    }

    tasks.withType<io.gitlab.arturbosch.detekt.Detekt>().configureEach {
        jvmTarget = "17"
    }
}
