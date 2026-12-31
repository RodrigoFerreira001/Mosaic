import kotlinx.kover.gradle.plugin.dsl.CoverageUnit

plugins {
    alias(libs.plugins.kotlin.jvm)
    `java-gradle-plugin`
    alias(libs.plugins.vanniktech.mavenPublish)
    alias(libs.plugins.kover)
}

group = "dev.catbit"
version = libs.versions.mosaic.get()

gradlePlugin {
    plugins {
        create("mosaicPwa") {
            id = "dev.catbit.mosaic.pwa"
            implementationClass = "dev.catbit.mosaic.gradle.pwa.MosaicPwaPlugin"
            displayName = "Mosaic PWA"
            description = "Turns the Wasm distribution of a Mosaic web app into a Progressive Web App."
        }
    }
}

mavenPublishing {
    publishToMavenCentral()
    signAllPublications()

    coordinates(
        groupId = "dev.catbit",
        artifactId = "mosaic-gradle-plugin",
        version = libs.versions.mosaic.get()
    )

    pom {
        name = "Mosaic Gradle Plugin"
        description = "Gradle plugin that turns the Wasm distribution of a Mosaic web app into a Progressive Web App."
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
    jvmToolchain(17)
}

// This is an included build, which cannot depend on a module of the main one
sourceSets.test {
    kotlin.srcDir("../test-support/src/commonMain/kotlin")
}

dependencies {
    testImplementation(libs.kotlin.test)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(gradleTestKit())
}

tasks.test {
    useJUnitPlatform()
}

kover {
    reports {
        verify {
            rule {
                minBound(100)
                minBound(100, CoverageUnit.BRANCH)
            }
        }
    }
}
