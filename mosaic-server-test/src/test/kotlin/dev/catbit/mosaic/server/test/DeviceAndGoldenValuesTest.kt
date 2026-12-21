package dev.catbit.mosaic.server.test

import androidx.compose.ui.graphics.toComposeImageBitmap
import java.awt.image.BufferedImage
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DeviceAndGoldenValuesTest {

    private val phone = DeviceProfile.phone()

    private fun refusal(block: () -> Unit) = assertFailsWith<IllegalArgumentException> { block() }.message

    @Test
    fun `a device refuses a size, density or font scale that is not positive and an unknown time zone`() {
        assertEquals("The screen size must be positive", refusal { phone.copy(widthDp = 0) })
        assertEquals("The screen size must be positive", refusal { phone.copy(heightDp = -1) })
        assertEquals("density must be positive", refusal { phone.copy(density = 0f) })
        assertEquals("fontScale must be positive", refusal { phone.copy(fontScale = 0f) })
        assertEquals("Unknown time zone id: Mars/Olympus", refusal { phone.copy(timezone = "Mars/Olympus") })
        assertEquals("America/Sao_Paulo", phone.copy(timezone = "America/Sao_Paulo").timezone)
    }

    @Test
    fun `the width class follows the window size class lower bounds`() {
        mapOf(
            599 to DeviceProfile.WidthClass.COMPACT,
            600 to DeviceProfile.WidthClass.MEDIUM,
            839 to DeviceProfile.WidthClass.MEDIUM,
            840 to DeviceProfile.WidthClass.EXPANDED,
            1199 to DeviceProfile.WidthClass.EXPANDED,
            1200 to DeviceProfile.WidthClass.LARGE,
            1599 to DeviceProfile.WidthClass.LARGE,
            1600 to DeviceProfile.WidthClass.EXTRA_LARGE
        ).forEach { (width, expected) -> assertEquals(expected, phone.copy(widthDp = width).widthClass, "$width dp") }
    }

    @Test
    fun `the height class follows the window size class lower bounds`() {
        mapOf(
            479 to DeviceProfile.HeightClass.COMPACT,
            480 to DeviceProfile.HeightClass.MEDIUM,
            899 to DeviceProfile.HeightClass.MEDIUM,
            900 to DeviceProfile.HeightClass.EXPANDED
        ).forEach { (height, expected) -> assertEquals(expected, phone.copy(heightDp = height).heightClass, "$height dp") }
    }

    @Test
    fun `a square window is portrait and pixels round the dp times the density`() {
        val square = phone.copy(widthDp = 500, heightDp = 500, density = 1.5f)

        assertEquals(DeviceProfile.Orientation.PORTRAIT, square.orientation)
        assertEquals(750 to 750, square.widthPx to square.heightPx)
        assertEquals(DeviceProfile.Insets(), DeviceProfile.Insets.None)
    }

    @Test
    fun `the presets have the values their documentation gives`() {
        assertEquals(
            DeviceProfile(
                widthDp = 412, heightDp = 915, density = 2f, fontScale = 1f, darkMode = false, locale = "en-US",
                platformName = "Android", deviceName = "Mosaic test phone", appVersion = null,
                insets = DeviceProfile.Insets(top = 24, bottom = 48), osVersion = null, timezone = null, extraInfo = null
            ),
            DeviceProfile.phone()
        )
        assertEquals(
            DeviceProfile(
                widthDp = 1280, heightDp = 800, density = 2f,
                platformName = "Android", deviceName = "Mosaic test tablet", insets = DeviceProfile.Insets(top = 24, bottom = 48)
            ),
            DeviceProfile.tablet()
        )
        assertEquals(
            DeviceProfile(widthDp = 1440, heightDp = 900, density = 1f, platformName = "Jvm", deviceName = "Mosaic test desktop"),
            DeviceProfile.desktop()
        )
    }

    @Test
    fun `a golden tolerance refuses values out of range, and exact means no difference at all`() {
        listOf(-1, 256).forEach {
            assertEquals("channelThreshold must be between 0 and 255", refusal { GoldenTolerance(channelThreshold = it) })
        }
        listOf(-0.1, 1.1).forEach {
            assertEquals("maxDifferingRatio must be between 0.0 and 1.0", refusal { GoldenTolerance(maxDifferingRatio = it) })
        }
        assertEquals(GoldenTolerance(channelThreshold = 8, maxDifferingRatio = 0.001), GoldenTolerance())
        assertEquals(GoldenTolerance(channelThreshold = 0, maxDifferingRatio = 0.0), GoldenTolerance.Exact)
    }

    private fun <T> withProperty(name: String, value: String?, block: () -> T): T {
        val previous = System.getProperty(name)
        if (value == null) System.clearProperty(name) else System.setProperty(name, value)
        return try {
            block()
        } finally {
            if (previous == null) System.clearProperty(name) else System.setProperty(name, previous)
        }
    }

    @Test
    fun `the record system property turns record mode on only when it is true`() {
        assertTrue(withProperty(GoldenConfig.RECORD_PROPERTY, "true") { GoldenConfig().record })
        assertFalse(withProperty(GoldenConfig.RECORD_PROPERTY, "false") { GoldenConfig().record })
        assertFalse(withProperty(GoldenConfig.RECORD_PROPERTY, null) { GoldenConfig().record })
        assertEquals(File("src/test/resources/mosaic-goldens"), GoldenConfig().directory)
    }

    @Test
    fun `goldens are kept in a folder named after the operating system`() {
        val directory = Files.createTempDirectory("goldens").toFile()
        val config = GoldenConfig(directory = directory, record = false)

        mapOf("Mac OS X" to "macos", "Windows 11" to "windows", "Linux" to "linux", "FreeBSD" to "linux").forEach { (os, folder) ->
            assertEquals(File(directory, "$folder/x.png"), withProperty("os.name", os) { config.golden("x") }, os)
        }
    }

    @Test
    fun `a capture with the default settings is compared against the module goldens`() {
        val image = BufferedImage(4, 4, BufferedImage.TYPE_INT_ARGB).toComposeImageBitmap()
        val name = "absent-by-default-${System.nanoTime()}"
        val expected = GoldenConfig().golden(name)

        try {
            val text = assertFailsWith<AssertionError> { image.assertMatchesGolden(name) }.message!!
            assertTrue("No golden '$name' at ${expected.path}" in text, text)
        } finally {
            expected.delete()
        }
    }

    @Test
    fun `a capture with only the height changed fails naming both sizes`() {
        val directory = Files.createTempDirectory("goldens").toFile()
        val image = { height: Int -> BufferedImage(10, height, BufferedImage.TYPE_INT_ARGB).toComposeImageBitmap() }
        image(10).assertMatchesGolden("tall", config = GoldenConfig(directory, record = true))

        val text = assertFailsWith<AssertionError> {
            image(12).assertMatchesGolden("tall", config = GoldenConfig(directory, record = false))
        }.message!!

        assertTrue("Golden 'tall' is 10x10 but the capture is 10x12." in text, text)
    }
}
