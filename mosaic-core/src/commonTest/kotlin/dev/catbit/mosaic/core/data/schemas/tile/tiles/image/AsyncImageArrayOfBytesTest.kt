package dev.catbit.mosaic.core.data.schemas.tile.tiles.image

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class AsyncImageArrayOfBytesTest {

    private val serializer = AsyncImageTileSchema.Model.serializer()

    @Test
    fun theBytesTravelAsAnArrayOfNumbers() = testCase {
        val model: AsyncImageTileSchema.Model = given { AsyncImageTileSchema.Model.ArrayOfBytes(byteArrayOf(1, -2, 127)) }

        val encoded = whenever { Contract.json.encodeToString(serializer, model) }

        then {
            assertEquals("""{"type":"ArrayOfBytes","byteArray":[1,-2,127]}""", encoded)
            assertEquals(model, Contract.json.decodeFromString(serializer, encoded))
        }
    }

    @Test
    fun twoModelsAreEqualWhenTheirBytesAre() = testCase {
        val model = given { AsyncImageTileSchema.Model.ArrayOfBytes(byteArrayOf(1, 2, 3)) }
        val others = given {
            mapOf(
                "itself" to model,
                "the same bytes" to AsyncImageTileSchema.Model.ArrayOfBytes(byteArrayOf(1, 2, 3)),
                "other bytes" to AsyncImageTileSchema.Model.ArrayOfBytes(byteArrayOf(1, 2, 4)),
                "another kind of model" to AsyncImageTileSchema.Model.Url("https://example.com/a.png")
            )
        }

        val equal = whenever { others.filterValues { model == it && model.hashCode() == it.hashCode() } }

        then { assertEquals(setOf("itself", "the same bytes"), equal.keys) }
    }
}
