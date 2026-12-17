package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.animation.seek

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.EventDefinition
import dev.catbit.mosaic.core.data.schemas.event.events.animation.SeekAnimationEventSchema

object SeekAnimationEventDefinition : EventDefinition<SeekAnimationEventSchema> {
    override val eventSchemaClass = SeekAnimationEventSchema::class
    override val eventRunner = SeekAnimationEventRunner
    override val eventHolderBuilder = SeekAnimationEventHolderBuilder
}
