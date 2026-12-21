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
import kotlin.test.assertEquals

/**
 * Assertions for the wire contract of a schema: the JSON keys a value travels under, that it comes
 * back equal, which defaults fill the fields a payload leaves out, and the wire name of each enum
 * value. Every check goes through [MosaicSerializer.json], the configuration server and client use.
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

    fun <T> assertRoundTrip(serializer: KSerializer<T>, value: T, vararg keys: String) {
        val element = json.encodeToJsonElement(serializer, value)
        assertEquals(keys.toSet(), element.jsonObject.keys, "wire keys")
        assertEquals(value, json.decodeFromJsonElement(serializer, element))
    }

    fun <T> assertDecodes(serializer: KSerializer<T>, expected: T, text: String) {
        assertEquals(expected, json.decodeFromString(serializer, text))
    }

    fun <E : Enum<E>, H> assertEnumWire(
        holder: KSerializer<H>,
        wrap: (E) -> H,
        unwrap: (H) -> E,
        entries: List<E>,
        vararg wire: Pair<E, String>
    ) {
        assertEquals(entries.toSet(), wire.map { it.first }.toSet(), "every entry has its wire name")
        wire.forEach { (value, name) ->
            assertEquals("{\"value\":\"$name\"}", json.encodeToString(holder, wrap(value)))
            assertEquals(value, unwrap(json.decodeFromString(holder, "{\"value\":\"$name\"}")))
        }
    }

    fun <E : Enum<E>> assertEnumWire(serializer: KSerializer<E>, entries: List<E>, vararg wire: Pair<E, String>) {
        assertEquals(entries.toSet(), wire.map { it.first }.toSet(), "every entry has its wire name")
        wire.forEach { (value, name) ->
            assertEquals("\"$name\"", json.encodeToString(serializer, value))
            assertEquals(value, json.decodeFromString(serializer, "\"$name\""))
        }
    }
}
