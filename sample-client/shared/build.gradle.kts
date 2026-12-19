@file:OptIn(ExperimentalWasmDsl::class)
@file:Suppress("UnstableApiUsage")

import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.multiplatform.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
    id("mosaic-build-config")
}

buildConfig {
    packageName.set("dev.catbit.mosaic.sample.client")
}

kotlin {
    android {
        namespace = "dev.catbit.mosaic.sample.shared"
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
    }

    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }

    jvm()

    wasmJs {
        browser()
    }

    sourceSets {
        commonMain {
            kotlin.srcDir(
                tasks.named("generateBuildConfig").map {
                    layout.buildDirectory.dir("generated/buildconfig")
                }
            )
        }
        commonMain.dependencies {
            // Mosaic
            implementation(projects.sampleCore)
            implementation(projects.mosaicCore)
            api(projects.mosaicClient)

            // Compose
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)

            // Material Symbols
            implementation(libs.material.symbols)

            // Adaptive
            implementation(libs.compose.material3.adaptative)
            implementation(libs.compose.viewmodel)

            // Navigation3
            implementation(libs.compose.navigation3.ui)
            implementation(libs.compose.navigation3.adaptiveNavigation3)
            implementation(libs.compose.navigation3.viewmodelNavigation3)

            // Koin
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)

            // Kotlinx Collections Immutable
            implementation(libs.kotlinx.collections.immutable)

            // Kotlin serialization
            implementation(libs.kotlinx.serialization.json)

            // Coroutines
            implementation(libs.kotlinx.coroutines.core)

            // Shimmer
            implementation(libs.shimmer)

            // Kotlinx Datetime
            implementation(libs.kotlinx.datetime)

            // Markdown reder
            implementation(libs.markdown.render.core)
            implementation(libs.markdown.render.m3)
            implementation(libs.markdown.render.code)
        }
    }
}

tasks.matching { it.name == "checkComposeUiTestConfigurationForWasmJs" }.configureEach {
    // This module has no tests; the guard is for wasmJs UI tests, and the executable is webApp
    enabled = false
}
