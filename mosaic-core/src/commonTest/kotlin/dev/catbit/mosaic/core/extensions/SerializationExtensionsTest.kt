package dev.catbit.mosaic.core.extensions

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.divider.HorizontalDividerTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.JsonUnquotedLiteral
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.contextual
import kotlinx.serialization.modules.polymorphic
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalSerializationApi::class)
class SerializationExtensionsTest {

    private val style = StyleSchema(size = SizeSchema(SizeSchema.Behavior.Horizontal.Wrap, SizeSchema.Behavior.Vertical.Wrap))

    private val divider = HorizontalDividerTileSchema(
        id = "divider",
        events = null,
        style = style,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        thickness = 2
    )

    private class Unserializable

    @Test
    fun jsonNullBecomesNull() {
        assertNull(JsonNull.toAny())
    }

    @Test
    fun aQuotedStringStaysAStringEvenWhenItLooksLikeANumber() {
        assertEquals("12", JsonPrimitive("12").toAny())
        assertEquals("true", JsonPrimitive("true").toAny())
    }

    @Test
    fun unquotedPrimitivesBecomeBooleanThenIntThenLongThenDouble() {
        assertEquals(true, JsonPrimitive(true).toAny())
        assertEquals(42, JsonPrimitive(42).toAny())
        assertEquals(3_000_000_000L, JsonPrimitive(3_000_000_000L).toAny())
        assertEquals(1.5, JsonPrimitive(1.5).toAny())
    }

    @Test
    fun anUnquotedLiteralThatIsNoNumberNorBooleanKeepsItsRawContent() {
        assertEquals("abc", JsonUnquotedLiteral("abc").toAny())
    }

    @Test
    fun arraysAndObjectsBecomeListsAndMapsRecursively() {
        val element = JsonObject(
            mapOf(
                "list" to JsonArray(listOf(JsonPrimitive(1), JsonPrimitive("a"), JsonNull)),
                "nested" to JsonObject(mapOf("flag" to JsonPrimitive(false)))
            )
        )

        assertEquals(mapOf("list" to listOf(1, "a", null), "nested" to mapOf("flag" to false)), element.toAny())
    }

    @Test
    fun primitivesAndJsonElementsConvertDirectly() {
        assertEquals(JsonNull, null.toJsonElement())
        assertEquals(JsonPrimitive("x"), "x".toJsonElement())
        assertEquals(JsonPrimitive(7), 7.toJsonElement())
        assertEquals(JsonPrimitive(2.5), 2.5.toJsonElement())
        assertEquals(JsonPrimitive(false), false.toJsonElement())
        val element = JsonObject(mapOf("a" to JsonPrimitive(1)))
        assertEquals(element, element.toJsonElement())
    }

    @Test
    fun mapsUseTheStringFormOfTheirKeys() {
        assertEquals(
            JsonObject(mapOf("1" to JsonPrimitive("one"), "key" to JsonNull)),
            mapOf(1 to "one", "key" to null).toJsonElement()
        )
    }

    @Test
    fun iterablesAndArraysBecomeJsonArrays() {
        val expected = JsonArray(listOf(JsonPrimitive(1), JsonPrimitive("b")))
        assertEquals(expected, listOf(1, "b").toJsonElement())
        assertEquals(expected, setOf(1, "b").toJsonElement())
        assertEquals(expected, arrayOf<Any>(1, "b").toJsonElement())
    }

    @Test
    fun pairsAndTriplesBecomeObjectsWithNamedSlots() {
        assertEquals(
            JsonObject(mapOf("first" to JsonPrimitive("a"), "second" to JsonPrimitive(2))),
            ("a" to 2).toJsonElement()
        )
        assertEquals(
            JsonObject(mapOf("first" to JsonPrimitive(1), "second" to JsonNull, "third" to JsonPrimitive(true))),
            Triple(1, null, true).toJsonElement()
        )
    }

    @Test
    fun aTypeRegisteredPolymorphicallyIsEncodedWithItsTypeDiscriminator() {
        val element = divider.toJsonElement(MosaicSerializer().json).jsonObject

        assertEquals("HorizontalDivider", element.getValue("type").jsonPrimitive.content)
        assertEquals("divider", element.getValue("id").jsonPrimitive.content)
        assertEquals(2, element.getValue("thickness").jsonPrimitive.content.toInt())
    }

    @Test
    fun aSerializableTypeNotRegisteredPolymorphicallyUsesItsOwnSerializer() {
        val element = PaddingSchema(top = 1, end = 2, bottom = 3, start = 4).toJsonElement(MosaicSerializer().json)

        assertEquals(
            JsonObject(mapOf("top" to JsonPrimitive(1), "end" to JsonPrimitive(2), "bottom" to JsonPrimitive(3), "start" to JsonPrimitive(4))),
            element
        )
    }

    @Test
    fun withoutAJsonOnlyTheValuesOwnSerializerIsTried() {
        val element = ColorSchema.Hex("#FF0000").toJsonElement().jsonObject

        assertEquals("#FF0000", element.getValue("value").jsonPrimitive.content)
        assertTrue("type" !in element)
    }

    @Test
    fun aModuleWithContextualAndDefaultRegistrationsStillResolvesThePolymorphicBase() {
        val json = Json {
            serializersModule = SerializersModule {
                contextual(String.serializer())
                polymorphic(TileSchema::class) {
                    subclass(HorizontalDividerTileSchema::class, HorizontalDividerTileSchema.serializer())
                    defaultDeserializer { null }
                }
                polymorphicDefaultSerializer(TileSchema::class) { null }
            }
        }

        assertEquals("HorizontalDivider", divider.toJsonElement(json).jsonObject.getValue("type").jsonPrimitive.content)
    }

    @Test
    fun aValueWithNoSerializerIsRejected() {
        val error = assertFailsWith<SerializationException> { Unserializable().toJsonElement(MosaicSerializer().json) }

        assertTrue(error.message!!.contains("Cannot safely serialize type"), error.message)
    }
}
