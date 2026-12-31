package dev.catbit.mosaic.gradle.pwa

import dev.catbit.mosaic.test.testCase
import org.gradle.api.GradleException
import java.awt.Color
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MosaicPwaGeneratorEdgeCasesTest {

    private val options = PwaOptions(
        name = "App",
        shortName = "App",
        description = null,
        themeColor = "#111111",
        backgroundColor = "#FFFFFF",
        display = "standalone",
        crossOriginIsolation = true,
    )

    private fun distribution(index: String? = "<html><head></head><body></body></html>"): File {
        val directory = createTempDirectory("pwa-edge").toFile()
        index?.let { File(directory, "index.html").writeText(it) }
        return directory
    }

    private fun icon(width: Int, height: Int = width, fill: Color = Color.RED): File {
        val image = BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB).apply {
            createGraphics().apply { color = fill; fillRect(0, 0, width, height); dispose() }
        }
        return File(createTempDirectory("pwa-icon").toFile(), "icon.png").also { ImageIO.write(image, "png", it) }
    }

    private fun failure(distribution: File, icon: File, options: PwaOptions) =
        assertFailsWith<Exception> { MosaicPwaGenerator.generate(distribution, icon, options) }.message

    @Test
    fun everyDisplayModeOfTheManifestSpecIsAccepted() = testCase {
        forEachCase(listOf("standalone", "fullscreen", "minimal-ui", "browser")) { display ->
            val distribution = given { distribution() }

            whenever { MosaicPwaGenerator.generate(distribution, icon(512), options.copy(display = display)) }

            then { assertTrue(File(distribution, "manifest.webmanifest").readText().contains("\"display\": \"$display\""), display) }
        }
    }

    @Test
    fun anUnknownDisplayModeIsRefusedNamingTheAcceptedOnes() = testCase {
        val result = whenever { failure(distribution(), icon(512), options.copy(display = "tablet")) }

        then { assertEquals("mosaicPwa.display must be one of standalone, fullscreen, minimal-ui, browser, but was 'tablet'.", result) }
    }

    @Test
    fun aDistributionWithoutIndexHtmlIsRefused() = testCase {
        val distribution = whenever { distribution(index = null) }

        then {
            val error = assertFailsWith<GradleException> { MosaicPwaGenerator.generate(distribution, icon(512), options) }
            assertEquals("No index.html in ${distribution.path}; run the Wasm distribution task first.", error.message)
        }
    }

    @Test
    fun anIconThatIsNotAnImageIsRefused() = testCase {
        val notAnImage = given { File(createTempDirectory("pwa-icon").toFile(), "icon.png").apply { writeText("not a png") } }

        val result = whenever { failure(distribution(), notAnImage, options) }

        then { assertEquals("mosaicPwa.icon ${notAnImage.path} is not a readable image.", result) }
    }

    @Test
    fun anIconThatIsNotSquareOrIsSmallerThan512IsRefused() = testCase {
        val results = whenever { listOf(failure(distribution(), icon(600, 512), options), failure(distribution(), icon(256), options)) }

        then {
            assertEquals(
                listOf(
                    "mosaicPwa.icon must be a square PNG of at least 512x512, but icon.png is 600x512.",
                    "mosaicPwa.icon must be a square PNG of at least 512x512, but icon.png is 256x256."
                ),
                results
            )
        }
    }

    @Test
    fun aLargeIconIsScaledDownToEveryInstalledSize() = testCase {
        val distribution = given { distribution() }

        given { MosaicPwaGenerator.generate(distribution, icon(2048), options) }

        forEachCase(mapOf("icon-192.png" to 192, "icon-512.png" to 512, "apple-touch-icon.png" to 180, "icon-maskable-512.png" to 512)
            ) { (name, size) ->
            val image = whenever { ImageIO.read(File(distribution, "pwa/$name")) }

            then {
                assertEquals(size to size, image.width to image.height, name)
                assertEquals(Color.RED.rgb, image.getRGB(size / 2, size / 2), name)
            }
        }
    }

    @Test
    fun aThreeDigitColorIsExpandedAndPaintsTheMaskableMargin() = testCase {
        val distribution = given { distribution() }

        given { MosaicPwaGenerator.generate(distribution, icon(512), options.copy(backgroundColor = "#0f0")) }

        val maskable = whenever { ImageIO.read(File(distribution, "pwa/icon-maskable-512.png")) }

        then {
            assertEquals(Color.GREEN.rgb, maskable.getRGB(2, 2))
            assertEquals(Color.RED.rgb, maskable.getRGB(256, 256))
            assertTrue(File(distribution, "manifest.webmanifest").readText().contains("\"background_color\": \"#0f0\""))
        }
    }

    @Test
    fun aColorOfTheWrongLengthOrWithANonHexDigitIsRefused() = testCase {
        val results = whenever {
            listOf(
                failure(distribution(), icon(512), options.copy(backgroundColor = "#12345")),
                failure(distribution(), icon(512), options.copy(themeColor = "#GG0000"))
            )
        }

        then {
            assertEquals(
                listOf(
                    "mosaicPwa.backgroundColor must be '#RRGGBB' or '#RGB', but was '#12345'.",
                    "mosaicPwa.themeColor must be '#RRGGBB' or '#RGB', but was '#GG0000'."
                ),
                results
            )
        }
    }

    @Test
    fun theManifestEscapesTheNameAndCarriesTheDescriptionOnlyWhenSet() = testCase {
        val withDescription = given { distribution() }

        given {
            MosaicPwaGenerator.generate(
                withDescription,
                icon(512),
                options.copy(name = "A\"B\\C\nD\rE\tF\u0001G", shortName = "Short", description = "Hello")
            )
        }

        val withoutDescription = given { distribution() }

        whenever { MosaicPwaGenerator.generate(withoutDescription, icon(512), options) }

        then {
            assertEquals(
                """
                {
                  "name": "A\"B\\C\nD\rE\tF\u0001G",
                  "short_name": "Short",
                  "description": "Hello",
                  "start_url": "./",
                  "scope": "./",
                  "display": "standalone",
                  "background_color": "#FFFFFF",
                  "theme_color": "#111111",
                  "icons": [
                    {"src": "pwa/icon-192.png", "sizes": "192x192", "type": "image/png", "purpose": "any"},
                    {"src": "pwa/icon-512.png", "sizes": "512x512", "type": "image/png", "purpose": "any"},
                    {"src": "pwa/icon-maskable-512.png", "sizes": "512x512", "type": "image/png", "purpose": "maskable"}
                  ]
                }

                """.trimIndent(),
                File(withDescription, "manifest.webmanifest").readText()
            )
            assertFalse(File(withoutDescription, "manifest.webmanifest").readText().contains("description"))
        }
    }

    @Test
    fun theHeadInjectionEscapesHtmlInTheAttributes() = testCase {
        val distribution = given { distribution() }

        given { MosaicPwaGenerator.generate(distribution, icon(512), options.copy(shortName = "<A & \"B\">")) }

        val index = whenever { File(distribution, "index.html").readText() }

        then { assertTrue(index.contains("<meta name=\"apple-mobile-web-app-title\" content=\"&lt;A &amp; &quot;B&quot;&gt;\">")) }
    }

    @Test
    fun anIndexWithoutAHeadEndIsRefused() = testCase {
        val distribution = whenever { distribution(index = "<html><body></body></html>") }

        then {
            assertEquals(
                "${File(distribution, "index.html").path} has no </head> to add the manifest and the service worker to.",
                failure(distribution, icon(512), options)
            )
        }
    }

    @Test
    fun aMarkerWithoutItsPairIsNotTreatedAsAPreviousInjection() = testCase {
        val onlyStart = given { distribution("<html><head>${MosaicPwaGenerator.INJECTION_START}</head></html>") }

        val endBeforeStart = given {
            distribution(
                "<html><head>${MosaicPwaGenerator.INJECTION_END}${MosaicPwaGenerator.INJECTION_START}</head></html>"
            )
        }

        given {
            MosaicPwaGenerator.generate(onlyStart, icon(512), options)
            MosaicPwaGenerator.generate(endBeforeStart, icon(512), options)
        }

        val starts = whenever { { file: File -> Regex(MosaicPwaGenerator.INJECTION_START).findAll(File(file, "index.html").readText()).count() } }

        then {
            assertEquals(2, starts(onlyStart))
            assertEquals(2, starts(endBeforeStart))
        }
    }

    @Test
    fun theShellListsEveryFileButTheWorkersMapsAndFinderFilesSorted() = testCase {
        val distribution = given { distribution() }

        given {
            File(distribution, "b.js").writeText("b")
            File(distribution, "a/nested.wasm").apply { parentFile.mkdirs(); writeBytes(byteArrayOf(1)) }
            File(distribution, "a/nested.wasm.map").writeText("{}")
            File(distribution, "a/.DS_Store").writeText("x")
            File(distribution, "coi-serviceworker.js").writeText("old")
            File(distribution, "sw.js").writeText("stale")
            MosaicPwaGenerator.generate(distribution, icon(512), options.copy(crossOriginIsolation = false))
        }

        val worker = given { File(distribution, "sw.js").readText() }

        val shell = whenever { worker.substringAfter("const SHELL = ").substringBefore(";\n") }

        then {
            assertEquals(
                """
                [
                    "./",
                    "a/nested.wasm",
                    "b.js",
                    "index.html",
                    "manifest.webmanifest",
                    "pwa/apple-touch-icon.png",
                    "pwa/icon-192.png",
                    "pwa/icon-512.png",
                    "pwa/icon-maskable-512.png"
                ]
                """.trimIndent(),
                shell
            )
            assertTrue(worker.contains("const ISOLATE = false;"))
        }
    }

    @Test
    fun theCacheNameIsTheSameForTheSameShell() = testCase {
        val first = given { distribution() }
        val second = given { distribution() }
        val icon = given { icon(512) }

        given {
            MosaicPwaGenerator.generate(first, icon, options)
            MosaicPwaGenerator.generate(second, icon, options)
        }

        val cacheName = whenever { { dir: File -> Regex("CACHE_PREFIX \\+ '(\\w{12})'").find(File(dir, "sw.js").readText())!!.groupValues[1] } }

        then { assertEquals(cacheName(first), cacheName(second)) }
    }
}
