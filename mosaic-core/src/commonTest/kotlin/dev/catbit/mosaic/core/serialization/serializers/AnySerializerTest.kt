package dev.catbit.mosaic.core.serialization.serializers

import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.failureOf
import dev.catbit.mosaic.test.testCase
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
import kotlin.test.assertIs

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
    fun inJsonAPayloadIsEmbeddedAsItsStructure() = testCase {
        val payload = given { mapOf("name" to "Ana", "tags" to listOf("a", "b"), "age" to 30) }

        val encoded = whenever { json.encodeToString(AnySerializer, payload) }

        then {
            assertEquals("""{"name":"Ana","tags":["a","b"],"age":30}""", encoded)
            assertEquals(payload, json.decodeFromString(AnySerializer, encoded))
        }
    }

    @Test
    fun inJsonANullPayloadIsRejected() = testCase {
        val failure = whenever { failureOf { json.decodeFromString(AnySerializer, "null") } }

        then { assertIs<SerializationException>(failure) }
    }

    @Test
    fun inAnotherFormatThePayloadTravelsAsOneJsonString() = testCase {
        val encoder = given { StringEncoder() }

        whenever { AnySerializer.serialize(encoder, mapOf("a" to 1)) }

        then {
            assertEquals("""{"a":1}""", encoder.written)
            assertEquals(mapOf("a" to 1), AnySerializer.deserialize(StringDecoder("""{"a":1}""")))
        }
    }

    @Test
    fun inAnotherFormatANullPayloadIsRejected() = testCase {
        val failure = whenever { failureOf { AnySerializer.deserialize(StringDecoder("null")) } }

        then { assertIs<SerializationException>(failure) }
    }
}
