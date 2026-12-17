package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.animation.resume

import dev.catbit.mosaic.client.ui.sdui.foundation.animation.AnimationScreenTilesBroadcastData
import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventRunner
import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventRunningScope
import dev.catbit.mosaic.core.data.schemas.event.events.animation.ResumeAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers

object ResumeAnimationEventRunner : EventRunner<ResumeAnimationEventSchema> {

    override suspend fun EventRunningScope.runEvent(event: ResumeAnimationEventSchema) {
        broadcastData(AnimationScreenTilesBroadcastData.Resume(tileId = event.tileId))
        onTrigger(EventTriggers.onSuccess())
    }
}
