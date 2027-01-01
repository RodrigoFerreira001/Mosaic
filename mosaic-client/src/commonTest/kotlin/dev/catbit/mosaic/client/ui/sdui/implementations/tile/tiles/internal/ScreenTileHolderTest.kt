package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal

import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen.ScreenTileHolder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen.ScreenTileSchema
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen.ScreenTileSchema.StackableOverlay
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals

class ScreenTileHolderTest {

    @Test
    fun anOverlayWithoutAnAppearanceOrCallbacksIsStackedAndDiscarded() = testCase {
        val holder = given {
            ScreenTileHolder(
                id = "screen",
                tile = ScreenTileSchema("screen", persistentListOf(), null, navigationDrawerTiles = null, state = ScreenTileSchema.State.DISPLAYING),
                events = mutableListOf(),
                tiles = mutableListOf(),
                navigationDrawerTiles = null
            )
        }

        fun overlays() = holder.apply { markAsDirty() }.get().stackableOverlays.associate { it.id to it.overlay }

        val (stacked, discarded) = whenever {
            holder.addBottomSheet("sheet", emptyList(), isCancellable = true, fill = false, allowsPartialExpansion = true)
            holder.addModalBottomSheet("modal", emptyList(), isCancellable = false, fill = true, allowsPartialExpansion = false)
            holder.addDialog("dialog", emptyList(), isCancellable = true, usePlatformDefaultWidth = false)
            overlays() to holder.discardOverlays().let { overlays() }
        }

        then {
            assertEquals<Map<String, StackableOverlay>>(
                mapOf(
                    "sheet" to StackableOverlay.BottomSheet(persistentListOf<TileSchema>(), isCancellable = true, isDismissing = false, fill = false, allowsPartialExpansion = true),
                    "modal" to StackableOverlay.ModalBottomSheet(persistentListOf<TileSchema>(), isCancellable = false, isDismissing = false, fill = true, allowsPartialExpansion = false),
                    "dialog" to StackableOverlay.Dialog(persistentListOf<TileSchema>(), isCancellable = true, isDismissing = false, usePlatformDefaultWidth = false)
                ),
                stacked
            )
            assertEquals(emptyMap(), discarded)
        }
    }
}
