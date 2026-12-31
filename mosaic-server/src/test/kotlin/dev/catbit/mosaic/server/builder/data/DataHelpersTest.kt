package dev.catbit.mosaic.server.builder.data

import dev.catbit.mosaic.core.data.schemas.event.data.AccessModeSchema
import dev.catbit.mosaic.core.data.schemas.event.data.DataSourceSchema
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals

class DataHelpersTest {

    @Test
    fun everyDataSourceHelperBuildsItsSource() = testCase {
        val values = whenever {
            listOf<Pair<Any?, Any?>>(
                inlineData(mapOf("name" to "Ana", "age" to null)) to DataSourceSchema.Inline(mapOf("name" to "Ana", "age" to null)),
                inlineData("name" to "Ana", "age" to null) to DataSourceSchema.Inline(mapOf("name" to "Ana", "age" to null)),
                applicationPlainData() to DataSourceSchema.ApplicationPlainData,
                applicationSegmentedData("cart") to DataSourceSchema.ApplicationSegmentedData("cart"),
                plainDataBase() to DataSourceSchema.PlainDataBase,
                segmentedDataBase("orders") to DataSourceSchema.SegmentedDataBase("orders"),
                screenNavigationData() to DataSourceSchema.ScreenNavigationData,
                screenPlainData() to DataSourceSchema.ScreenPlainData,
                screenSegmentedData("form") to DataSourceSchema.ScreenSegmentedData("form"),
                tile("email", "text") to DataSourceSchema.Tile(tileId = "email", dataKey = "text")
            )
        }

        then { values.forEach { (built, expected) -> assertEquals(expected, built) } }
    }

    @Test
    fun aBatchReadNeitherAllowsMissingDataNorUnwrapsByDefault() = testCase {
        val result = whenever { batchAccessMode(listOf("a", "b")) }

        then {
            assertEquals(AccessModeSchema.Batch(dataIds = persistentListOf("a", "b"), allowMissingData = false, unwrapValuesToList = false), result)
        }
    }

    @Test
    fun everyAccessModeHelperBuildsItsMode() = testCase {
        val results = whenever {
            listOf(
                fullAccessMode(),
                singleAccessMode("token"),
                batchAccessMode(listOf("a"), allowMissingData = true),
                batchAccessMode(listOf("a"), unwrapValuesToList = true)
            )
        }

        then {
            assertEquals(
                listOf(
                    AccessModeSchema.Full,
                    AccessModeSchema.Single("token"),
                    AccessModeSchema.Batch(dataIds = persistentListOf("a"), allowMissingData = true, unwrapValuesToList = false),
                    AccessModeSchema.Batch(dataIds = persistentListOf("a"), allowMissingData = false, unwrapValuesToList = true)
                ),
                results
            )
        }
    }
}
