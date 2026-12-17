package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.animation.resume

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.EventDefinition
import dev.catbit.mosaic.core.data.schemas.event.events.animation.ResumeAnimationEventSchema

object ResumeAnimationEventDefinition : EventDefinition<ResumeAnimationEventSchema> {
    override val eventSchemaClass = ResumeAnimationEventSchema::class
    override val eventRunner = ResumeAnimationEventRunner
    override val eventHolderBuilder = ResumeAnimationEventHolderBuilder
}
