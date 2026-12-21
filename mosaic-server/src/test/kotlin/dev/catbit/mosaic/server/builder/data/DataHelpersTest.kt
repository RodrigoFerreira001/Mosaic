package dev.catbit.mosaic.server.builder.data

import dev.catbit.mosaic.core.data.schemas.event.data.AccessModeSchema
import dev.catbit.mosaic.core.data.schemas.event.data.DataSourceSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals

class DataHelpersTest {

    @Test
    fun everyDataSourceHelperBuildsItsSource() {
        listOf(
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
        ).forEach { (built, expected) -> assertEquals<DataSourceSchema>(expected, built) }
    }

    @Test
    fun aBatchReadNeitherAllowsMissingDataNorUnwrapsByDefault() {
        assertEquals(
            AccessModeSchema.Batch(dataIds = persistentListOf("a", "b"), allowMissingData = false, unwrapValuesToList = false),
            batchAccessMode(listOf("a", "b"))
        )
    }

    @Test
    fun everyAccessModeHelperBuildsItsMode() {
        assertEquals(AccessModeSchema.Full, fullAccessMode())
        assertEquals(AccessModeSchema.Single("token"), singleAccessMode("token"))
        assertEquals(
            AccessModeSchema.Batch(dataIds = persistentListOf("a"), allowMissingData = true, unwrapValuesToList = false),
            batchAccessMode(listOf("a"), allowMissingData = true)
        )
        assertEquals(
            AccessModeSchema.Batch(dataIds = persistentListOf("a"), allowMissingData = false, unwrapValuesToList = true),
            batchAccessMode(listOf("a"), unwrapValuesToList = true)
        )
    }
}
