@file:OptIn(ExperimentalWasmDsl::class)
@file:Suppress("UnstableApiUsage")

import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import kotlinx.kover.gradle.plugin.dsl.AggregationType
import kotlinx.kover.gradle.plugin.dsl.CoverageUnit

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.multiplatform.library)
    alias(libs.plugins.vanniktech.mavenPublish)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.room3)
    alias(libs.plugins.ksp)
    alias(libs.plugins.dokka)
    alias(libs.plugins.kover)
}

mavenPublishing {
    publishToMavenCentral()
    signAllPublications()

    coordinates(
        groupId = "dev.catbit",
        artifactId = "mosaic-client",
        version = libs.versions.mosaic.get()
    )

    pom {
        name = "Mosaic Client"
        description = "Compose Multiplatform rendering and event execution engine for the Mosaic Server-Driven UI framework."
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

    android {
        namespace = "dev.catbit.mosaic.client"
        compileSdk {
            version = release(libs.versions.android.compileSdk.get().toInt()) {
                minorApiLevel = 1
            }
        }
        minSdk = libs.versions.android.minSdk.get().toInt()

        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }

        androidResources {
            enable = true
        }

        withHostTest {
            isIncludeAndroidResources = true
        }

        withDeviceTest {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }

    iosArm64()
    iosSimulatorArm64()

    jvm {
        compilerOptions {
            jvmTarget = JvmTarget.JVM_21
        }
    }

    wasmJs {
        browser()
        binaries.executable()
    }

    @OptIn(ExperimentalKotlinGradlePluginApi::class)
    applyDefaultHierarchyTemplate {
        common {
            group("skiko") {
                withJvm()
                withIosArm64()
                withIosSimulatorArm64()
                withWasmJs()
            }
        }
    }

    sourceSets {
        commonMain.dependencies {
            // Mosaic core
            implementation(projects.mosaicCore)

            // Room 3
            implementation(libs.room3.runtime)

            // Compose
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            api(libs.compose.material3)
            implementation(libs.compose.ui)
            api(libs.compose.components.resources)

            // Material Symbols
            implementation(libs.material.symbols)

            // Navigation
            implementation(libs.compose.navigation3.ui)
            implementation(libs.compose.navigation3.adaptiveNavigation3)
            implementation(libs.compose.navigation3.viewmodelNavigation3)
            implementation(libs.compose.viewmodel)
            implementation(libs.compose.material3.adaptative)
            implementation(libs.compose.lifecycle.runtime.compose)

            // Koin
            api(libs.koin.core)
            implementation(libs.koin.core.viewmodel)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)

            // Kotlin serialization
            implementation(libs.kotlinx.serialization.json)

            // Ktor
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.client.serialization)
            implementation(libs.ktor.serialization.kotlinx.json)

            // Coil
            implementation(libs.coil.compose)
            implementation(libs.coil.network)

            // Shimmer
            implementation(libs.shimmer)

            // Datetime
            implementation(libs.kotlinx.datetime)

            // Kotlinx Collections Immutable
            implementation(libs.kotlinx.collections.immutable)

            // FileKit
            api(libs.filekit.core)
            implementation(libs.filekit.dialogs)
            implementation(libs.filekit.dialogs.compose)
        }

        androidMain.dependencies {
            // Ktor
            implementation(libs.ktor.client.okhttp)
            // Exif orientation handling for camera captures
            implementation(libs.androidx.exifinterface)
            // SQLite driver
            implementation(libs.androidx.sqlite.bundled)
        }

        iosMain.dependencies {
            // Ktor
            implementation(libs.ktor.client.darwin)
            // SQLite driver
            implementation(libs.androidx.sqlite.bundled)
        }

        jvmMain.dependencies {
            // Ktor
            implementation(libs.ktor.client.okhttp)
            // SQLite driver
            implementation(libs.androidx.sqlite.bundled)
            // Webcam Capture
            implementation(libs.webcam.capture)
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(projects.testSupport)
            implementation(libs.compose.ui.test)
            implementation(libs.ktor.client.mock)
        }

        jvmTest.dependencies {
            implementation(compose.desktop.currentOs)
        }

        getByName("androidHostTest").dependencies {
            implementation(libs.robolectric)
            implementation(libs.androidx.compose.ui.test.manifest)
            // Robolectric runs on the host JVM, where the Android build of the bundled SQLite has no
            // native library to load; the JVM build carries the host's.
            implementation(libs.androidx.sqlite.bundled.jvm)
        }

        getByName("androidDeviceTest").dependencies {
            implementation(libs.kotlin.test)
            implementation(projects.testSupport)
            implementation(libs.androidx.test.runner)
            implementation(libs.androidx.test.core)
            implementation(libs.androidx.test.junit)
            implementation(libs.androidx.test.uiautomator)
            implementation(libs.androidx.activity.compose)
        }

        wasmJsMain.dependencies {
            // Ktor
            implementation(libs.ktor.client.js)
            // SQLite driver (OPFS-based Web Worker) — published on npm so this dependency
            // propagates to any project consuming mosaic-client, not just this monorepo.
            implementation(libs.androidx.sqlite.web)
            implementation(npm("@catbit.dev/sqlite-wasm-worker", "1.0.1"))
            // OPFS file handler (dedicated Web Worker) — same as above, published on npm.
            implementation(npm("@catbit.dev/opfs-wasm-worker", "1.1.0"))
        }
    }

    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }
}

afterEvaluate {
    tasks.named("extractAndroidMainAnnotations") {
        dependsOn("kspAndroidMain")
    }
}

dependencies {

    add("kspAndroid", libs.room3.compiler)
    add("kspJvm", libs.room3.compiler)
    add("kspIosArm64", libs.room3.compiler)
    add("kspIosSimulatorArm64", libs.room3.compiler)
    add("kspWasmJs", libs.room3.compiler)
}

room3 {
    schemaDirectory("$projectDir/schemas")
}

ksp {
    arg("mosaic.triggers.package", "dev.catbit.mosaic.client.triggers")
    arg("mosaic.triggers.name", "ClientTriggerRegistry")
}

dependencies {
    add("kspCommonMainMetadata", projects.mosaicKsp)
}

kotlin.sourceSets.commonMain {
    kotlin.srcDir(layout.buildDirectory.dir("generated/ksp/metadata/commonMain/kotlin"))
}

tasks.configureEach {
    val readsGeneratedSources = name.startsWith("ksp") || name.startsWith("compile") && name.contains("Kotlin") || name.endsWith("ourcesJar")
    if (name != "kspCommonMainKotlinMetadata" && readsGeneratedSources) {
        dependsOn("kspCommonMainKotlinMetadata")
    }
}

compose {
    resources {
        publicResClass = true
        packageOfResClass = "dev.catbit.mosaic.client.generated.resources"
    }
}

kover {
    reports {
        verify {
            rule {
                // Kover cannot leave single lines out. These 71 run but are not counted (empty and inline bodies),
                // or cannot run (the throw the compiler adds to an exhaustive when); any other line fails the build
                maxBound(71, CoverageUnit.LINE, AggregationType.MISSED_COUNT)
                minBound(88, CoverageUnit.BRANCH)
            }
        }
    }
}

tasks.named<Test>("jvmTest") {
    // Stand-ins for the commands of Windows and Linux that `Platform` runs, so each system is tested on any other.
    environment("PATH", "$projectDir/src/jvmTest/bin:${System.getenv("PATH")}")
}

tasks.matching { it.name == "wasmJsBrowserTest" }.withType<org.jetbrains.kotlin.gradle.targets.js.testing.KotlinJsTest>().configureEach {
    // These tests start the whole MosaicApplication and wait for it with waitUntil, which in the
    // browser blocks the only thread the app needs to load its storage and its graph.
    listOf("ApplicationStartupTest", "DeepLinkNavigationTest", "NestedDepthNavigationTest", "ScreenTransitionTest", "StateRestorationTest").forEach {
        filter.excludeTestsMatching("dev.catbit.mosaic.client.application.$it")
    }
}
