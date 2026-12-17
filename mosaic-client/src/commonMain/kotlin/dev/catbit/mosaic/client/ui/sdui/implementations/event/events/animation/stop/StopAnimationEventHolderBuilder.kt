package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.animation.stop

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolderBuilder
import dev.catbit.mosaic.core.data.schemas.event.events.animation.StopAnimationEventSchema

object StopAnimationEventHolderBuilder : EventHolderBuilder<StopAnimationEventSchema, StopAnimationEventHolder> {

    override fun BuilderScope.build(
        eventSchema: StopAnimationEventSchema
    ) = with(eventSchema) {
        StopAnimationEventHolder(
            id = id,
            event = eventSchema,
            trigger = trigger,
            events = events.buildEventHolders()
        )
    }
}
