package dev.catbit.mosaic.client.ui.sdui.foundation.local_providers

import androidx.compose.foundation.layout.GridScope
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runComposeUiTest
import dev.catbit.mosaic.client.test.PlatformUiTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

@OptIn(ExperimentalTestApi::class)
class LocalProvidersTest : PlatformUiTest() {

    @Test
    fun readingTheTileRendererManagerOutsideAMosaicScreenFails() = runComposeUiTest {
        val failure = assertFailsWith<IllegalStateException> {
            setContent { LocalTileRendererManager.current }
            waitForIdle()
        }

        assertEquals("No TileRendererManager was provided", failure.message)
    }

    @Test
    fun readingTheBroadcastChannelOutsideAMosaicScreenFails() = runComposeUiTest {
        val failure = assertFailsWith<IllegalStateException> {
            setContent { LocalScreenTilesBroadcastChannel.current }
            waitForIdle()
        }

        assertEquals("No BroadcastChannel was provided", failure.message)
    }

    @Test
    fun outsideAGridTheGridScopeIsNull() = runComposeUiTest {
        var gridScope: GridScope? = null
        var read = false
        setContent {
            gridScope = LocalGridScope.current
            read = true
        }
        waitForIdle()

        assertEquals(true, read)
        assertNull(gridScope)
    }
}
