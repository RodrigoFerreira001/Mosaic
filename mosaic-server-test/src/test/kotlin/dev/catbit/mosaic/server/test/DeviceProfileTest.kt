package dev.catbit.mosaic.server.test

import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasTestTag
import dev.catbit.mosaic.server.builder.tile.builders.grouping.AdaptiveVisibility
import dev.catbit.mosaic.server.builder.tile.builders.grouping.widthVisibleFromCompact
import dev.catbit.mosaic.server.builder.tile.builders.grouping.widthVisibleUntilCompact
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TextField
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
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
        tile("title").requireInteraction().fetchSemanticsNode().size.height

    @Test
    fun `the window size class selects the adaptive branch on a phone`() = mosaicTest(server(), device = DeviceProfile.phone()) {
        start()
        tile("phone_layout").assertVisible()
        tile("wide_layout").assertDoesNotExist()
    }

    @Test
    fun `the window size class selects the adaptive branch on a tablet`() = mosaicTest(server(), device = DeviceProfile.tablet()) {
        start()
        tile("wide_layout").assertVisible()
        tile("phone_layout").assertDoesNotExist()
    }

    @Test
    fun `dark mode resolves the theme to the dark scheme`() {
        var light = 0.0
        var dark = 0.0
        mosaicTest(server()) { start(); light = backgroundLuminance() }
        mosaicTest(server(), device = DeviceProfile.phone().copy(darkMode = true)) { start(); dark = backgroundLuminance() }
        assertTrue(light > 0.8, "light background luminance $light")
        assertTrue(dark < 0.2, "dark background luminance $dark")
    }

    @Test
    fun `a font scale of 2 lays text out at twice its size`() = mosaicTest(server()) {
        start()
        val normal = titleHeight()
        device = device.copy(fontScale = 2f)
        waitForIdle()
        val ratio = titleHeight().toDouble() / normal
        assertTrue(ratio in 1.8..2.2, "text height went from $normal to ${titleHeight()} px")
    }

    @Test
    fun `the headers carry the profile's platform, version, locale, screen and dark mode`() = mosaicTest(
        server(),
        device = DeviceProfile.phone().copy(platformName = "iOS", appVersion = "3.1.0", locale = "pt-BR", darkMode = true)
    ) {
        start()
        requests.all.forEach { request ->
            request.assertHeader("x-mosaic-platform-name", "iOS")
            request.assertHeader("x-mosaic-app-version", "3.1.0")
            request.assertHeader("x-mosaic-locale", "pt-BR")
            request.assertHeader("x-mosaic-dark-mode", "true")
            request.assertHeader("x-mosaic-screen-size", "${device.widthPx}x${device.heightPx}")
            request.assertHeader("x-mosaic-screen-density", device.density.toDouble().toString())
        }
    }

    @Test
    fun `overriding one field of a preset keeps the others`() {
        val phone = DeviceProfile.phone()
        val dark = phone.copy(darkMode = true)
        assertEquals(phone.copy(darkMode = false), dark.copy(darkMode = false))
        assertEquals(DeviceProfile.WidthClass.COMPACT, phone.widthClass)
        assertTrue(DeviceProfile.tablet().widthDp > 840)
        assertEquals("Jvm", DeviceProfile.desktop().platformName)
    }

    @Test
    fun `rotating keeps typed text and lays out for the new width`() = mosaicTest(server()) {
        start()
        tile("name").type("Ada")
        tile("phone_layout").assertVisible()
        rotate()
        waitForIdle()
        assertEquals(DeviceProfile.Orientation.LANDSCAPE, device.orientation)
        tile("name").assertText("Ada")
        tile("wide_layout").assertVisible()
        tile("phone_layout").assertDoesNotExist()
        rotate()
        waitForIdle()
        tile("name").assertText("Ada")
        tile("phone_layout").assertVisible()
    }
}
