package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.animation.stop

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.EventDefinition
import dev.catbit.mosaic.core.data.schemas.event.events.animation.StopAnimationEventSchema

object StopAnimationEventDefinition : EventDefinition<StopAnimationEventSchema> {
    override val eventSchemaClass = StopAnimationEventSchema::class
    override val eventRunner = StopAnimationEventRunner
    override val eventHolderBuilder = StopAnimationEventHolderBuilder
}
