import kotlinx.kover.gradle.plugin.dsl.CoverageUnit

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.vanniktech.mavenPublish)
    alias(libs.plugins.dokka)
    alias(libs.plugins.kover)
}

mavenPublishing {
    publishToMavenCentral()
    signAllPublications()

    coordinates(
        groupId = "dev.catbit",
        artifactId = "mosaic-ksp",
        version = libs.versions.mosaic.get()
    )

    pom {
        name = "Mosaic KSP"
        description = "KSP processor that generates the trigger registry of the Mosaic schemas from their @Triggers annotations."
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
    jvmToolchain(11)
}

dependencies {
    implementation(libs.ksp.api)
    implementation(libs.kotlinpoet)
    implementation(libs.kotlinpoet.ksp)

    testImplementation(libs.kotlin.test)
}

kover {
    reports {
        verify {
            rule {
                minBound(0)
                minBound(0, CoverageUnit.BRANCH)
            }
        }
    }
}
