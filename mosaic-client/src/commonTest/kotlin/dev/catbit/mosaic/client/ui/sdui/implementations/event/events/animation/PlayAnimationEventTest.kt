package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.animation

import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.listen
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.ui.sdui.foundation.animation.AnimationScreenTilesBroadcastData
import dev.catbit.mosaic.client.ui.sdui.foundation.screen_tiles_broadcast.ScreenTilesBroadcastData
import dev.catbit.mosaic.core.data.schemas.event.events.animation.PlayAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals

class PlayAnimationEventTest {

    private fun play(tileId: String = "logo", fromStart: Boolean = true, reverse: Boolean = false, speed: Float = 1f) =
        PlayAnimationEventSchema("play", EventTriggers.onClick(), outcomes().toPersistentList(), tileId, fromStart, reverse, speed)

    @Test
    fun theDefaultsPlayFromTheStartForwardAtNormalSpeedAndOnSuccessFiresWithoutData() = eventTest { harness ->
        val heard = listen(harness)

        harness.run(PlayAnimationEventSchema("play", EventTriggers.onClick(), outcomes().toPersistentList(), "logo"), data = "ignored")

        assertEquals<List<ScreenTilesBroadcastData>>(listOf(AnimationScreenTilesBroadcastData.Play("logo", fromStart = true, reverse = false, speed = 1f)), heard)
        assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
    }

    @Test
    fun fromStartReverseAndSpeedAreCarried() = eventTest { harness ->
        val heard = listen(harness)

        harness.run(play(tileId = "badge", fromStart = false, reverse = true, speed = 2.5f))

        assertEquals<List<ScreenTilesBroadcastData>>(listOf(AnimationScreenTilesBroadcastData.Play("badge", fromStart = false, reverse = true, speed = 2.5f)), heard)
    }

    @Test
    fun onSuccessFiresEvenWhenNoTileListens() = eventTest { harness ->
        harness.run(play())

        assertEquals(listOf("onSuccess"), harness.ran)
    }
}
