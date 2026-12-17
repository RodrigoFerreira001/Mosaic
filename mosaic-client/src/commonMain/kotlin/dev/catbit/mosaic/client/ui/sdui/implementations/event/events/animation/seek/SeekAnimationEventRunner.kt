package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.animation.seek

import dev.catbit.mosaic.client.ui.sdui.foundation.animation.AnimationScreenTilesBroadcastData
import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventRunner
import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventRunningScope
import dev.catbit.mosaic.core.data.schemas.event.events.animation.SeekAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers

object SeekAnimationEventRunner : EventRunner<SeekAnimationEventSchema> {

    override suspend fun EventRunningScope.runEvent(event: SeekAnimationEventSchema) {
        broadcastData(AnimationScreenTilesBroadcastData.Seek(tileId = event.tileId, fraction = event.fraction))
        onTrigger(EventTriggers.onSuccess())
    }
}
