package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.animation

import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.listen
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.ui.sdui.foundation.animation.AnimationScreenTilesBroadcastData
import dev.catbit.mosaic.client.ui.sdui.foundation.screen_tiles_broadcast.ScreenTilesBroadcastData
import dev.catbit.mosaic.core.data.schemas.event.events.animation.StopAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals

class StopAnimationEventTest {

    @Test
    fun theDefaultResetsTheTileAndOnSuccessFiresWithoutData() = eventTest { harness ->
        val heard = given { listen(harness) }

        whenever {
            harness.run(StopAnimationEventSchema("stop", EventTriggers.onClick(), outcomes().toPersistentList(), "logo"), data = "ignored")
        }

        then {
            assertEquals<List<ScreenTilesBroadcastData>>(listOf(AnimationScreenTilesBroadcastData.Stop("logo", reset = true)), heard)
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        }
    }

    @Test
    fun resetFalseIsCarried() = eventTest { harness ->
        val heard = given { listen(harness) }

        whenever { harness.run(StopAnimationEventSchema("stop", EventTriggers.onClick(), outcomes().toPersistentList(), "badge", reset = false)) }

        then { assertEquals<List<ScreenTilesBroadcastData>>(listOf(AnimationScreenTilesBroadcastData.Stop("badge", reset = false)), heard) }
    }

    @Test
    fun onSuccessFiresEvenWhenNoTileListens() = eventTest { harness ->
        whenever { harness.run(StopAnimationEventSchema("stop", EventTriggers.onClick(), outcomes().toPersistentList(), "logo")) }

        then { assertEquals(listOf("onSuccess"), harness.ran) }
    }
}
