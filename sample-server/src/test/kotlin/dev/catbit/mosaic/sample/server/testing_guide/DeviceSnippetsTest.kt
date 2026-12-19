package dev.catbit.mosaic.sample.server.testing_guide

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.graph.Graph
import dev.catbit.mosaic.server.builder.screen.Screen
import dev.catbit.mosaic.server.builder.tile.builders.grouping.AdaptiveVisibility
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.widthVisibleFromCompact
import dev.catbit.mosaic.server.builder.tile.builders.grouping.widthVisibleUntilCompact
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TextField
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.test.DeviceProfile
import dev.catbit.mosaic.server.test.DeviceProfile.HeightClass
import dev.catbit.mosaic.server.test.DeviceProfile.Orientation
import dev.catbit.mosaic.server.test.DeviceProfile.WidthClass
import dev.catbit.mosaic.server.test.lambdaServer
import dev.catbit.mosaic.server.test.mosaicTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class DeviceSnippetsTest {

    // region device/presets
    @Test
    fun `the presets and what they derive`() {
        val phone = DeviceProfile.phone()
        assertEquals(824 to 1830, phone.widthPx to phone.heightPx)
        assertEquals(Triple(WidthClass.COMPACT, HeightClass.EXPANDED, Orientation.PORTRAIT), Triple(phone.widthClass, phone.heightClass, phone.orientation))

        val tablet = DeviceProfile.tablet()
        assertEquals(Triple(WidthClass.LARGE, HeightClass.MEDIUM, Orientation.LANDSCAPE), Triple(tablet.widthClass, tablet.heightClass, tablet.orientation))

        val desktop = DeviceProfile.desktop()
        assertEquals(Triple(WidthClass.LARGE, HeightClass.EXPANDED, Orientation.LANDSCAPE), Triple(desktop.widthClass, desktop.heightClass, desktop.orientation))

        val turned = phone.rotated()
        assertEquals(915 to 412, turned.widthDp to turned.heightDp)
        assertEquals(DeviceProfile.Insets(top = 0, bottom = 0, start = 48, end = 24), turned.insets)
    }
    // endregion

    // region device/adaptive
    private fun articleServer() = lambdaServer {
        graph { Graph(startEntryId = "article") { entry("article") } }
        screen("article") { request ->
            Screen(id = "article") {
                Column(id = "article_root") {
                    SimpleText(id = "locale", text = "Locale ${request.header("x-mosaic-locale")}")
                    TextField(id = "comment", label = "Comment")
                    AdaptiveVisibility(id = "phone_branch", widthVisibility = widthVisibleUntilCompact()) {
                        SimpleText(id = "single_column", text = "One column")
                    }
                    AdaptiveVisibility(id = "wide_branch", widthVisibility = widthVisibleFromCompact()) {
                        SimpleText(id = "two_columns", text = "Two columns")
                    }
                }
            }
        }
    }

    @Test
    fun `the layout follows the window size class, and changing the device keeps the state`() =
        mosaicTest(articleServer(), device = DeviceProfile.phone().copy(locale = "pt-BR", darkMode = true)) {
            start()
            tile("locale").assertText("Locale pt-BR")
            tile("single_column").assertVisible()
            tile("two_columns").assertDoesNotExist()

            tile("comment").type("Great read")
            device = DeviceProfile.tablet()
            waitForIdle()
            tile("two_columns").assertVisible()
            tile("single_column").assertDoesNotExist()
            tile("comment").assertText("Great read")

            rotate()
            waitForIdle()
            assertEquals(Orientation.PORTRAIT, device.orientation)
            assertEquals(WidthClass.MEDIUM, device.widthClass)
            tile("two_columns").assertVisible()
            tile("comment").assertText("Great read")
        }
    // endregion

    // region device/headers
    @Test
    fun `every request carries the device in its headers`() = mosaicTest(
        articleServer(),
        device = DeviceProfile.phone().copy(platformName = "iOS", appVersion = "3.1.0", locale = "pt-BR", darkMode = true)
    ) {
        start()
        val screen = requests.toScreen("article").single()
        screen.assertMosaicHeaders(platformName = "iOS", deviceName = "Mosaic test phone", appVersion = "3.1.0", locale = "pt-BR")
        screen.assertHeader("x-mosaic-screen-size", "824x1830")
        screen.assertHeader("x-mosaic-screen-density", "2.0")
        screen.assertHeader("x-mosaic-dark-mode", "true")
    }

    @Test
    fun `the os version, time zone and extra info are the profile's when it sets them`() = mosaicTest(
        articleServer(),
        device = DeviceProfile.phone().copy(osVersion = "15", timezone = "America/Sao_Paulo", extraInfo = mapOf("model" to "Pixel 9"))
    ) {
        start()
        val screen = requests.toScreen("article").single()
        screen.assertHeader("x-mosaic-os-version", "15")
        screen.assertHeader("x-mosaic-timezone", "-03:00|America/Sao_Paulo")
        screen.assertHeader("x-mosaic-extra-info", "(model, Pixel 9)")
    }
    // endregion

    // region device/insets
    private fun safeAreaServer() = lambdaServer {
        graph { Graph(startEntryId = "safe") { entry("safe") } }
        screen("safe") {
            Screen(id = "safe") {
                Column(
                    id = "safe_area",
                    style = {
                        windowInsets(windowInsetsSystemBars())
                        size(width = fillHorizontally(), height = fillVertically())
                        background(color("#FF0000"))
                    }
                ) {
                    SimpleText(id = "title", text = "Inside the safe area")
                }
            }
        }
    }

    @Test
    fun `the device's insets are the app's system bars`() = mosaicTest(
        safeAreaServer(),
        device = DeviceProfile.phone().copy(insets = DeviceProfile.Insets(top = 24, bottom = 48))
    ) {
        start()
        val screen = capture().toPixelMap()
        assertNotEquals(Color.Red, screen[400, 47])
        assertEquals(Color.Red, screen[400, 48])
        assertEquals(Color.Red, screen[400, 1733])
        assertNotEquals(Color.Red, screen[400, 1734])
    }
    // endregion
}
