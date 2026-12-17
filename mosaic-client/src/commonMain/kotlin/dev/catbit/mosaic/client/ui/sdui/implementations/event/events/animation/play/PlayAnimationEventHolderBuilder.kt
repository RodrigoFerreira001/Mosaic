package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.animation.play

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolderBuilder
import dev.catbit.mosaic.core.data.schemas.event.events.animation.PlayAnimationEventSchema

object PlayAnimationEventHolderBuilder : EventHolderBuilder<PlayAnimationEventSchema, PlayAnimationEventHolder> {

    override fun BuilderScope.build(
        eventSchema: PlayAnimationEventSchema
    ) = with(eventSchema) {
        PlayAnimationEventHolder(
            id = id,
            event = eventSchema,
            trigger = trigger,
            events = events.buildEventHolders()
        )
    }
}
