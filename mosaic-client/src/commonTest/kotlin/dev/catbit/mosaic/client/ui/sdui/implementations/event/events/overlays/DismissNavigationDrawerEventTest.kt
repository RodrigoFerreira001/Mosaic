package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.overlays

import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.listen
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.ui.sdui.foundation.screen_tiles_broadcast.ScreenTilesBroadcastData
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen.ScreenTileScreenTilesBroadcastData
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.navigation_drawer.DismissNavigationDrawerEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals

class DismissNavigationDrawerEventTest {

    private val event = DismissNavigationDrawerEventSchema("drawer", EventTriggers.onClick(), outcomes().toPersistentList())

    @Test
    fun theCommandIsBroadcastToTheScreenAndOnSuccessFiresWithoutData() = eventTest { harness ->
        val heard = given { listen(harness) }

        whenever { harness.run(event, data = "ignored") }

        then {
            assertEquals<List<ScreenTilesBroadcastData>>(listOf(ScreenTileScreenTilesBroadcastData.DismissNavigationDrawer()), heard)
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        }
    }

    @Test
    fun onSuccessFiresEvenWithNothingListening() = eventTest { harness ->
        whenever { harness.run(event) }

        then { assertEquals(listOf("onSuccess"), harness.ran) }
    }
}
