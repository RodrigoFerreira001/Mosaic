package dev.catbit.mosaic.core.test

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.divider.HorizontalDividerTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Sends a schema over the wire and answers what a test verifies: the JSON keys a value travels under,
 * what comes back, which defaults fill the fields a payload leaves out, and the wire name of each enum
 * value. Everything goes through [MosaicSerializer.json], the configuration server and client use.
 */
internal object Contract {

    val json = MosaicSerializer().json

    val tile: TileSchema = HorizontalDividerTileSchema(
        id = "child",
        events = null,
        style = StyleSchema.default(),
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE
    )

    val event: EventSchema = TriggerEventEventSchema(
        id = "child-event",
        trigger = OnClickEventTrigger,
        events = null,
        eventId = "target"
    )

    /** What [value] becomes on the wire: the [keys] of its JSON object, and what comes back from it. */
    class Wire<T>(val keys: Set<String>, val decoded: T)

    /** The wire name of each value of an enum, and what comes back from each name, in the same order. */
    class EnumWire<E>(val names: Map<E, String>, val decoded: List<E>)

    fun <T> roundTrip(serializer: KSerializer<T>, value: T): Wire<T> {
        val element = json.encodeToJsonElement(serializer, value)
        return Wire(element.jsonObject.keys, json.decodeFromJsonElement(serializer, element))
    }

    fun <T> decode(serializer: KSerializer<T>, text: String): T = json.decodeFromString(serializer, text)

    /** The wire of an enum that only travels inside [H], under the key `value`. */
    fun <E : Enum<E>, H> enumWire(holder: KSerializer<H>, wrap: (E) -> H, unwrap: (H) -> E, entries: List<E>): EnumWire<E> {
        val wire = entries.associateWith { json.encodeToJsonElement(holder, wrap(it)).jsonObject.getValue("value").jsonPrimitive.content }
        return EnumWire(wire, wire.values.map { unwrap(json.decodeFromString(holder, "{\"value\":\"$it\"}")) })
    }

    fun <E : Enum<E>> enumWire(serializer: KSerializer<E>, entries: List<E>): EnumWire<E> {
        val wire = entries.associateWith { json.encodeToJsonElement(serializer, it).jsonPrimitive.content }
        return EnumWire(wire, wire.values.map { json.decodeFromString(serializer, "\"$it\"") })
    }

    /** A schema whose fields are all optional: the value with none of them, and one with [some]. */
    class AllOptional<T>(private val serializer: KSerializer<T>, private val none: T, private val some: T) {

        /** What travels: the text of [none], and whether each of the two comes back as it was. */
        data class Sent(val none: String, val noneComesBack: Boolean, val someComesBack: Boolean)

        fun send() = Sent(
            none = json.encodeToString(serializer, none),
            noneComesBack = json.decodeFromString(serializer, "{}") == none,
            someComesBack = json.decodeFromString(serializer, json.encodeToString(serializer, some)) == some
        )

        override fun toString() = serializer.descriptor.serialName
    }

    /** What every [AllOptional] schema does. */
    val everythingComesBack = AllOptional.Sent(none = "{}", noneComesBack = true, someComesBack = true)
}
