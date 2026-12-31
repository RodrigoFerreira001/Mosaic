package dev.catbit.mosaic.server.test

import androidx.compose.ui.graphics.toComposeImageBitmap
import dev.catbit.mosaic.test.failureOf
import dev.catbit.mosaic.test.testCase
import java.awt.image.BufferedImage
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertTrue

class DeviceAndGoldenValuesTest {

    private val phone = DeviceProfile.phone()

    private fun refusal(block: () -> Unit) = assertFailsWith<IllegalArgumentException> { block() }.message

    @Test
    fun `a device refuses a size, density or font scale that is not positive and an unknown time zone`() = testCase {
        val results = whenever {
            listOf(
                refusal { phone.copy(widthDp = 0) },
                refusal { phone.copy(heightDp = -1) },
                refusal { phone.copy(density = 0f) },
                refusal { phone.copy(fontScale = 0f) },
                refusal { phone.copy(timezone = "Mars/Olympus") },
                phone.copy(timezone = "America/Sao_Paulo").timezone
            )
        }

        then {
            assertEquals(
                listOf(
                    "The screen size must be positive",
                    "The screen size must be positive",
                    "density must be positive",
                    "fontScale must be positive",
                    "Unknown time zone id: Mars/Olympus",
                    "America/Sao_Paulo"
                ),
                results
            )
        }
    }

    @Test
    fun `the width class follows the window size class lower bounds`() = testCase {
        forEachCase(mapOf(
            599 to DeviceProfile.WidthClass.COMPACT,
            600 to DeviceProfile.WidthClass.MEDIUM,
            839 to DeviceProfile.WidthClass.MEDIUM,
            840 to DeviceProfile.WidthClass.EXPANDED,
            1199 to DeviceProfile.WidthClass.EXPANDED,
            1200 to DeviceProfile.WidthClass.LARGE,
            1599 to DeviceProfile.WidthClass.LARGE,
            1600 to DeviceProfile.WidthClass.EXTRA_LARGE
        )) { (width, expected) ->
            val result = whenever { phone.copy(widthDp = width).widthClass }

            then { assertEquals(expected, result, "$width dp") }
        }
    }

    @Test
    fun `the height class follows the window size class lower bounds`() = testCase {
        forEachCase(mapOf(
            479 to DeviceProfile.HeightClass.COMPACT,
            480 to DeviceProfile.HeightClass.MEDIUM,
            899 to DeviceProfile.HeightClass.MEDIUM,
            900 to DeviceProfile.HeightClass.EXPANDED
        )) { (height, expected) ->
            val result = whenever { phone.copy(heightDp = height).heightClass }

            then { assertEquals(expected, result, "$height dp") }
        }
    }

    @Test
    fun `a square window is portrait and pixels round the dp times the density`() = testCase {
        val square = whenever { phone.copy(widthDp = 500, heightDp = 500, density = 1.5f) }

        then {
            assertEquals(DeviceProfile.Orientation.PORTRAIT, square.orientation)
            assertEquals(750 to 750, square.widthPx to square.heightPx)
            assertEquals(DeviceProfile.Insets(), DeviceProfile.Insets.None)
        }
    }

    @Test
    fun `the presets have the values their documentation gives`() = testCase {
        val presets = whenever { listOf(DeviceProfile.phone(), DeviceProfile.tablet(), DeviceProfile.desktop()) }

        then {
            assertEquals(
                listOf(
                    DeviceProfile(
                        widthDp = 412, heightDp = 915, density = 2f, fontScale = 1f, darkMode = false, locale = "en-US",
                        platformName = "Android", deviceName = "Mosaic test phone", appVersion = null,
                        insets = DeviceProfile.Insets(top = 24, bottom = 48), osVersion = null, timezone = null, extraInfo = null
                    ),
                    DeviceProfile(
                        widthDp = 1280, heightDp = 800, density = 2f,
                        platformName = "Android", deviceName = "Mosaic test tablet", insets = DeviceProfile.Insets(top = 24, bottom = 48)
                    ),
                    DeviceProfile(widthDp = 1440, heightDp = 900, density = 1f, platformName = "Jvm", deviceName = "Mosaic test desktop")
                ),
                presets
            )
        }
    }

    @Test
    fun `a golden tolerance refuses values out of range`() = testCase {
        val refusals = whenever {
            listOf(-1, 256).map { refusal { GoldenTolerance(channelThreshold = it) } } +
                listOf(-0.1, 1.1).map { refusal { GoldenTolerance(maxDifferingRatio = it) } }
        }

        then {
            assertEquals(
                List(2) { "channelThreshold must be between 0 and 255" } + List(2) { "maxDifferingRatio must be between 0.0 and 1.0" },
                refusals
            )
        }
    }

    @Test
    fun `a golden tolerance allows a small difference by default, and exact allows none`() = testCase {
        val tolerances = whenever { listOf(GoldenTolerance(), GoldenTolerance.Exact) }

        then {
            assertEquals(
                listOf(GoldenTolerance(channelThreshold = 8, maxDifferingRatio = 0.001), GoldenTolerance(channelThreshold = 0, maxDifferingRatio = 0.0)),
                tolerances
            )
        }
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
    fun `the record system property turns record mode on only when it is true`() = testCase {
        forEachCase(mapOf("true" to true, "false" to false, null to false)) { (value, records) ->
            val config = whenever { withProperty(GoldenConfig.RECORD_PROPERTY, value) { GoldenConfig() } }

            then { assertEquals(records, config.record) }
        }
    }

    @Test
    fun `goldens are kept with the test resources by default`() = testCase {
        val config = whenever { GoldenConfig() }

        then { assertEquals(File("src/test/resources/mosaic-goldens"), config.directory) }
    }

    @Test
    fun `goldens are kept in a folder named after the operating system`() = testCase {
        val directory = given { Files.createTempDirectory("goldens").toFile() }

        val config = given { GoldenConfig(directory = directory, record = false) }

        forEachCase(mapOf("Mac OS X" to "macos", "Windows 11" to "windows", "Linux" to "linux", "FreeBSD" to "linux")) { (os, folder) ->
            val result = whenever { withProperty("os.name", os) { config.golden("x") } }

            then { assertEquals(File(directory, "$folder/x.png"), result, os) }
        }
    }

    @Test
    fun `a capture with the default settings is compared against the module goldens`() = testCase {
        val image = given { BufferedImage(4, 4, BufferedImage.TYPE_INT_ARGB).toComposeImageBitmap() }
        val name = given { "absent-by-default-${System.nanoTime()}" }
        val expected = given { GoldenConfig().golden(name) }

        val failure = whenever {
            try {
                failureOf { image.assertMatchesGolden(name) }
            } finally {
                expected.delete()
            }
        }

        then { assertTrue("No golden '$name' at ${expected.path}" in assertIs<AssertionError>(failure).message.orEmpty(), failure.message) }
    }

    @Test
    fun `a capture with only the height changed fails naming both sizes`() = testCase {
        val directory = given { Files.createTempDirectory("goldens").toFile() }

        val image = given { { height: Int -> BufferedImage(10, height, BufferedImage.TYPE_INT_ARGB).toComposeImageBitmap() } }

        given { image(10).assertMatchesGolden("tall", config = GoldenConfig(directory, record = true)) }

        val failure = whenever { failureOf { image(12).assertMatchesGolden("tall", config = GoldenConfig(directory, record = false)) } }

        then {
            val text = assertIs<AssertionError>(failure).message!!
            assertTrue("Golden 'tall' is 10x10 but the capture is 10x12." in text, text)
        }
    }
}
