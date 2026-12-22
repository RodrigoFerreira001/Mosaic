package dev.catbit.mosaic.client.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class MosaicThemeStateTest {

    private val light = lightColorScheme()
    private val dark = darkColorScheme()

    @Test
    fun colorSchemesStartAtTheDefaultsAndResetToThem() {
        val colors = MosaicColors(light, dark)
        val brandLight = lightColorScheme(primary = Color.Red)
        val brandDark = darkColorScheme(primary = Color.Blue)

        assertSame(light, colors.lightColorScheme)
        assertSame(dark, colors.darkColorScheme)

        colors.setColorSchemes(brandLight, brandDark)
        assertSame(brandLight, colors.lightColorScheme)
        assertSame(brandDark, colors.darkColorScheme)

        colors.resetColorScheme()
        assertSame(light, colors.lightColorScheme)
        assertSame(dark, colors.darkColorScheme)
    }

    @Test
    fun theColorModeFollowsTheSystemUntilSet() {
        val mode = MosaicColorMode()
        assertEquals(MosaicColorMode.ColorMode.SYSTEM_DEFAULT, mode.colorMode)

        mode.setMode(MosaicColorMode.ColorMode.DARK)

        assertEquals(MosaicColorMode.ColorMode.DARK, mode.colorMode)
    }
}
