package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.performClick
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema.Update
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema.Update.UpdateData
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.SurfaceTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class SurfaceTileTest : PlatformUiTest() {

    private fun surface(checked: Boolean, events: List<EventSchema>) = SurfaceTileSchema(
        id = TILE, tiles = persistentListOf(), events = events.toPersistentList(), style = fixedStyle(200, 100), searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, checked = checked
    )

    @Test
    fun anEventOfTheTapDecidesWhetherItIsChecked() = tileScreenTest {
        listOf(false to EventTriggers.onCheck(), true to EventTriggers.onUncheck()).forEach { (checked, trigger) ->
            val back = UpdateTilesEventSchema("back", trigger, null, persistentListOf(Update(TILE, UpdateData.Inline(mapOf("checked" to checked)))))
            show(surface(checked, listOf(back, listener("changed", EventTriggers.onCheckChanged()))))

            node().performClick()
            waitForIdle()

            assertEquals(listOf("changed"), harness.ran)
            assertEquals(checked, (harness.screen.find(TILE) as SurfaceTileSchema).checked)
        }
    }
}
