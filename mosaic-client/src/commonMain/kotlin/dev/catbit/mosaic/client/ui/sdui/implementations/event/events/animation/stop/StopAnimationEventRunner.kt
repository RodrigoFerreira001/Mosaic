package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.animation.stop

import dev.catbit.mosaic.client.ui.sdui.foundation.animation.AnimationScreenTilesBroadcastData
import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventRunner
import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventRunningScope
import dev.catbit.mosaic.core.data.schemas.event.events.animation.StopAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers

object StopAnimationEventRunner : EventRunner<StopAnimationEventSchema> {

    override suspend fun EventRunningScope.runEvent(event: StopAnimationEventSchema) {
        broadcastData(AnimationScreenTilesBroadcastData.Stop(tileId = event.tileId, reset = event.reset))
        onTrigger(EventTriggers.onSuccess())
    }
}
