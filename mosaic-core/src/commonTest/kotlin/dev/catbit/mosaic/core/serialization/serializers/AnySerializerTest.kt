package dev.catbit.mosaic.core.serialization.serializers

import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.AbstractDecoder
import kotlinx.serialization.encoding.AbstractEncoder
import kotlinx.serialization.encoding.CompositeDecoder
import kotlinx.serialization.modules.EmptySerializersModule
import kotlinx.serialization.modules.SerializersModule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@OptIn(ExperimentalSerializationApi::class)
class AnySerializerTest {

    private val json = MosaicSerializer().json

    private class StringEncoder : AbstractEncoder() {
        override val serializersModule: SerializersModule = EmptySerializersModule()
        var written: String? = null
        override fun encodeString(value: String) {
            written = value
        }
    }

    private class StringDecoder(private val value: String) : AbstractDecoder() {
        override val serializersModule: SerializersModule = EmptySerializersModule()
        override fun decodeElementIndex(descriptor: SerialDescriptor) = CompositeDecoder.DECODE_DONE
        override fun decodeString() = value
    }

    @Test
    fun inJsonAPayloadIsEmbeddedAsItsStructure() {
        val payload = mapOf("name" to "Ana", "tags" to listOf("a", "b"), "age" to 30)

        val encoded = json.encodeToString(AnySerializer, payload)

        assertEquals("""{"name":"Ana","tags":["a","b"],"age":30}""", encoded)
        assertEquals(payload, json.decodeFromString(AnySerializer, encoded))
    }

    @Test
    fun inJsonANullPayloadIsRejected() {
        assertFailsWith<SerializationException> { json.decodeFromString(AnySerializer, "null") }
    }

    @Test
    fun inAnotherFormatThePayloadTravelsAsOneJsonString() {
        val encoder = StringEncoder()

        AnySerializer.serialize(encoder, mapOf("a" to 1))

        assertEquals("""{"a":1}""", encoder.written)
        assertEquals(mapOf("a" to 1), AnySerializer.deserialize(StringDecoder("""{"a":1}""")))
    }

    @Test
    fun inAnotherFormatANullPayloadIsRejected() {
        assertFailsWith<SerializationException> { AnySerializer.deserialize(StringDecoder("null")) }
    }
}
