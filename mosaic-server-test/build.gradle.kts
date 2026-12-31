import org.jetbrains.compose.ExperimentalComposeLibrary
import kotlinx.kover.gradle.plugin.dsl.CoverageUnit

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.vanniktech.mavenPublish)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.dokka)
    alias(libs.plugins.kover)
}

mavenPublishing {
    publishToMavenCentral()
    signAllPublications()

    coordinates(
        groupId = "dev.catbit",
        artifactId = "mosaic-server-test",
        version = libs.versions.mosaic.get()
    )

    pom {
        name = "Mosaic Server Test"
        description = "Runs the real Mosaic client offscreen against a backend in unit tests, with simulated devices, networks and resources."
        url = "https://github.com/RodrigoFerreira001/Mosaic"

        licenses {
            license {
                name = "Apache License 2.0"
                url = "https://www.apache.org/licenses/LICENSE-2.0"
            }
        }

        developers {
            developer {
                id = "RodrigoFerreira001"
                name = "Rodrigo Ferreira"
                url = "https://github.com/RodrigoFerreira001"
            }
        }

        scm {
            url = "https://github.com/RodrigoFerreira001/Mosaic"
            connection = "scm:git:git://github.com/RodrigoFerreira001/Mosaic.git"
            developerConnection = "scm:git:ssh://git@github.com/RodrigoFerreira001/Mosaic.git"
        }
    }
}

kotlin {
    jvmToolchain(21)
}

tasks.test {
    systemProperty("java.awt.headless", "true")
    filter { excludeTestsMatching("*RecordEnvironmentTest") }
    // A session spends most of its time waiting, and each has a storage of its own
    maxParallelForks = 3
}

val recordEnvironmentTest by tasks.registering(Test::class) {
    description = "Runs the test that needs MOSAIC_RECORD=true in the environment of the test JVM."
    group = "verification"
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    environment("MOSAIC_RECORD", "true")
    filter { includeTestsMatching("*RecordEnvironmentTest") }
}

tasks.check {
    dependsOn(recordEnvironmentTest)
}

dependencies {
    api(projects.mosaicCore)
    api(projects.mosaicServer)
    api(projects.mosaicClient)

    @OptIn(ExperimentalComposeLibrary::class)
    api(compose.uiTest)
    api(compose.desktop.common)
    // Skiko ships one native runtime per host; a test dependency must run on every developer's and CI's OS
    runtimeOnly(compose.desktop.macos_arm64)
    runtimeOnly(compose.desktop.macos_x64)
    runtimeOnly(compose.desktop.linux_x64)
    runtimeOnly(compose.desktop.linux_arm64)
    runtimeOnly(compose.desktop.windows_x64)

    api(libs.ktor.server.test.host)
    api(libs.ktor.client.mock)
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.client.core)

    api(libs.koin.core)
    implementation(libs.koin.compose)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.collections.immutable)
    implementation(libs.kotlinx.coroutines.swing)
    api(libs.compose.material3)
    api(libs.compose.components.resources)
    implementation(libs.material.symbols)
    implementation(libs.compose.viewmodel)
    implementation(libs.compose.material3.adaptative)
    implementation(libs.compose.lifecycle.runtime.compose)
    implementation(libs.filekit.core)
    implementation(libs.room3.runtime)
    implementation(libs.androidx.sqlite.bundled)
    implementation(libs.kotlin.test)

    testImplementation(libs.kotlin.test)
    testImplementation(projects.testSupport)
    testImplementation(libs.ktor.server.content.negotiation)
    testImplementation(libs.ktor.serialization.kotlinx.json)
}

compose.resources {
    generateResClass = never
}

kover {
    reports {
        verify {
            rule {
                minBound(100)
                minBound(98, CoverageUnit.BRANCH)
            }
        }
    }
}
