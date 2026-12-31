package dev.catbit.mosaic.core.serialization.serializers

import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.serialization.builtins.serializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class ImmutableMapSerializerTest {

    private val json = MosaicSerializer().json
    private val serializer = ImmutableMapSerializer(String.serializer(), Int.serializer())

    @Test
    fun aMapTravelsAsAJsonObjectAndComesBackImmutable() = testCase {
        val encoded = given { """{"a":1,"b":2}""" }

        val (text, decoded) = whenever { json.encodeToString(serializer, persistentMapOf("a" to 1, "b" to 2)) to json.decodeFromString(serializer, encoded) }

        then {
            assertEquals(encoded, text)
            assertIs<ImmutableMap<String, Int>>(decoded)
            assertEquals(mapOf("a" to 1, "b" to 2), decoded)
        }
    }

    @Test
    fun itDescribesItselfAsAMap() = testCase {
        val kind = whenever { serializer.descriptor.kind }

        then { assertEquals(kotlinx.serialization.descriptors.StructureKind.MAP, kind) }
    }
}
