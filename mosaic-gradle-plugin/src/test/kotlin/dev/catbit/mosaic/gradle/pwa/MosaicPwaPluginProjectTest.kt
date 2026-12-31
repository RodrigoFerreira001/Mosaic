package dev.catbit.mosaic.gradle.pwa

import dev.catbit.mosaic.test.failureOf
import dev.catbit.mosaic.test.testCase
import org.gradle.api.Project
import org.gradle.testfixtures.ProjectBuilder
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MosaicPwaPluginProjectTest {

    private fun project(): Project = ProjectBuilder.builder().build().also {
        it.pluginManager.apply("dev.catbit.mosaic.pwa")
    }

    private fun Project.extension() = extensions.getByType(MosaicPwaExtension::class.java)

    private fun Project.assets() = tasks.getByName("mosaicPwaAssets") as GenerateMosaicPwaTask

    @Test
    fun theExtensionStartsOffWithItsDocumentedDefaults() = testCase {
        val project = given { project() }

        val extension = whenever { project.extension() }

        then {
            assertFalse(extension.enabled.get())
            assertEquals("standalone", extension.display.get())
            assertEquals("#FFFFFF", extension.themeColor.get())
            assertEquals("#FFFFFF", extension.backgroundColor.get())
            assertTrue(extension.crossOriginIsolation.get())
            assertFalse(extension.edgeToEdge.get())
            assertEquals(
                project.layout.buildDirectory.dir("dist/wasmJs/productionExecutable").get().asFile,
                extension.distributionDirectory.get().asFile
            )
            assertNull(extension.name.orNull)
            assertNull(extension.icon.orNull)
        }
    }

    @Test
    fun theTaskTakesEveryValueOfTheExtension() = testCase {
        val project = given { project() }

        given {
            project.extension().apply {
                enabled.set(true)
                name.set("My App")
                shortName.set("App")
                description.set("Hello")
                themeColor.set("#6750A4")
                backgroundColor.set("#000")
                display.set("fullscreen")
                icon.set(project.file("icon.png"))
                crossOriginIsolation.set(false)
                edgeToEdge.set(true)
                distributionDirectory.set(project.file("out"))
            }
        }

        val task = whenever { project.assets() }

        then {
            assertEquals("mosaic", task.group)
            assertEquals("Turns the Wasm distribution into a Progressive Web App when mosaicPwa.enabled is true.", task.description)
            assertTrue(task.pwaEnabled.get())
            assertEquals("My App", task.appName.get())
            assertEquals("App", task.shortName.get())
            assertEquals("Hello", task.appDescription.get())
            assertEquals("#6750A4", task.themeColor.get())
            assertEquals("#000", task.backgroundColor.get())
            assertEquals("fullscreen", task.display.get())
            assertEquals(project.file("icon.png"), task.icon.get().asFile)
            assertFalse(task.crossOriginIsolation.get())
            assertTrue(task.edgeToEdge.get())
            assertEquals(project.file("out"), task.distributionDirectory.get().asFile)
        }
    }

    @Test
    fun theShortNameFallsBackToTheName() = testCase {
        val project = given { project() }

        whenever { project.extension().name.set("My App") }

        then { assertEquals("My App", project.assets().shortName.get()) }
    }

    @Test
    fun theDistributionTaskRunsTheAssetsTaskAfterItAndTracksBothSwitches() = testCase {
        val project = given { project() }
        val distribution = given { project.tasks.register("wasmJsBrowserDistribution").get() }
        val unrelated = given { project.tasks.register("assemble").get() }

        whenever { project.extension().edgeToEdge.set(true) }

        then {
            assertEquals(setOf(project.assets()), distribution.finalizedBy.getDependencies(distribution))
            assertEquals(
                mapOf("mosaicPwaEnabled" to false, "mosaicPwaEdgeToEdge" to true),
                distribution.inputs.properties
            )
            assertTrue(unrelated.finalizedBy.getDependencies(unrelated).isEmpty())
        }
    }

    @Test
    fun runningTheTaskWritesThePwaIntoTheDistribution() = testCase {
        val project = given { project() }
        val out = given { project.file("out").apply { mkdirs() } }

        given {
            File(out, "index.html").writeText("<html><head></head><body></body></html>")
            ImageIO.write(BufferedImage(512, 512, BufferedImage.TYPE_INT_ARGB), "png", project.file("icon.png"))
            project.extension().apply {
                enabled.set(true)
                name.set("My App")
                icon.set(project.file("icon.png"))
                distributionDirectory.set(out)
            }
        }

        val manifest = whenever {
            project.assets().generate()
            File(out, "manifest.webmanifest").readText()
        }

        then {
            assertTrue(manifest.contains("\"name\": \"My App\""))
            assertTrue(manifest.contains("\"short_name\": \"My App\""))
            assertFalse(manifest.contains("description"))
            assertTrue(File(out, "sw.js").readText().contains("const ISOLATE = true;"))
        }
    }

    @Test
    fun runningTheTaskWithoutANameFailsNamingTheProperty() = testCase {
        val project = given { project().also { it.extension().enabled.set(true) } }

        val failure = whenever { failureOf { project.assets().generate() } }

        then { assertEquals("mosaicPwa.name is required when mosaicPwa.enabled is true.", failure?.message) }
    }

    @Test
    fun runningTheTaskWithoutAnIconFailsNamingTheProperty() = testCase {
        val project = given {
            project().also {
                it.extension().enabled.set(true)
                it.extension().name.set("My App")
            }
        }

        val failure = whenever { failureOf { project.assets().generate() } }

        then { assertEquals("mosaicPwa.icon is required when mosaicPwa.enabled is true.", failure?.message) }
    }
}
