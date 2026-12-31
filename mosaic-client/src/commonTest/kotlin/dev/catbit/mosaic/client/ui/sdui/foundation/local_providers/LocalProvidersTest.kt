package dev.catbit.mosaic.client.ui.sdui.foundation.local_providers

import androidx.compose.foundation.layout.GridScope
import androidx.compose.ui.test.ExperimentalTestApi
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.composeTestCase
import dev.catbit.mosaic.client.test.support.composing
import dev.catbit.mosaic.test.failureOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

@OptIn(ExperimentalTestApi::class)
class LocalProvidersTest : PlatformUiTest() {

    @Test
    fun readingTheTileRendererManagerOutsideAMosaicScreenFails() = composeTestCase {
        val failure = whenever { failureOf { composing { LocalTileRendererManager.current } } }

        then { assertEquals("No TileRendererManager was provided", assertIs<IllegalStateException>(failure).message) }
    }

    @Test
    fun readingTheBroadcastChannelOutsideAMosaicScreenFails() = composeTestCase {
        val failure = whenever { failureOf { composing { LocalScreenTilesBroadcastChannel.current } } }

        then { assertEquals("No BroadcastChannel was provided", assertIs<IllegalStateException>(failure).message) }
    }

    @Test
    fun outsideAGridTheGridScopeIsNull() = composeTestCase {
        var gridScope: GridScope? = null

        var read = false

        whenever {
            setContent {
                gridScope = LocalGridScope.current
                read = true
            }
            waitForIdle()
        }

        then {
            assertEquals(true, read)
            assertNull(gridScope)
        }
    }
}
