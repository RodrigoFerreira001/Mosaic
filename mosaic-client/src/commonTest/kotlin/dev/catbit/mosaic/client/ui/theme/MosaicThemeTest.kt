package dev.catbit.mosaic.client.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.composeTestCase
import org.koin.compose.KoinIsolatedContext
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class MosaicThemeTest : PlatformUiTest() {

    private val brand = MosaicColors(lightColorScheme(primary = Color.Red), darkColorScheme(primary = Color.Blue))

    private fun ComposeUiTest.show(mode: MosaicColorMode.ColorMode, colors: MosaicColors?) {
        val colorMode = MosaicColorMode().apply { setMode(mode) }
        val koin = koinApplication { modules(module { single { colorMode } }) }
        setContent {
            KoinIsolatedContext(koin) {
                val content = @Composable {
                    Text("primary=" + MaterialTheme.colorScheme.primary)
                }
                if (colors == null) MosaicTheme(content = content) else MosaicTheme(colors = colors, content = content)
            }
        }
    }

    @Test
    fun theLightModeUsesTheLightScheme() = composeTestCase {
        whenever { show(MosaicColorMode.ColorMode.LIGHT, brand) }

        then { onNodeWithText("primary=" + Color.Red).assertExists() }
    }

    @Test
    fun theDarkModeUsesTheDarkScheme() = composeTestCase {
        whenever { show(MosaicColorMode.ColorMode.DARK, brand) }

        then { onNodeWithText("primary=" + Color.Blue).assertExists() }
    }

    @Test
    fun withoutColorsTheMaterialDefaultsAreUsed() = composeTestCase {
        whenever { show(MosaicColorMode.ColorMode.DARK, colors = null) }

        then { onNodeWithText("primary=" + darkColorScheme().primary).assertExists() }
    }

    @Test
    fun theSystemModeFollowsThePlatformTheme() = composeTestCase {
        val colorMode = given { MosaicColorMode() }
        val koin = given { koinApplication { modules(module { single { colorMode } }) } }

        var systemIsDark: Boolean? = null

        whenever {
            setContent {
                KoinIsolatedContext(koin) {
                    systemIsDark = isSystemInDarkTheme()
                    MosaicTheme(colors = brand, content = themedContent)
                }
            }
        }

        then { onNodeWithText("primary=" + if (systemIsDark == true) Color.Blue else Color.Red).assertExists() }
    }

    @Test
    fun aParentRecompositionKeepsTheThemedContent() = composeTestCase {
        val colorMode = given { MosaicColorMode().apply { setMode(MosaicColorMode.ColorMode.DARK) } }
        val koin = given { koinApplication { modules(module { single { colorMode } }) } }

        var parentPasses by mutableStateOf(0)

        given {
            setContent {
                KoinIsolatedContext(koin) {
                    Text("parent=$parentPasses")
                    MosaicTheme(colors = brand, content = themedContent)
                }
            }
            parentPasses++
            onNodeWithText("parent=1").assertExists()
            onNodeWithText("primary=" + Color.Blue).assertExists()
        }

        whenever { runOnIdle { colorMode.setMode(MosaicColorMode.ColorMode.LIGHT) } }

        then { onNodeWithText("primary=" + Color.Red).assertExists() }
    }

    private val themedContent = @Composable {
        Text("primary=" + MaterialTheme.colorScheme.primary)
    }
}
