package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.animation

import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.listen
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.ui.sdui.foundation.animation.AnimationScreenTilesBroadcastData
import dev.catbit.mosaic.client.ui.sdui.foundation.screen_tiles_broadcast.ScreenTilesBroadcastData
import dev.catbit.mosaic.core.data.schemas.event.events.animation.SeekAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals

class SeekAnimationEventTest {

    private fun seek(fraction: Float, tileId: String = "logo") =
        SeekAnimationEventSchema("seek", EventTriggers.onClick(), outcomes().toPersistentList(), tileId, fraction)

    @Test
    fun theFractionIsBroadcastToTheTileAndOnSuccessFiresWithoutData() = eventTest { harness ->
        val heard = given { listen(harness) }

        whenever { harness.run(seek(0.25f, tileId = "badge"), data = "ignored") }

        then {
            assertEquals<List<ScreenTilesBroadcastData>>(listOf(AnimationScreenTilesBroadcastData.Seek("badge", 0.25f)), heard)
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        }
    }

    @Test
    fun onSuccessFiresEvenWhenNoTileListens() = eventTest { harness ->
        whenever { harness.run(seek(0.5f)) }

        then { assertEquals(listOf("onSuccess"), harness.ran) }
    }
}
