package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.scroll

import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.listen
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.pager.PagerTileScreenTilesBroadcastData
import dev.catbit.mosaic.core.data.schemas.event.events.scroll.pager.ScrollPagerTileEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.scroll.pager.ScrollPagerTileEventSchema.Where
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.toPersistentList
import dev.catbit.mosaic.client.ui.sdui.foundation.screen_tiles_broadcast.ScreenTilesBroadcastData
import kotlin.test.Test
import kotlin.test.assertEquals

class ScrollPagerTileEventTest {

    private fun scroll(where: Where, smoothly: Boolean = false, tileId: String = "pager") =
        ScrollPagerTileEventSchema("scroll", EventTriggers.onClick(), outcomes().toPersistentList(), tileId, where, smoothly)

    @Test
    fun eachTargetIsBroadcastToTheTileAndOnSuccessFiresWithoutData() = eventTest { harness ->
        val heard = given { listen(harness) }

        whenever {
            harness.run(
                scroll(Where.Begin, tileId = "onboarding"),
                scroll(Where.PreviousPage, tileId = "onboarding"),
                scroll(Where.NextPage, tileId = "onboarding"),
                scroll(Where.End, tileId = "onboarding"),
                data = "ignored"
            )
        }

        then {
            assertEquals<List<ScreenTilesBroadcastData>>(
                listOf(
                    PagerTileScreenTilesBroadcastData.ScrollToBegin("onboarding", false),
                    PagerTileScreenTilesBroadcastData.ScrollToPreviousPage("onboarding", false),
                    PagerTileScreenTilesBroadcastData.ScrollToNextPage("onboarding", false),
                    PagerTileScreenTilesBroadcastData.ScrollToEnd("onboarding", false)
                ),
                heard
            )
            assertEquals<List<Pair<String, Any?>>>(List(4) { "onSuccess" to null }, harness.received)
        }
    }

    @Test
    fun smoothlyIsCarriedForEveryTarget() = eventTest { harness ->
        val heard = given { listen(harness) }

        whenever {
            harness.run(
                scroll(Where.Begin, smoothly = true),
                scroll(Where.PreviousPage, smoothly = true),
                scroll(Where.NextPage, smoothly = true),
                scroll(Where.End, smoothly = true)
            )
        }

        then {
            assertEquals<List<ScreenTilesBroadcastData>>(
                listOf(
                    PagerTileScreenTilesBroadcastData.ScrollToBegin("pager", true),
                    PagerTileScreenTilesBroadcastData.ScrollToPreviousPage("pager", true),
                    PagerTileScreenTilesBroadcastData.ScrollToNextPage("pager", true),
                    PagerTileScreenTilesBroadcastData.ScrollToEnd("pager", true)
                ),
                heard
            )
        }
    }

    @Test
    fun onSuccessFiresEvenWhenNoTileListens() = eventTest { harness ->
        whenever { harness.run(scroll(Where.NextPage)) }

        then { assertEquals(listOf("onSuccess"), harness.ran) }
    }
}
