package dev.catbit.mosaic.client.test.support

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.descriptors.PolymorphicKind
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.SerialKind
import kotlinx.serialization.descriptors.StructureKind
import kotlinx.serialization.descriptors.elementDescriptors
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject

/**
 * Makes the smallest value of any schema from its serializer alone, so a test can go through every registered tile or event.
 * Its `events` hold [event], any other list of events holds another one, and its tiles are [tile].
 */
@OptIn(ExperimentalSerializationApi::class)
class SchemaSamples(private val event: EventSchema, private val tile: TileSchema) {

    private val serializer = MosaicSerializer()

    private fun encoded(event: EventSchema) = serializer.encodeToJsonElement(PolymorphicSerializer(EventSchema::class), event)

    fun <T> of(schema: KSerializer<T>): T = serializer.decodeFromJsonElement(schema, schema.descriptor.smallest())

    /** The first subtype of a sealed type with no field of the sealed type, like a condition that is not made of others. */
    private fun SerialDescriptor.subtypeWithoutItself() = elementDescriptors.last().elementDescriptors.first { subtype ->
        subtype.elementDescriptors.none { field -> field.serialName == serialName || field.elementDescriptors.any { it.serialName == serialName } }
    }

    private fun SerialDescriptor.smallest(): JsonElement = when {
        "<EventSchema>" in serialName -> encoded(triggerEvent("other", "any"))
        "<TileSchema>" in serialName -> serializer.encodeToJsonElement(PolymorphicSerializer(TileSchema::class), tile)
        "<EventTrigger>" in serialName -> encoded(event).jsonObject.getValue("trigger")
        kind == PolymorphicKind.SEALED -> subtypeWithoutItself().let { subtype ->
            JsonObject(mapOf("type" to JsonPrimitive(subtype.serialName)) + subtype.smallest().jsonObject)
        }
        kind == StructureKind.CLASS || kind == StructureKind.OBJECT -> JsonObject(
            (0 until elementsCount).filter { getElementName(it) in listOf("events", "tiles") || !isElementOptional(it) }.associate {
                val element = getElementDescriptor(it)
                getElementName(it) to when {
                    getElementName(it) == "events" -> JsonArray(listOf(encoded(event)))
                    element.isNullable && element.kind != StructureKind.LIST -> JsonNull
                    else -> element.smallest()
                }
            }
        )
        kind == StructureKind.LIST -> JsonArray(listOf(getElementDescriptor(0).smallest()))
        kind == StructureKind.MAP -> JsonObject(emptyMap())
        kind == SerialKind.ENUM -> JsonPrimitive(getElementName(0))
        kind == PrimitiveKind.STRING -> JsonPrimitive("text")
        kind == PrimitiveKind.BOOLEAN -> JsonPrimitive(true)
        kind is PrimitiveKind -> JsonPrimitive(1)
        else -> JsonPrimitive("any")
    }
}
