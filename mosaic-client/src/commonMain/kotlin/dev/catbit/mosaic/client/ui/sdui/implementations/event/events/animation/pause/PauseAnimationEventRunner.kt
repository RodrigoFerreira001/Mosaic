package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.animation.pause

import dev.catbit.mosaic.client.ui.sdui.foundation.animation.AnimationScreenTilesBroadcastData
import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventRunner
import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventRunningScope
import dev.catbit.mosaic.core.data.schemas.event.events.animation.PauseAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers

object PauseAnimationEventRunner : EventRunner<PauseAnimationEventSchema> {

    override suspend fun EventRunningScope.runEvent(event: PauseAnimationEventSchema) {
        broadcastData(AnimationScreenTilesBroadcastData.Pause(tileId = event.tileId))
        onTrigger(EventTriggers.onSuccess())
    }
}
