package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.animation.seek

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolderBuilder
import dev.catbit.mosaic.core.data.schemas.event.events.animation.SeekAnimationEventSchema

object SeekAnimationEventHolderBuilder : EventHolderBuilder<SeekAnimationEventSchema, SeekAnimationEventHolder> {

    override fun BuilderScope.build(
        eventSchema: SeekAnimationEventSchema
    ) = with(eventSchema) {
        SeekAnimationEventHolder(
            id = id,
            event = eventSchema,
            trigger = trigger,
            events = events.buildEventHolders()
        )
    }
}
