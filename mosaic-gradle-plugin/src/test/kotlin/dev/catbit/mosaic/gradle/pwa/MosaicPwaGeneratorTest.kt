package dev.catbit.mosaic.gradle.pwa

import dev.catbit.mosaic.test.testCase
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MosaicPwaGeneratorTest {

    private fun options(themeColor: String) = PwaOptions(
        name = "App",
        shortName = "App",
        description = null,
        themeColor = themeColor,
        backgroundColor = "#FFFFFF",
        display = "standalone",
        crossOriginIsolation = true,
    )

    @Test
    fun generatingAgainReplacesThePreviousInjectionInsteadOfStackingIt() = testCase {
        val distribution = given { createTempDirectory("pwa-generator").toFile() }

        given { File(distribution, "index.html").writeText("<html><head><title>x</title></head><body></body></html>") }

        val icon = given { File(distribution.parentFile, "pwa-generator-icon.png") }

        given {
            ImageIO.write(BufferedImage(512, 512, BufferedImage.TYPE_INT_ARGB), "png", icon)
            MosaicPwaGenerator.generate(distribution, icon, options("#111111"))
        }

        val index = whenever {
            MosaicPwaGenerator.generate(distribution, icon, options("#222222"))
            File(distribution, "index.html").readText()
        }

        then {
            assertEquals(1, Regex("rel=\"manifest\"").findAll(index).count())
            assertEquals(1, Regex("register\\('sw.js'\\)").findAll(index).count())
            assertTrue(index.contains("content=\"#222222\""))
            assertFalse(index.contains("#111111"))
            assertTrue(index.contains("<title>x</title>"))
        }
    }

    private fun generated(viewport: String, edgeToEdge: Boolean): String {
        val distribution = createTempDirectory("pwa-viewport").toFile()
        File(distribution, "index.html").writeText("<html><head>$viewport</head><body></body></html>")
        val icon = File(distribution.parentFile, "pwa-viewport-icon.png")
        ImageIO.write(BufferedImage(512, 512, BufferedImage.TYPE_INT_ARGB), "png", icon)
        MosaicPwaGenerator.generate(distribution, icon, options("#111111").copy(edgeToEdge = edgeToEdge))
        return File(distribution, "index.html").readText()
    }

    @Test
    fun edgeToEdgeAddsViewportFitCoverToTheViewportMeta() = testCase {
        val index = whenever { generated("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">", edgeToEdge = true) }

        then { assertTrue(index.contains("content=\"width=device-width, initial-scale=1.0, viewport-fit=cover\"")) }
    }

    @Test
    fun edgeToEdgeReplacesAnExistingViewportFit() = testCase {
        val index = whenever { generated("<meta name='viewport' content='width=device-width, viewport-fit=auto'>", edgeToEdge = true) }

        then {
            assertTrue(index.contains("viewport-fit=cover"))
            assertFalse(index.contains("viewport-fit=auto"))
        }
    }

    @Test
    fun viewportIsLeftAloneWithoutEdgeToEdge() = testCase {
        val index = whenever { generated("<meta name=\"viewport\" content=\"width=device-width\">", edgeToEdge = false) }

        then { assertFalse(index.contains("viewport-fit")) }
    }

    @Test
    fun firstInstallActivatesAtOnceAndPrecachesAfterwards() = testCase {
        val distribution = given { createTempDirectory("pwa-worker").toFile() }
        val icon = given { File(distribution.parentFile, "pwa-worker-icon.png") }

        given {
            File(distribution, "index.html").writeText("<html><head></head><body></body></html>")
            ImageIO.write(BufferedImage(512, 512, BufferedImage.TYPE_INT_ARGB), "png", icon)
        }

        whenever { MosaicPwaGenerator.generate(distribution, icon, options("#111111")) }

        then {
            val worker = File(distribution, "sw.js").readText()
            val index = File(distribution, "index.html").readText()
            assertTrue(worker.contains("self.registration.active ? precache() : self.skipWaiting()"))
            assertTrue(worker.contains("event.data === 'mosaic-pwa-precache'"))
            assertTrue(index.contains("window.stop()"))
            assertTrue(index.contains("postMessage('mosaic-pwa-precache')"))
        }
    }

    @Test
    fun rejectsAnInvalidDisplayModeAndColor() = testCase {
        val distribution = given { createTempDirectory("pwa-generator-invalid").toFile() }

        given { File(distribution, "index.html").writeText("<html><head></head></html>") }

        val icon = given { File(distribution.parentFile, "pwa-generator-invalid-icon.png") }

        given { ImageIO.write(BufferedImage(512, 512, BufferedImage.TYPE_INT_ARGB), "png", icon) }

        val display = given {
            runCatching {
                MosaicPwaGenerator.generate(distribution, icon, options("#111111").copy(display = "tablet"))
            }.exceptionOrNull()
        }

        val color = whenever {
            runCatching {
                MosaicPwaGenerator.generate(distribution, icon, options("blue"))
            }.exceptionOrNull()
        }

        then {
            assertTrue(display?.message.orEmpty().contains("mosaicPwa.display"))
            assertTrue(color?.message.orEmpty().contains("mosaicPwa.themeColor"))
        }
    }
}
