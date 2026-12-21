import kotlinx.kover.gradle.plugin.dsl.CoverageUnit
import kotlinx.kover.gradle.plugin.dsl.KoverProjectExtension
import kotlinx.kover.gradle.plugin.dsl.KoverReportFiltersConfig

plugins {
    alias(libs.plugins.android.multiplatform.library) apply false
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.multiplatform) apply  false
    alias(libs.plugins.kotlin.jvm) apply  false
    alias(libs.plugins.ktor) apply  false
    alias(libs.plugins.vanniktech.mavenPublish) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.compose.multiplatform) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.room3) apply false
    alias(libs.plugins.dokka)
    alias(libs.plugins.kover)
}

dependencies {
    dokka(project(":mosaic-core"))
    dokka(project(":mosaic-client"))
    dokka(project(":mosaic-server"))
    dokka(project(":mosaic-server-test"))

    kover(project(":mosaic-core"))
    kover(project(":mosaic-ksp"))
    kover(project(":mosaic-server"))
    kover(project(":mosaic-client"))
    kover(project(":mosaic-server-test"))
}

tasks.register("publishMosaicGradlePlugin") {
    group = "publishing"
    description = "Publishes the mosaic-gradle-plugin build, which is an included build and so has no root project task."
    dependsOn(gradle.includedBuild("mosaic-gradle-plugin").task(":publish"))
}

tasks.register("publishMosaicGradlePluginToMavenLocal") {
    group = "publishing"
    description = "Publishes the mosaic-gradle-plugin build to the local Maven repository."
    dependsOn(gradle.includedBuild("mosaic-gradle-plugin").task(":publishToMavenLocal"))
}

val coverageExclusions: KoverReportFiltersConfig.() -> Unit = {
    excludes {
        // Room generates the database and DAO implementations; the DAOs' behavior is tested through the repository
        classes("*_Impl", "*_Impl$*")
        // Kotlin generates DefaultImpls for Java and older Kotlin callers of interface methods with a body; Kotlin code calls the interface method itself
        classes("*\$DefaultImpls")
        // Compose resources generates the Res accessors and collectors from the resource files
        classes("dev.catbit.mosaic.*.generated.resources.*")
        // mosaic-ksp generates these registries; the processor is tested in mosaic-ksp
        classes("dev.catbit.mosaic.core.triggers.BuiltInTriggerRegistry", "dev.catbit.mosaic.client.triggers.ClientTriggerRegistry")
        // Previews only render in the IDE; a repeated @Preview is stored in its Container annotation
        annotatedBy("androidx.compose.ui.tooling.preview.Preview", "androidx.compose.ui.tooling.preview.Preview\$Container")
    }
}

kover {
    reports {
        filters(coverageExclusions)
        verify {
            rule {
                minBound(67)
                minBound(41, CoverageUnit.BRANCH)
            }
        }
    }
}

subprojects {
    pluginManager.withPlugin("org.jetbrains.kotlinx.kover") {
        extensions.configure<KoverProjectExtension> {
            reports {
                filters(coverageExclusions)
            }
        }
    }
}
