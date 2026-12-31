package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.scroll

import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.listen
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.column.ColumnTileScreenTilesBroadcastData
import dev.catbit.mosaic.core.data.schemas.event.events.scroll.column.ScrollColumnTileEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.scroll.column.ScrollColumnTileEventSchema.Where
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.toPersistentList
import dev.catbit.mosaic.client.ui.sdui.foundation.screen_tiles_broadcast.ScreenTilesBroadcastData
import kotlin.test.Test
import kotlin.test.assertEquals

class ScrollColumnTileEventTest {

    private fun scroll(where: Where, smoothly: Boolean = false, tileId: String = "list") =
        ScrollColumnTileEventSchema("scroll", EventTriggers.onClick(), outcomes().toPersistentList(), tileId, where, smoothly)

    @Test
    fun topIsBroadcastToTheTileAndOnSuccessFiresWithoutData() = eventTest { harness ->
        val heard = given { listen(harness) }

        whenever { harness.run(scroll(Where.Top, tileId = "feed"), data = "ignored") }

        then {
            assertEquals<List<ScreenTilesBroadcastData>>(listOf(ColumnTileScreenTilesBroadcastData.ScrollToTop("feed", false)), heard)
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        }
    }

    @Test
    fun toCarriesItsPosition() = eventTest { harness ->
        val heard = given { listen(harness) }

        whenever { harness.run(scroll(Where.To(7))) }

        then {
            assertEquals<List<ScreenTilesBroadcastData>>(listOf(ColumnTileScreenTilesBroadcastData.ScrollTo("list", smoothly = false, index = 7)), heard)
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun bottomIsBroadcast() = eventTest { harness ->
        val heard = given { listen(harness) }

        whenever { harness.run(scroll(Where.Bottom)) }

        then { assertEquals<List<ScreenTilesBroadcastData>>(listOf(ColumnTileScreenTilesBroadcastData.ScrollToBottom("list", false)), heard) }
    }

    @Test
    fun smoothlyIsCarriedForEveryTarget() = eventTest { harness ->
        val heard = given { listen(harness) }

        whenever { harness.run(scroll(Where.Top, smoothly = true), scroll(Where.To(3), smoothly = true), scroll(Where.Bottom, smoothly = true)) }

        then {
            assertEquals<List<ScreenTilesBroadcastData>>(
                listOf(
                    ColumnTileScreenTilesBroadcastData.ScrollToTop("list", true),
                    ColumnTileScreenTilesBroadcastData.ScrollTo("list", smoothly = true, index = 3),
                    ColumnTileScreenTilesBroadcastData.ScrollToBottom("list", true)
                ),
                heard
            )
        }
    }

    @Test
    fun onSuccessFiresEvenWhenNoTileListens() = eventTest { harness ->
        whenever { harness.run(scroll(Where.Bottom)) }

        then { assertEquals(listOf("onSuccess"), harness.ran) }
    }
}
