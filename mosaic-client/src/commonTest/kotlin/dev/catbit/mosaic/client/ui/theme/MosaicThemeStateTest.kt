package dev.catbit.mosaic.client.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class MosaicThemeStateTest {

    private val light = lightColorScheme()
    private val dark = darkColorScheme()

    @Test
    fun colorSchemesStartAtTheDefaults() = testCase {
        val colors = whenever { MosaicColors(light, dark) }

        then {
            assertSame(light, colors.lightColorScheme)
            assertSame(dark, colors.darkColorScheme)
        }
    }

    @Test
    fun newColorSchemesReplaceTheDefaults() = testCase {
        val colors = given { MosaicColors(light, dark) }
        val brandLight = given { lightColorScheme(primary = Color.Red) }
        val brandDark = given { darkColorScheme(primary = Color.Blue) }

        whenever { colors.setColorSchemes(brandLight, brandDark) }

        then {
            assertSame(brandLight, colors.lightColorScheme)
            assertSame(brandDark, colors.darkColorScheme)
        }
    }

    @Test
    fun colorSchemesResetToTheDefaults() = testCase {
        val colors = given { MosaicColors(light, dark) }
        val brandLight = given { lightColorScheme(primary = Color.Red) }
        val brandDark = given { darkColorScheme(primary = Color.Blue) }

        given { colors.setColorSchemes(brandLight, brandDark) }

        whenever { colors.resetColorScheme() }

        then {
            assertSame(light, colors.lightColorScheme)
            assertSame(dark, colors.darkColorScheme)
        }
    }

    @Test
    fun theColorModeFollowsTheSystemUntilSet() = testCase {
        val mode = given { MosaicColorMode() }

        given { assertEquals(MosaicColorMode.ColorMode.SYSTEM_DEFAULT, mode.colorMode) }

        whenever { mode.setMode(MosaicColorMode.ColorMode.DARK) }

        then { assertEquals(MosaicColorMode.ColorMode.DARK, mode.colorMode) }
    }
}
