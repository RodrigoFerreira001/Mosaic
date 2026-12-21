package dev.catbit.mosaic.core.serialization

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.divider.HorizontalDividerTileSchema
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals

class MosaicSerializerTest {

    private val serializer = MosaicSerializer()

    private val divider: TileSchema = HorizontalDividerTileSchema(
        id = "divider",
        events = null,
        style = StyleSchema(size = SizeSchema(SizeSchema.Behavior.Horizontal.Wrap, SizeSchema.Behavior.Vertical.Wrap)),
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE
    )

    private val triggerEvent: EventSchema = TriggerEventEventSchema(
        id = "fire",
        trigger = OnClickEventTrigger,
        events = null,
        eventId = "target"
    )

    private val padding = PaddingSchema(top = 1, end = 2, bottom = 3, start = 4)

    @Test
    fun aTileEncodedByItsRuntimeClassCarriesNoTypeDiscriminatorAndDecodesBackPolymorphically() {
        val element = serializer.encodeTileToJsonElement(divider).jsonObject

        assertEquals("divider", element.getValue("id").jsonPrimitive.content)
        assertEquals(false, "type" in element)
        val tagged = JsonObject(element + ("type" to JsonPrimitive("HorizontalDivider")))
        assertEquals(divider, serializer.decodeTileFromJsonElement(tagged))
    }

    @Test
    fun anEventEncodedByItsRuntimeClassDecodesBackPolymorphically() {
        val element = serializer.encodeEventToJsonElement(triggerEvent).jsonObject

        assertEquals("target", element.getValue("eventId").jsonPrimitive.content)
        val tagged = JsonObject(element + ("type" to JsonPrimitive("TriggerEvent")))
        assertEquals(triggerEvent, serializer.decodeEventFromJsonElement(tagged))
    }

    @Test
    fun explicitSerializersRoundTripThroughStringsAndTrees() {
        val string = serializer.encodeToString(PaddingSchema.serializer(), padding)
        assertEquals("""{"top":1,"end":2,"bottom":3,"start":4}""", string)
        assertEquals(padding, serializer.decodeFromString(PaddingSchema.serializer(), string))

        val element = serializer.encodeToJsonElement(PaddingSchema.serializer(), padding)
        assertEquals(serializer.parseToJsonElement(string), element)
        assertEquals(padding, serializer.decodeFromJsonElement(PaddingSchema.serializer(), element))
    }

    @Test
    fun reifiedOverloadsResolveTheSerializerFromTheType() {
        val string = serializer.encodeToString(padding)

        assertEquals(padding, serializer.decodeFromString<PaddingSchema>(string))
    }
}
