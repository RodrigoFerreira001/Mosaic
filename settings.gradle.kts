rootProject.name = "Mosaic"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    includeBuild("sample-buildSrc")
    includeBuild("mosaic-gradle-plugin")

    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        mavenLocal()
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

// Library
include(":mosaic-client")
include(":mosaic-server")
include(":mosaic-core")
include(":mosaic-ksp")
include(":mosaic-server-test")

// Shared by the tests of the modules above; not published
include(":test-support")

// Sample
include(":sample-client:shared")
include(":sample-client:androidApp")
include(":sample-client:desktopApp")
include(":sample-client:webApp")
include(":sample-server")
include(":sample-core")
