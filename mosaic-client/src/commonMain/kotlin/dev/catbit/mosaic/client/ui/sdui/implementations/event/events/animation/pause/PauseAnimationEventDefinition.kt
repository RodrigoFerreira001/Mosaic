package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.animation.pause

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.EventDefinition
import dev.catbit.mosaic.core.data.schemas.event.events.animation.PauseAnimationEventSchema

object PauseAnimationEventDefinition : EventDefinition<PauseAnimationEventSchema> {
    override val eventSchemaClass = PauseAnimationEventSchema::class
    override val eventRunner = PauseAnimationEventRunner
    override val eventHolderBuilder = PauseAnimationEventHolderBuilder
}
