@file:OptIn(ExperimentalWasmDsl::class)

import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    id("dev.catbit.mosaic.pwa")
}

kotlin {
    wasmJs {
        browser()
        binaries.executable()
    }

    sourceSets {
        webMain.dependencies {
            implementation(projects.sampleClient.shared)
            implementation(libs.compose.ui)
        }
    }
}

mosaicPwa {
    enabled = providers.gradleProperty("mosaic.pwa").map(String::toBoolean).orElse(false)
    name = "Mosaic Showroom"
    shortName = "Mosaic"
    description = "Interactive showroom of the Mosaic server-driven UI framework."
    themeColor = "#F8F9FF"
    backgroundColor = "#F8F9FF"
    icon = file("pwa/icon.png")
    edgeToEdge = true
}
