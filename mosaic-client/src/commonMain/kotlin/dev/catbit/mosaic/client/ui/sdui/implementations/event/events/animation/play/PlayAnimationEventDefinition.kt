package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.animation.play

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.EventDefinition
import dev.catbit.mosaic.core.data.schemas.event.events.animation.PlayAnimationEventSchema

object PlayAnimationEventDefinition : EventDefinition<PlayAnimationEventSchema> {
    override val eventSchemaClass = PlayAnimationEventSchema::class
    override val eventRunner = PlayAnimationEventRunner
    override val eventHolderBuilder = PlayAnimationEventHolderBuilder
}
