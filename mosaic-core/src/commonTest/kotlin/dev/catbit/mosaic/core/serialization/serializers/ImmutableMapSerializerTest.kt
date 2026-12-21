package dev.catbit.mosaic.core.serialization.serializers

import dev.catbit.mosaic.core.serialization.MosaicSerializer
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
    fun aMapTravelsAsAJsonObjectAndComesBackImmutable() {
        val encoded = json.encodeToString(serializer, persistentMapOf("a" to 1, "b" to 2))

        assertEquals("""{"a":1,"b":2}""", encoded)
        val decoded = json.decodeFromString(serializer, encoded)
        assertIs<ImmutableMap<String, Int>>(decoded)
        assertEquals(mapOf("a" to 1, "b" to 2), decoded)
    }

    @Test
    fun itDescribesItselfAsAMap() {
        assertEquals(kotlinx.serialization.descriptors.StructureKind.MAP, serializer.descriptor.kind)
    }
}
