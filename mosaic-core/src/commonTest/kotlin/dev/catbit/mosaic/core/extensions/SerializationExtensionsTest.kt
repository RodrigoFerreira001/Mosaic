package dev.catbit.mosaic.core.extensions

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.divider.HorizontalDividerTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.failureOf
import dev.catbit.mosaic.test.testCase
import kotlinx.serialization.ExperimentalSerializationApi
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
import kotlin.test.assertIs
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
    fun jsonNullBecomesNull() = testCase {
        val value = whenever { JsonNull.toAny() }

        then { assertNull(value) }
    }

    @Test
    fun aQuotedStringStaysAStringEvenWhenItLooksLikeANumber() = testCase {
        val values = whenever { listOf("12", "true").map { JsonPrimitive(it).toAny() } }

        then { assertEquals(listOf("12", "true"), values) }
    }

    @Test
    fun unquotedPrimitivesBecomeBooleanThenIntThenLongThenDouble() = testCase {
        val numbers = given { listOf(JsonPrimitive(true), JsonPrimitive(42), JsonPrimitive(3_000_000_000L), JsonPrimitive(1.5)) }

        val values = whenever { numbers.map { it.toAny() } }

        then { assertEquals(listOf<Any?>(true, 42, 3_000_000_000L, 1.5), values) }
    }

    @Test
    fun anUnquotedLiteralThatIsNoNumberNorBooleanKeepsItsRawContent() = testCase {
        val value = whenever { JsonUnquotedLiteral("abc").toAny() }

        then { assertEquals("abc", value) }
    }

    @Test
    fun arraysAndObjectsBecomeListsAndMapsRecursively() = testCase {
        val element = given {
            JsonObject(
                mapOf(
                    "list" to JsonArray(listOf(JsonPrimitive(1), JsonPrimitive("a"), JsonNull)),
                    "nested" to JsonObject(mapOf("flag" to JsonPrimitive(false)))
                )
            )
        }

        val result = whenever { element.toAny() }

        then { assertEquals(mapOf("list" to listOf(1, "a", null), "nested" to mapOf("flag" to false)), result) }
    }

    @Test
    fun primitivesAndJsonElementsConvertDirectly() = testCase {
        val values = given {
            mapOf(
                null to JsonNull, "x" to JsonPrimitive("x"), 7 to JsonPrimitive(7), 2.5 to JsonPrimitive(2.5), false to JsonPrimitive(false),
                JsonObject(mapOf("a" to JsonPrimitive(1))) to JsonObject(mapOf("a" to JsonPrimitive(1)))
            )
        }

        forEachCase(values) { (value, expected) ->
            val element = whenever { value.toJsonElement() }

            then { assertEquals(expected, element) }
        }
    }

    @Test
    fun mapsUseTheStringFormOfTheirKeys() = testCase {
        val element = whenever { mapOf(1 to "one", "key" to null).toJsonElement() }

        then { assertEquals(JsonObject(mapOf("1" to JsonPrimitive("one"), "key" to JsonNull)), element) }
    }

    @Test
    fun iterablesAndArraysBecomeJsonArrays() = testCase {
        forEachCase(listOf(listOf(1, "b"), setOf(1, "b"), arrayOf<Any>(1, "b"))) { values ->
            val element = whenever { values.toJsonElement() }

            then { assertEquals(JsonArray(listOf(JsonPrimitive(1), JsonPrimitive("b"))), element) }
        }
    }

    @Test
    fun pairsAndTriplesBecomeObjectsWithNamedSlots() = testCase {
        val elements = whenever { listOf(("a" to 2).toJsonElement(), Triple(1, null, true).toJsonElement()) }

        then {
            assertEquals(
                listOf(
                    JsonObject(mapOf("first" to JsonPrimitive("a"), "second" to JsonPrimitive(2))),
                    JsonObject(mapOf("first" to JsonPrimitive(1), "second" to JsonNull, "third" to JsonPrimitive(true)))
                ),
                elements
            )
        }
    }

    @Test
    fun aTypeRegisteredPolymorphicallyIsEncodedWithItsTypeDiscriminator() = testCase {
        val element = whenever { divider.toJsonElement(MosaicSerializer().json).jsonObject }

        then {
            assertEquals("HorizontalDivider", element.getValue("type").jsonPrimitive.content)
            assertEquals("divider", element.getValue("id").jsonPrimitive.content)
            assertEquals(2, element.getValue("thickness").jsonPrimitive.content.toInt())
        }
    }

    @Test
    fun aSerializableTypeNotRegisteredPolymorphicallyUsesItsOwnSerializer() = testCase {
        val element = whenever { PaddingSchema(top = 1, end = 2, bottom = 3, start = 4).toJsonElement(MosaicSerializer().json) }

        then {
            assertEquals(
                JsonObject(mapOf("top" to JsonPrimitive(1), "end" to JsonPrimitive(2), "bottom" to JsonPrimitive(3), "start" to JsonPrimitive(4))),
                element
            )
        }
    }

    @Test
    fun withoutAJsonOnlyTheValuesOwnSerializerIsTried() = testCase {
        val element = whenever { ColorSchema.Hex("#FF0000").toJsonElement() }

        then { assertEquals(JsonObject(mapOf("value" to JsonPrimitive("#FF0000"))), element) }
    }

    @Test
    fun aModuleWithContextualAndDefaultRegistrationsStillResolvesThePolymorphicBase() = testCase {
        val json = given {
            Json {
                serializersModule = SerializersModule {
                    contextual(String.serializer())
                    polymorphic(TileSchema::class) {
                        subclass(HorizontalDividerTileSchema::class, HorizontalDividerTileSchema.serializer())
                        defaultDeserializer { null }
                    }
                    polymorphicDefaultSerializer(TileSchema::class) { null }
                }
            }
        }

        val result = whenever { divider.toJsonElement(json).jsonObject.getValue("type").jsonPrimitive.content }

        then { assertEquals("HorizontalDivider", result) }
    }

    @Test
    fun aValueWithNoSerializerIsRejected() = testCase {
        val failure = whenever { failureOf { Unserializable().toJsonElement(MosaicSerializer().json) } }

        then { assertTrue("Cannot safely serialize type" in assertIs<SerializationException>(failure).message.orEmpty(), failure.message) }
    }
}
