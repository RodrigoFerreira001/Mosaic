package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.animation

import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.listen
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.ui.sdui.foundation.animation.AnimationScreenTilesBroadcastData
import dev.catbit.mosaic.client.ui.sdui.foundation.screen_tiles_broadcast.ScreenTilesBroadcastData
import dev.catbit.mosaic.core.data.schemas.event.events.animation.ResumeAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals

class ResumeAnimationEventTest {

    private fun resume(tileId: String = "logo") =
        ResumeAnimationEventSchema("resume", EventTriggers.onClick(), outcomes().toPersistentList(), tileId)

    @Test
    fun theResumeIsBroadcastToTheTileAndOnSuccessFiresWithoutData() = eventTest { harness ->
        val heard = given { listen(harness) }

        whenever { harness.run(resume(tileId = "badge"), data = "ignored") }

        then {
            assertEquals<List<ScreenTilesBroadcastData>>(listOf(AnimationScreenTilesBroadcastData.Resume("badge")), heard)
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        }
    }

    @Test
    fun onSuccessFiresEvenWhenNoTileListens() = eventTest { harness ->
        whenever { harness.run(resume()) }

        then { assertEquals(listOf("onSuccess"), harness.ran) }
    }
}
