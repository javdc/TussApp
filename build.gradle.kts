import com.diffplug.gradle.spotless.SpotlessExtension

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt.android) apply false
    alias(libs.plugins.navigation.safeargs.kotlin) apply false
    alias(libs.plugins.room) apply false
    alias(libs.plugins.spotless) apply false
}

val ktlintOverrides = mapOf(
    "max_line_length" to "160",
    "ij_kotlin_allow_trailing_comma" to "true",
    "ij_kotlin_allow_trailing_comma_on_call_site" to "true",
    "ktlint_standard_function-signature" to "disabled",
    "ktlint_standard_class-signature" to "disabled",
    "ktlint_standard_function-literal" to "disabled",
    "ktlint_standard_value-parameter-comment" to "disabled",
)

allprojects {
    apply(plugin = "com.diffplug.spotless")
    val isRootProject = this == rootProject
    extensions.configure<SpotlessExtension> {
        kotlin {
            target("src/**/*.kt")
            if (isRootProject) {
                target("buildSrc/src/**/*.kt")
            }
            ktlint("1.5.0").editorConfigOverride(ktlintOverrides)
        }
        kotlinGradle {
            target("*.gradle.kts")
            if (isRootProject) {
                target("buildSrc/*.gradle.kts")
            }
            ktlint("1.5.0").editorConfigOverride(ktlintOverrides)
        }
    }
}
