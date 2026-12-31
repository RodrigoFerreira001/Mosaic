package dev.catbit.mosaic.gradle.pwa

import dev.catbit.mosaic.test.testCase
import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import java.awt.Color
import java.awt.image.BufferedImage
import java.io.File
import kotlin.io.path.createTempDirectory
import javax.imageio.ImageIO
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MosaicPwaPluginTest {

    private val originalIndex = """
        <!DOCTYPE html>
        <html>
        <head>
            <title>App</title>
        </head>
        <body>
            <script>
                navigator.serviceWorker.register('coi-serviceworker.js');
            </script>
            <script type="application/javascript" src="webApp.js"></script>
        </body>
        </html>
    """.trimIndent()

    private fun temp(prefix: String): File = createTempDirectory(prefix).toFile()

    private fun project(root: File, extension: String): File {
        File(root, "settings.gradle.kts").writeText("rootProject.name = \"pwa-test\"")
        File(root, "build.gradle.kts").writeText(
            """
            plugins { id("dev.catbit.mosaic.pwa") }

            tasks.register("wasmJsBrowserDistribution") {
                val out = layout.buildDirectory.dir("dist/wasmJs/productionExecutable")
                doLast {
                    val dir = out.get().asFile
                    dir.mkdirs()
                    File(dir, "index.html").writeText(${"\"\"\""}${originalIndex.replace("$", "\\$")}${"\"\"\""})
                    File(dir, "webApp.js").writeText("console.log('app')")
                    File(dir, "app.wasm").writeBytes(byteArrayOf(0, 1, 2))
                    File(dir, "app.wasm.map").writeText("{}")
                    File(dir, "coi-serviceworker.js").writeText("old")
                }
            }

            $extension
            """.trimIndent()
        )
        val icon = BufferedImage(1024, 1024, BufferedImage.TYPE_INT_ARGB).apply {
            createGraphics().apply { color = Color.RED; fillRect(0, 0, 1024, 1024); dispose() }
        }
        File(root, "icon.png").also { ImageIO.write(icon, "png", it) }
        return root
    }

    private fun run(root: File, vararg args: String) = GradleRunner.create()
        .withProjectDir(root)
        .withPluginClasspath()
        .withArguments(*args, "--stacktrace")

    private fun dist(root: File) = File(root, "build/dist/wasmJs/productionExecutable")

    @Test
    fun leavesTheDistributionUntouchedWhenDisabled() = testCase {
        val root = given { project(temp("pwa-off"), "mosaicPwa { name = \"App\"; icon = file(\"icon.png\") }") }

        val result = whenever { run(root, "wasmJsBrowserDistribution").build() }

        then {
            assertEquals(TaskOutcome.SKIPPED, result.task(":mosaicPwaAssets")?.outcome)
            assertEquals(originalIndex, File(dist(root), "index.html").readText())
            assertFalse(File(dist(root), "manifest.webmanifest").exists())
            assertFalse(File(dist(root), "sw.js").exists())
        }
    }

    @Test
    fun turnsTheDistributionIntoAPwaWhenEnabled() = testCase {
        val root = given {
            project(
                temp("pwa-on"),
                """
                mosaicPwa {
                    enabled = true
                    name = "My \"App\""
                    shortName = "App"
                    description = "Hello"
                    themeColor = "#6750A4"
                    backgroundColor = "#fff"
                    icon = file("icon.png")
                }
                """.trimIndent()
            )
        }

        val result = whenever { run(root, "wasmJsBrowserDistribution").build() }

        then {
            val dist = dist(root)

            assertEquals(TaskOutcome.SUCCESS, result.task(":mosaicPwaAssets")?.outcome)

            val manifest = File(dist, "manifest.webmanifest").readText()
            assertTrue(manifest.contains("\"name\": \"My \\\"App\\\"\""))
            assertTrue(manifest.contains("\"short_name\": \"App\""))
            assertTrue(manifest.contains("\"start_url\": \"./\""))
            assertTrue(manifest.contains("\"theme_color\": \"#6750A4\""))
            assertTrue(manifest.contains("\"purpose\": \"maskable\""))

            listOf("icon-192.png" to 192, "icon-512.png" to 512, "icon-maskable-512.png" to 512, "apple-touch-icon.png" to 180)
                .forEach { (name, size) ->
                    val image = ImageIO.read(File(dist, "pwa/$name"))
                    assertEquals(size, image.width, name)
                    assertEquals(size, image.height, name)
                }

            val maskable = ImageIO.read(File(dist, "pwa/icon-maskable-512.png"))
            assertEquals(Color.WHITE.rgb, maskable.getRGB(2, 2))
            assertEquals(Color.RED.rgb, maskable.getRGB(256, 256))

            val index = File(dist, "index.html").readText()
            assertTrue(index.contains("<link rel=\"manifest\" href=\"manifest.webmanifest\""))
            assertTrue(index.contains("register('sw.js')"))
            assertFalse(index.contains("coi-serviceworker.js"))
            assertTrue(index.contains("webApp.js"))

            val worker = File(dist, "sw.js").readText()
            assertTrue(worker.contains("\"index.html\""))
            assertTrue(worker.contains("\"webApp.js\""))
            assertTrue(worker.contains("\"app.wasm\""))
            assertTrue(worker.contains("\"manifest.webmanifest\""))
            assertTrue(worker.contains("\"pwa/icon-192.png\""))
            assertFalse(worker.contains("app.wasm.map"))
            assertFalse(worker.contains("coi-serviceworker.js"))
            assertTrue(worker.contains("const ISOLATE = true;"))
        }
    }


    @Test
    fun cacheVersionChangesWithTheContentOfTheShell() = testCase {
        val root = given {
            project(
                temp("pwa-hash"),
                "mosaicPwa { enabled = true; name = \"App\"; icon = file(\"icon.png\") }"
            )
        }

        given { run(root, "wasmJsBrowserDistribution").build() }

        val first = given { Regex("mosaic-pwa-' \\+ '(\\w+)'|CACHE_PREFIX \\+ '(\\w+)'").find(File(dist(root), "sw.js").readText())!!.value }

        given {
            File(root, "build.gradle.kts").writeText(
                File(root, "build.gradle.kts").readText().replace("console.log('app')", "console.log('changed')")
            )
        }

        val second = whenever {
            run(root, "wasmJsBrowserDistribution").build()
            Regex("mosaic-pwa-' \\+ '(\\w+)'|CACHE_PREFIX \\+ '(\\w+)'").find(File(dist(root), "sw.js").readText())!!.value
        }

        then { assertTrue(first != second) }
    }

    @Test
    fun canLeaveCrossOriginIsolationToTheHost() = testCase {
        val root = given {
            project(
                temp("pwa-no-coi"),
                "mosaicPwa { enabled = true; name = \"App\"; icon = file(\"icon.png\"); crossOriginIsolation = false }"
            )
        }

        whenever { run(root, "wasmJsBrowserDistribution").build() }

        then { assertTrue(File(dist(root), "sw.js").readText().contains("const ISOLATE = false;")) }
    }

    @Test
    fun failsClearlyWhenTheIconIsMissing() = testCase {
        val root = given { project(temp("pwa-no-icon"), "mosaicPwa { enabled = true; name = \"App\" }") }

        val result = whenever { run(root, "wasmJsBrowserDistribution").buildAndFail() }

        then { assertTrue(result.output.contains("mosaicPwa.icon is required"), result.output) }
    }

    @Test
    fun failsClearlyWhenTheIconIsTooSmall() = testCase {
        val root = given { project(temp("pwa-small"), "mosaicPwa { enabled = true; name = \"App\"; icon = file(\"icon.png\") }") }

        given { ImageIO.write(BufferedImage(100, 100, BufferedImage.TYPE_INT_ARGB), "png", File(root, "icon.png")) }

        val result = whenever { run(root, "wasmJsBrowserDistribution").buildAndFail() }

        then { assertTrue(result.output.contains("at least 512x512"), result.output) }
    }
}
