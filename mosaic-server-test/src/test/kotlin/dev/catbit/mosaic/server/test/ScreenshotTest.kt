package dev.catbit.mosaic.server.test

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.test.hasTestTag
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import java.awt.image.BufferedImage
import java.io.File
import java.nio.file.Files
import javax.imageio.ImageIO
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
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
    fun `the screen capture has the phone's pixel size`() = mosaicTest(server(), device = DeviceProfile.phone()) {
        start()
        val capture = capture()
        assertEquals(device.widthPx, capture.width)
        assertEquals(device.heightPx, capture.height)
    }

    @Test
    fun `a tile capture has the tile's bounds`() = mosaicTest(server()) {
        start()
        val bounds = ui.onNode(hasTestTag("save"), useUnmergedTree = true).fetchSemanticsNode().size
        val capture = tile("save").capture()
        assertEquals(bounds.width, capture.width)
        assertEquals(bounds.height, capture.height)
    }

    @Test
    fun `a recorded capture matches itself on the next run`() = mosaicTest(server()) {
        start()
        assertScreenMatchesGolden("home", config = record)
        assertTrue(goldenFile("home").isFile)
        assertScreenMatchesGolden("home", config = compare)
        tile("save").assertMatchesGolden("save_button", config = record)
        tile("save").assertMatchesGolden("save_button", config = compare)
    }

    @Test
    fun `record mode creates a missing golden and passes`() {
        assertFalse(goldenFile("new").exists())
        image().assertMatchesGolden("new", config = record)
        assertTrue(goldenFile("new").isFile)
    }

    @Test
    fun `an identical capture matches`() {
        image().assertMatchesGolden("same", config = record)
        image().assertMatchesGolden("same", tolerance = GoldenTolerance.Exact, config = compare)
    }

    @Test
    fun `a capture that differs within the tolerance matches`() {
        image().assertMatchesGolden("tolerant", config = record)
        image { it.setRGB(0, 0, 0xFF000000.toInt()) }
            .assertMatchesGolden("tolerant", tolerance = GoldenTolerance(maxDifferingRatio = 0.01), config = compare)
        image { it.setRGB(1, 1, 0xFFFAFAFA.toInt()) }
            .assertMatchesGolden("tolerant", tolerance = GoldenTolerance(channelThreshold = 8, maxDifferingRatio = 0.0), config = compare)
    }

    @Test
    fun `a capture beyond the tolerance fails naming the golden and the ratio and writes actual and diff`() {
        image().assertMatchesGolden("changed", config = record)
        val error = assertFailsWith<AssertionError> {
            image { for (x in 0 until 10) for (y in 0 until 10) it.setRGB(x, y, 0xFF000000.toInt()) }
                .assertMatchesGolden("changed", config = compare)
        }
        val text = error.message!!
        assertTrue("golden 'changed'" in text && "50.0000% of the pixels differ" in text, text)
        val actual = File(goldenFile("changed").parentFile, "changed.actual.png")
        val diff = File(goldenFile("changed").parentFile, "changed.diff.png")
        assertTrue(actual.isFile && diff.isFile, text)
        assertEquals(0xFFFF0000.toInt(), ImageIO.read(diff).getRGB(0, 0))
        image().assertMatchesGolden("changed", config = compare)
        assertFalse(actual.exists() || diff.exists())
    }

    @Test
    fun `a capture of another size fails naming both sizes`() {
        image().assertMatchesGolden("sized", config = record)
        val text = assertFailsWith<AssertionError> { image(width = 30).assertMatchesGolden("sized", config = compare) }.message!!
        assertTrue("20x10" in text && "30x10" in text, text)
    }

    @Test
    fun `a missing golden without record mode fails naming the property that records it`() {
        val text = assertFailsWith<AssertionError> { image().assertMatchesGolden("absent", config = compare) }.message!!
        assertTrue("No golden 'absent'" in text && "MOSAIC_RECORD=true" in text && "mosaic.record=true" in text, text)
    }

    @Test
    fun `goldens are kept per operating system`() {
        val folder = goldenFile("x").parentFile.name
        assertTrue(folder in setOf("macos", "linux", "windows"), folder)
    }
}
