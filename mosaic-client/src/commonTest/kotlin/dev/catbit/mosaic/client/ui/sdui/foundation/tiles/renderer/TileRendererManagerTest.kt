package dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TestScreen
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.composeTestCase
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import org.koin.compose.KoinIsolatedContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class TileRendererManagerTest : PlatformUiTest() {

    private data class Unregistered(
        override val id: String,
        override val events: SerializableImmutableList<EventSchema>? = null,
        override val style: StyleSchema = wrapStyle,
        override val visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE,
        override val searchableTerms: SerializableImmutableList<String>? = null
    ) : TileSchema

    @Test
    fun visibleTilesRenderGoneTilesDoNotAndUnknownOnesAreLogged() = composeTestCase {
        val screen = given { TestScreen() }

        whenever {
            setContent {
                KoinIsolatedContext(screen.application) {
                    with(screen.holder.tileRendererManager) {
                        Render(checkbox("shown"), onEvent = {})
                        Render(checkbox("gone").copy(visibility = TileSchema.Visibility.GONE), onEvent = {})
                        Render(Unregistered("custom"), onEvent = {})
                    }
                }
            }
        }

        then {
            onNodeWithTag("shown").assertExists()
            onNodeWithTag("gone").assertDoesNotExist()
            onNodeWithTag("custom").assertDoesNotExist()
            val error = screen.logger.errors.single()
            assertTrue(error.startsWith("TileRendererManager: Couldn't find a renderer for Unregistered(id=custom"), error)
            assertEquals(1, screen.logger.errors.size)
        }
    }
}
