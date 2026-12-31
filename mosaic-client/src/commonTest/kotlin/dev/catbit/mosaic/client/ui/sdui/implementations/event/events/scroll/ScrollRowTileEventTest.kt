package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.scroll

import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.listen
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.row.RowTileScreenTilesBroadcastData
import dev.catbit.mosaic.core.data.schemas.event.events.scroll.row.ScrollRowTileEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.scroll.row.ScrollRowTileEventSchema.Where
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.toPersistentList
import dev.catbit.mosaic.client.ui.sdui.foundation.screen_tiles_broadcast.ScreenTilesBroadcastData
import kotlin.test.Test
import kotlin.test.assertEquals

class ScrollRowTileEventTest {

    private fun scroll(where: Where, smoothly: Boolean = false, tileId: String = "list") =
        ScrollRowTileEventSchema("scroll", EventTriggers.onClick(), outcomes().toPersistentList(), tileId, where, smoothly)

    @Test
    fun startIsBroadcastToTheTileAndOnSuccessFiresWithoutData() = eventTest { harness ->
        val heard = given { listen(harness) }

        whenever { harness.run(scroll(Where.Start, tileId = "chips"), data = "ignored") }

        then {
            assertEquals<List<ScreenTilesBroadcastData>>(listOf(RowTileScreenTilesBroadcastData.ScrollToStart("chips", false)), heard)
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        }
    }

    @Test
    fun toCarriesItsPosition() = eventTest { harness ->
        val heard = given { listen(harness) }

        whenever { harness.run(scroll(Where.To(7))) }

        then {
            assertEquals<List<ScreenTilesBroadcastData>>(listOf(RowTileScreenTilesBroadcastData.ScrollTo("list", smoothly = false, index = 7)), heard)
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun endIsBroadcast() = eventTest { harness ->
        val heard = given { listen(harness) }

        whenever { harness.run(scroll(Where.End)) }

        then { assertEquals<List<ScreenTilesBroadcastData>>(listOf(RowTileScreenTilesBroadcastData.ScrollToEnd("list", false)), heard) }
    }

    @Test
    fun smoothlyIsCarriedForEveryTarget() = eventTest { harness ->
        val heard = given { listen(harness) }

        whenever { harness.run(scroll(Where.Start, smoothly = true), scroll(Where.To(3), smoothly = true), scroll(Where.End, smoothly = true)) }

        then {
            assertEquals<List<ScreenTilesBroadcastData>>(
                listOf(
                    RowTileScreenTilesBroadcastData.ScrollToStart("list", true),
                    RowTileScreenTilesBroadcastData.ScrollTo("list", smoothly = true, index = 3),
                    RowTileScreenTilesBroadcastData.ScrollToEnd("list", true)
                ),
                heard
            )
        }
    }

    @Test
    fun onSuccessFiresEvenWhenNoTileListens() = eventTest { harness ->
        whenever { harness.run(scroll(Where.End)) }

        then { assertEquals(listOf("onSuccess"), harness.ran) }
    }
}
