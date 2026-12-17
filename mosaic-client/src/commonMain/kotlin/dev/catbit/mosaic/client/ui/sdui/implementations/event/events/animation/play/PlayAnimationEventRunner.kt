package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.animation.play

import dev.catbit.mosaic.client.ui.sdui.foundation.animation.AnimationScreenTilesBroadcastData
import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventRunner
import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventRunningScope
import dev.catbit.mosaic.core.data.schemas.event.events.animation.PlayAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers

object PlayAnimationEventRunner : EventRunner<PlayAnimationEventSchema> {

    override suspend fun EventRunningScope.runEvent(event: PlayAnimationEventSchema) {
        broadcastData(AnimationScreenTilesBroadcastData.Play(tileId = event.tileId, fromStart = event.fromStart, reverse = event.reverse, speed = event.speed))
        onTrigger(EventTriggers.onSuccess())
    }
}
