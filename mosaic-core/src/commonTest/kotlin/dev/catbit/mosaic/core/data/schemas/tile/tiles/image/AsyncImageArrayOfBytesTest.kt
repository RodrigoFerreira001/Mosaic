package dev.catbit.mosaic.core.data.schemas.tile.tiles.image

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class AsyncImageArrayOfBytesTest {

    private val serializer = AsyncImageTileSchema.Model.serializer()

    @Test
    fun theBytesTravelAsAnArrayOfNumbers() {
        val model: AsyncImageTileSchema.Model = AsyncImageTileSchema.Model.ArrayOfBytes(byteArrayOf(1, -2, 127))

        val encoded = Contract.json.encodeToString(serializer, model)

        assertEquals("""{"type":"ArrayOfBytes","byteArray":[1,-2,127]}""", encoded)
        assertEquals(model, Contract.json.decodeFromString(serializer, encoded))
    }

    @Test
    fun twoModelsAreEqualWhenTheirBytesAre() {
        val first = AsyncImageTileSchema.Model.ArrayOfBytes(byteArrayOf(1, 2, 3))
        val same = AsyncImageTileSchema.Model.ArrayOfBytes(byteArrayOf(1, 2, 3))
        val other = AsyncImageTileSchema.Model.ArrayOfBytes(byteArrayOf(1, 2, 4))

        assertEquals(first, first)
        assertEquals(first, same)
        assertEquals(first.hashCode(), same.hashCode())
        assertNotEquals(first, other)
        assertNotEquals<Any>(first, AsyncImageTileSchema.Model.Url("https://example.com/a.png"))
    }
}
