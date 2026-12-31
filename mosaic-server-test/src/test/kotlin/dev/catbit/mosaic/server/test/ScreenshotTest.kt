package dev.catbit.mosaic.server.test

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.test.hasTestTag
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.test.failureOf
import dev.catbit.mosaic.test.testCase
import java.awt.image.BufferedImage
import java.io.File
import java.nio.file.Files
import javax.imageio.ImageIO
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ScreenshotTest {

    private val directory = Files.createTempDirectory("mosaic-goldens-").toFile()
    private val compare = GoldenConfig(directory = directory, record = false)
    private val record = GoldenConfig(directory = directory, record = true)

    @AfterTest
    fun cleanUp() {
        directory.deleteRecursively()
    }

    private fun server() = lambdaServer {
        graph { graphOf("home") }
        screen("home") {
            screenOf("home") {
                SimpleText(id = "title", text = "Hello")
                Button(id = "save", text = "Save")
            }
        }
    }

    private fun image(width: Int = 20, height: Int = 10, paint: (BufferedImage) -> Unit = {}): ImageBitmap =
        BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB).also { image ->
            for (y in 0 until height) for (x in 0 until width) image.setRGB(x, y, 0xFFFFFFFF.toInt())
            paint(image)
        }.toComposeImageBitmap()

    private fun goldenFile(name: String) = record.golden(name)

    @Test
    fun `the screen capture has the phone's pixel size`() = mosaicTestCase(server(), device = DeviceProfile.phone()) {
        given { start() }

        val capture = whenever { capture() }

        then {
            assertEquals(device.widthPx, capture.width)
            assertEquals(device.heightPx, capture.height)
        }
    }

    @Test
    fun `a tile capture has the tile's bounds`() = mosaicTestCase(server()) {
        given { start() }

        val bounds = given { ui.onNode(hasTestTag("save"), useUnmergedTree = true).fetchSemanticsNode().size }

        val capture = whenever { tile("save").capture() }

        then {
            assertEquals(bounds.width, capture.width)
            assertEquals(bounds.height, capture.height)
        }
    }

    @Test
    fun `a recorded capture matches itself on the next run`() = mosaicTestCase(server()) {
        given {
            start()
            assertScreenMatchesGolden("home", config = record)
            tile("save").assertMatchesGolden("save_button", config = record)
        }

        val failures = whenever {
            listOf(
                failureOf { assertScreenMatchesGolden("home", config = compare) },
                failureOf { tile("save").assertMatchesGolden("save_button", config = compare) }
            )
        }

        then {
            assertEquals(listOf(null, null), failures)
            assertTrue(goldenFile("home").isFile)
        }
    }

    @Test
    fun `record mode creates a missing golden and passes`() = testCase {
        given { assertFalse(goldenFile("new").exists()) }

        whenever { image().assertMatchesGolden("new", config = record) }

        then { assertTrue(goldenFile("new").isFile) }
    }

    @Test
    fun `an identical capture matches`() = testCase {
        given { image().assertMatchesGolden("same", config = record) }

        val failure = whenever { failureOf { image().assertMatchesGolden("same", tolerance = GoldenTolerance.Exact, config = compare) } }

        then { assertNull(failure) }
    }

    @Test
    fun `a capture that differs within the tolerance matches`() = testCase {
        given { image().assertMatchesGolden("tolerant", config = record) }

        val captures = given {
            listOf(
                image { it.setRGB(0, 0, 0xFF000000.toInt()) } to GoldenTolerance(maxDifferingRatio = 0.01),
                image { it.setRGB(1, 1, 0xFFFAFAFA.toInt()) } to GoldenTolerance(channelThreshold = 8, maxDifferingRatio = 0.0)
            )
        }

        forEachCase(captures) { (capture, tolerance) ->
            val failure = whenever { failureOf { capture.assertMatchesGolden("tolerant", tolerance = tolerance, config = compare) } }

            then { assertNull(failure) }
        }
    }

    private fun leftHalfBlack() = image { for (x in 0 until 10) for (y in 0 until 10) it.setRGB(x, y, 0xFF000000.toInt()) }

    private fun besideTheGolden(name: String, kind: String) = File(goldenFile(name).parentFile, "$name.$kind.png")

    @Test
    fun `a capture beyond the tolerance fails naming the golden and the ratio and writes actual and diff`() = testCase {
        given { image().assertMatchesGolden("changed", config = record) }

        val failure = whenever { failureOf { leftHalfBlack().assertMatchesGolden("changed", config = compare) } }

        then {
            val text = assertIs<AssertionError>(failure).message.orEmpty()
            assertTrue("golden 'changed'" in text && "50.0000% of the pixels differ" in text, text)
            assertTrue(besideTheGolden("changed", "actual").isFile, text)
            assertEquals(0xFFFF0000.toInt(), ImageIO.read(besideTheGolden("changed", "diff")).getRGB(0, 0))
        }
    }

    @Test
    fun `a capture that matches again removes the actual and the diff of the failure`() = testCase {
        given {
            image().assertMatchesGolden("changed", config = record)
            failureOf { leftHalfBlack().assertMatchesGolden("changed", config = compare) }
            assertTrue(besideTheGolden("changed", "actual").exists() && besideTheGolden("changed", "diff").exists())
        }

        whenever { image().assertMatchesGolden("changed", config = compare) }

        then { assertFalse(besideTheGolden("changed", "actual").exists() || besideTheGolden("changed", "diff").exists()) }
    }

    @Test
    fun `a capture of another size fails naming both sizes`() = testCase {
        given { image().assertMatchesGolden("sized", config = record) }

        val failure = whenever { failureOf { image(width = 30).assertMatchesGolden("sized", config = compare) } }

        then {
            val text = assertIs<AssertionError>(failure).message.orEmpty()
            assertTrue("20x10" in text && "30x10" in text, text)
        }
    }

    @Test
    fun `a missing golden without record mode fails naming the property that records it`() = testCase {
        val failure = whenever { failureOf { image().assertMatchesGolden("absent", config = compare) } }

        then {
            val text = assertIs<AssertionError>(failure).message.orEmpty()
            assertTrue("No golden 'absent'" in text && "MOSAIC_RECORD=true" in text && "mosaic.record=true" in text, text)
        }
    }

    @Test
    fun `goldens are kept per operating system`() = testCase {
        val folder = whenever { goldenFile("x").parentFile.name }

        then { assertTrue(folder in setOf("macos", "linux", "windows"), folder) }
    }
}
