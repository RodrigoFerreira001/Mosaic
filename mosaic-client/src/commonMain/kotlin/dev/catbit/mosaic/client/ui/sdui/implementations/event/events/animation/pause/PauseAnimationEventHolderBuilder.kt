package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.animation.pause

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolderBuilder
import dev.catbit.mosaic.core.data.schemas.event.events.animation.PauseAnimationEventSchema

object PauseAnimationEventHolderBuilder : EventHolderBuilder<PauseAnimationEventSchema, PauseAnimationEventHolder> {

    override fun BuilderScope.build(
        eventSchema: PauseAnimationEventSchema
    ) = with(eventSchema) {
        PauseAnimationEventHolder(
            id = id,
            event = eventSchema,
            trigger = trigger,
            events = events.buildEventHolders()
        )
    }
}
