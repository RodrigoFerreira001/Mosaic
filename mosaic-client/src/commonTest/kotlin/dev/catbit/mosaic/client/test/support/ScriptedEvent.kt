package dev.catbit.mosaic.client.test.support

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.EventDefinition
import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventRunner
import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventRunningScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.collections.immutable.toPersistentList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** A custom event, as a host app would add one, whose runner is the script of a [scriptedEvents] definition. */
@Serializable
@SerialName("Scripted")
data class ScriptedEvent(
    @SerialName("id") override val id: String,
    @SerialName("trigger") override val trigger: EventTrigger = EventTriggers.onClick(),
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>? = null
) : EventSchema {
    constructor(id: String, trigger: EventTrigger = EventTriggers.onClick(), vararg children: EventSchema) :
        this(id, trigger, children.toList().toPersistentList())
}

private class ScriptedEventHolder(
    override var event: ScriptedEvent,
    override val events: List<EventHolder<*>>?
) : EventHolder<ScriptedEvent>() {
    override val id = event.id
    override val trigger = event.trigger
    override val tiles: List<TileHolder<*>>? = null
    override fun getEventSchema() = event
}

/**
 * The definition that runs every [ScriptedEvent] through [script]. Its holder builder calls [onBuild]
 * before building the holder, the way a custom holder builder uses its [BuilderScope].
 */
fun scriptedEvents(
    onBuild: BuilderScope.(ScriptedEvent) -> Unit = { },
    script: suspend EventRunningScope.(ScriptedEvent) -> Unit = { }
) = object : EventDefinition<ScriptedEvent> {
    override val eventSchemaClass = ScriptedEvent::class
    override val eventRunner = object : EventRunner<ScriptedEvent> {
        override suspend fun EventRunningScope.runEvent(event: ScriptedEvent) = script(event)
    }
    override val eventHolderBuilder = object : EventHolderBuilder<ScriptedEvent, EventHolder<ScriptedEvent>> {
        override fun BuilderScope.build(eventSchema: ScriptedEvent): EventHolder<ScriptedEvent> {
            onBuild(eventSchema)
            return ScriptedEventHolder(eventSchema, eventSchema.events.buildEventHolders())
        }
    }
}
