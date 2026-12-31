package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.failureOf
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertIs

class ColorMatrixTest {

    private val values = List(20) { it * 0.5f }

    @Test
    fun aMatrixOfTwentyValuesTravelsUnderColorMatrix() = testCase {
        val matrix: ColorFilterSchema = given { ColorFilterSchema.ColorMatrix(values) }

        val encoded = whenever { Contract.json.encodeToString(ColorFilterSchema.serializer(), matrix) }

        then {
            assertEquals("""{"type":"colorMatrix","values":[${values.joinToString(",")}]}""", encoded)
            assertEquals(matrix, Contract.json.decodeFromString(ColorFilterSchema.serializer(), encoded))
        }
    }

    @Test
    fun aMatrixWithoutExactlyTwentyValuesIsRejected() = testCase {
        forEachCase(listOf(0, 19, 21)) { size ->
            val failures = whenever {
                listOf(
                    failureOf { ColorFilterSchema.ColorMatrix(List(size) { 0f }) },
                    failureOf { Contract.decode(ColorFilterSchema.serializer(), """{"type":"colorMatrix","values":[${List(size) { 0 }.joinToString(",")}]}""") }
                )
            }

            then {
                failures.forEach { failure ->
                    assertContains(assertIs<IllegalArgumentException>(failure).message.orEmpty(), "A color matrix needs exactly 20 values, got $size")
                }
            }
        }
    }
}
