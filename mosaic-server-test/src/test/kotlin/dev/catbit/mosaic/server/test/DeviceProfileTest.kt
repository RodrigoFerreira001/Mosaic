package dev.catbit.mosaic.server.test

import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasTestTag
import dev.catbit.mosaic.server.builder.tile.builders.grouping.AdaptiveVisibility
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.widthVisibleFromCompact
import dev.catbit.mosaic.server.builder.tile.builders.grouping.widthVisibleUntilCompact
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TextField
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class DeviceProfileTest {

    private fun server() = lambdaServer {
        graph { graphOf("home") }
        screen("home") {
            screenOf("home") {
                SimpleText(id = "title", text = "Hello")
                AdaptiveVisibility(id = "compact_branch", widthVisibility = widthVisibleUntilCompact()) {
                    SimpleText(id = "phone_layout", text = "Phone layout")
                }
                AdaptiveVisibility(id = "wide_branch", widthVisibility = widthVisibleFromCompact()) {
                    SimpleText(id = "wide_layout", text = "Wide layout")
                }
                TextField(id = "name", label = "Name")
            }
        }
    }

    private fun MosaicTestSession.backgroundLuminance(): Double {
        val image = ui.onNode(hasTestTag(DEVICE_TAG), useUnmergedTree = true).captureToImage().toPixelMap()
        val color = image[image.width - 2, image.height - 2]
        return 0.2126 * color.red + 0.7152 * color.green + 0.0722 * color.blue
    }

    private fun MosaicTestSession.titleHeight() =
        ui.onNode(hasTestTag("title"), useUnmergedTree = true).fetchSemanticsNode().size.height

    @Test
    fun `the window size class selects the adaptive branch on a phone`() = mosaicTestCase(server(), device = DeviceProfile.phone()) {
        whenever { start() }

        then {
            tile("phone_layout").assertVisible()
            tile("wide_layout").assertDoesNotExist()
        }
    }

    @Test
    fun `the window size class selects the adaptive branch on a tablet`() = mosaicTestCase(server(), device = DeviceProfile.tablet()) {
        whenever { start() }

        then {
            tile("wide_layout").assertVisible()
            tile("phone_layout").assertDoesNotExist()
        }
    }

    @Test
    fun `dark mode resolves the theme to the dark scheme`() = testCase {
        var light = 0.0

        var dark = 0.0

        whenever {
            mosaicTest(server()) { start(); light = backgroundLuminance() }
            mosaicTest(server(), device = DeviceProfile.phone().copy(darkMode = true)) { start(); dark = backgroundLuminance() }
        }

        then {
            assertTrue(light > 0.8, "light background luminance $light")
            assertTrue(dark < 0.2, "dark background luminance $dark")
        }
    }

    @Test
    fun `a font scale of 2 lays text out at twice its size`() = mosaicTestCase(server()) {
        given { start() }

        val normal = given { titleHeight() }

        given {
            device = device.copy(fontScale = 2f)
            waitForIdle()
        }

        val ratio = whenever { titleHeight().toDouble() / normal }

        then { assertTrue(ratio in 1.8..2.2, "text height went from $normal to ${titleHeight()} px") }
    }

    @Test
    fun `the headers carry the profile's platform, version, locale, screen and dark mode`() = mosaicTestCase(
        server(),
        device = DeviceProfile.phone().copy(platformName = "iOS", appVersion = "3.1.0", locale = "pt-BR", darkMode = true)
    ) {
        whenever { start() }

        then {
            assertTrue(requests.all.isNotEmpty())
            requests.all.forEach { request ->
                request.assertHeader("x-mosaic-platform-name", "iOS")
                request.assertHeader("x-mosaic-app-version", "3.1.0")
                request.assertHeader("x-mosaic-locale", "pt-BR")
                request.assertHeader("x-mosaic-dark-mode", "true")
                request.assertHeader("x-mosaic-screen-size", "${device.widthPx}x${device.heightPx}")
                request.assertHeader("x-mosaic-screen-density", device.density.toDouble().toString())
            }
        }
    }

    @Test
    fun `overriding one field of a preset keeps the others`() = testCase {
        val phone = given { DeviceProfile.phone() }

        val dark = whenever { phone.copy(darkMode = true) }

        then {
            assertEquals(phone.copy(darkMode = false), dark.copy(darkMode = false))
            assertEquals(DeviceProfile.WidthClass.COMPACT, phone.widthClass)
            assertTrue(DeviceProfile.tablet().widthDp > 840)
            assertEquals("Jvm", DeviceProfile.desktop().platformName)
        }
    }

    @Test
    fun `rotating keeps typed text and lays out for the new width`() = mosaicTestCase(server()) {
        given {
            start()
            tile("name").type("Ada")
            tile("phone_layout").assertVisible()
        }

        whenever {
            rotate()
            waitForIdle()
        }

        then {
            assertEquals(DeviceProfile.Orientation.LANDSCAPE, device.orientation)
            tile("name").assertText("Ada")
            tile("wide_layout").assertVisible()
            tile("phone_layout").assertDoesNotExist()
        }
    }

    @Test
    fun `rotating back returns to the first layout with the typed text`() = mosaicTestCase(server()) {
        given {
            start()
            tile("name").type("Ada")
            rotate()
            waitForIdle()
        }

        whenever {
            rotate()
            waitForIdle()
        }

        then {
            tile("name").assertText("Ada")
            tile("phone_layout").assertVisible()
        }
    }

    @Test
    fun `a device larger than the one the session started with still fits the window`() = mosaicTestCase(server()) {
        given {
            start()
            tile("name").type("Ada")
        }

        whenever {
            device = DeviceProfile.tablet()
            waitForIdle()
        }

        then {
            tile("title").assertVisible()
            tile("wide_layout").assertVisible()
            tile("name").assertVisible().assertText("Ada")
            val screen = capture()
            assertEquals(device.widthPx to device.heightPx, screen.width to screen.height)
        }
    }

    @Test
    fun `a device can shrink back after having grown`() = mosaicTestCase(server()) {
        given {
            start()
            device = DeviceProfile.tablet()
            waitForIdle()
            tile("wide_layout").assertVisible()
        }

        whenever {
            device = DeviceProfile.phone()
            waitForIdle()
        }

        then { tile("phone_layout").assertVisible() }
    }

    @Test
    fun `a device larger than every preset is laid out, and capturing it fails with the reason`() = mosaicTestCase(server()) {
        given {
            start()
            device = DeviceProfile.tablet().copy(widthDp = 2000, heightDp = 1200)
            waitForIdle()
            tile("wide_layout").assertVisible()
            tile("name").assertVisible()
        }

        val failure = whenever { runCatching { capture() }.exceptionOrNull() }

        then {
            assertEquals(
                "Cannot capture a 4000x2400 px device: the test window was sized to 2560x2560 px when the session " +
                    "started, and captures are cut to it. Start the session with this device to capture it.",
                failure?.message
            )
        }
    }

    private fun insetsServer() = lambdaServer {
        graph { graphOf("home") }
        screen("home") {
            screenOf("home") {
                Column(id = "safe_area", style = { size(width = fillHorizontally(), height = fillVertically()); windowInsets(windowInsetsSystemBars()) }) {
                    SimpleText(id = "first_line", text = "First")
                }
            }
        }
    }

    private fun MosaicTestSession.offsetInDevice(id: String): Pair<Float, Float> {
        val device = ui.onNode(hasTestTag(DEVICE_TAG), useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val node = ui.onNode(hasTestTag(id), useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        return (node.left - device.left) to (node.top - device.top)
    }

    @Test
    fun `the device's insets reach the app as system bars`() = mosaicTestCase(insetsServer()) {
        whenever { start() }

        then { assertEquals(0f to 48f, offsetInDevice("first_line")) }
    }

    @Test
    fun `the insets turn with the device`() = mosaicTestCase(insetsServer()) {
        given { start() }

        whenever {
            rotate()
            waitForIdle()
        }

        then { assertEquals(96f to 0f, offsetInDevice("first_line")) }
    }

    @Test
    fun `a device without insets leaves the app the whole screen`() = mosaicTestCase(insetsServer()) {
        given {
            start()
            assertEquals(0f to 48f, offsetInDevice("first_line"))
        }

        whenever {
            device = device.copy(insets = DeviceProfile.Insets.None)
            waitForIdle()
        }

        then { assertEquals(0f to 0f, offsetInDevice("first_line")) }
    }

    @Test
    fun `the os version, time zone and extra info come from the profile when it sets them`() = testCase {
        val before = whenever { java.util.TimeZone.getDefault() }

        then {
            mosaicTest(
                server(),
                device = DeviceProfile.phone().copy(osVersion = "15", timezone = "America/Sao_Paulo", extraInfo = mapOf("model" to "Pixel 9"))
            ) {
                start()
                val request = requests.all.last()
                request.assertHeader("x-mosaic-os-version", "15")
                request.assertHeader("x-mosaic-timezone", "-03:00|America/Sao_Paulo")
                request.assertHeader("x-mosaic-extra-info", "(model, Pixel 9)")
                assertEquals("America/Sao_Paulo", java.util.TimeZone.getDefault().id)
            }
            assertEquals(before, java.util.TimeZone.getDefault())
        }
    }

    @Test
    fun `an unknown time zone id is rejected`() = testCase {
        val error = whenever { kotlin.runCatching { DeviceProfile.phone().copy(timezone = "Mars/Olympus") }.exceptionOrNull() }

        then { assertEquals("Unknown time zone id: Mars/Olympus", error?.message) }
    }
}
