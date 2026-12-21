package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ColorMatrixTest {

    private val values = List(20) { it * 0.5f }

    @Test
    fun aMatrixOfTwentyValuesTravelsUnderColorMatrix() {
        val matrix: ColorFilterSchema = ColorFilterSchema.ColorMatrix(values)

        val encoded = Contract.json.encodeToString(ColorFilterSchema.serializer(), matrix)

        assertEquals("""{"type":"colorMatrix","values":[${values.joinToString(",")}]}""", encoded)
        assertEquals(matrix, Contract.json.decodeFromString(ColorFilterSchema.serializer(), encoded))
    }

    @Test
    fun aMatrixWithoutExactlyTwentyValuesIsRejected() {
        val error = assertFailsWith<IllegalArgumentException> { ColorFilterSchema.ColorMatrix(List(19) { 0f }) }
        assertEquals("A color matrix needs exactly 20 values, got 19", error.message)

        assertFailsWith<IllegalArgumentException> {
            Contract.json.decodeFromString(ColorFilterSchema.serializer(), """{"type":"colorMatrix","values":[${List(21) { 0 }.joinToString(",")}]}""")
        }
    }
}
