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
}

dependencies {
    dokka(project(":mosaic-core"))
    dokka(project(":mosaic-client"))
    dokka(project(":mosaic-server"))
    dokka(project(":mosaic-server-test"))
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
