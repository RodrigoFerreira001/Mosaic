package dev.catbit.mosaic.core.serialization

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.divider.HorizontalDividerTileSchema
import dev.catbit.mosaic.test.testCase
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
    fun aTileEncodedByItsRuntimeClassCarriesNoTypeDiscriminatorAndDecodesBackPolymorphically() = testCase {
        val element = whenever { serializer.encodeTileToJsonElement(divider).jsonObject }

        then {
            assertEquals("divider", element.getValue("id").jsonPrimitive.content)
            assertEquals(false, "type" in element)
            assertEquals(divider, serializer.decodeTileFromJsonElement(JsonObject(element + ("type" to JsonPrimitive("HorizontalDivider")))))
        }
    }

    @Test
    fun anEventEncodedByItsRuntimeClassDecodesBackPolymorphically() = testCase {
        val element = whenever { serializer.encodeEventToJsonElement(triggerEvent).jsonObject }

        then {
            assertEquals("target", element.getValue("eventId").jsonPrimitive.content)
            assertEquals(triggerEvent, serializer.decodeEventFromJsonElement(JsonObject(element + ("type" to JsonPrimitive("TriggerEvent")))))
        }
    }

    @Test
    fun explicitSerializersRoundTripThroughStringsAndTrees() = testCase {
        val (string, element) = whenever {
            serializer.encodeToString(PaddingSchema.serializer(), padding) to serializer.encodeToJsonElement(PaddingSchema.serializer(), padding)
        }

        then {
            assertEquals("""{"top":1,"end":2,"bottom":3,"start":4}""", string)
            assertEquals(serializer.parseToJsonElement(string), element)
            assertEquals(padding, serializer.decodeFromString(PaddingSchema.serializer(), string))
            assertEquals(padding, serializer.decodeFromJsonElement(PaddingSchema.serializer(), element))
        }
    }

    @Test
    fun reifiedOverloadsResolveTheSerializerFromTheType() = testCase {
        val string = whenever { serializer.encodeToString(padding) }

        then { assertEquals(padding, serializer.decodeFromString<PaddingSchema>(string)) }
    }
}
