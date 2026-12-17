package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.animation.resume

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolderBuilder
import dev.catbit.mosaic.core.data.schemas.event.events.animation.ResumeAnimationEventSchema

object ResumeAnimationEventHolderBuilder : EventHolderBuilder<ResumeAnimationEventSchema, ResumeAnimationEventHolder> {

    override fun BuilderScope.build(
        eventSchema: ResumeAnimationEventSchema
    ) = with(eventSchema) {
        ResumeAnimationEventHolder(
            id = id,
            event = eventSchema,
            trigger = trigger,
            events = events.buildEventHolders()
        )
    }
}
