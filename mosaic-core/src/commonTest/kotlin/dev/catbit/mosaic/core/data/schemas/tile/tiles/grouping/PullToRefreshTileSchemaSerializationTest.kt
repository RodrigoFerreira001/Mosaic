package dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping

import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.IconTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class PullToRefreshTileSchemaSerializationTest {

    private val json = MosaicSerializer().json

    private val style = StyleSchema(
        size = SizeSchema(
            width = SizeSchema.Behavior.Horizontal.Wrap,
            height = SizeSchema.Behavior.Vertical.Wrap
        )
    )

    private fun tile(
        enabled: Boolean? = null,
        threshold: Int? = null,
        contentAlignment: AlignmentSchema.TwoDimensional? = null,
        indicator: TileSchema? = null
    ) = PullToRefreshTileSchema(
        id = "ptr", tiles = persistentListOf(), events = null, style = style, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        enabled = enabled, threshold = threshold, contentAlignment = contentAlignment, indicator = indicator
    )

    private fun encode(t: PullToRefreshTileSchema) = json.encodeToString(PullToRefreshTileSchema.serializer(), t)

    @Test
    fun anUntouchedTileEncodesNoneOfTheNewKeys() = testCase {
        val text = whenever { encode(tile()) }

        then { listOf("enabled", "threshold", "contentAlignment", "indicator").forEach { assertFalse(text.contains("\"$it\""), text) } }
    }

    @Test
    fun aTileWithEveryNewFieldRoundTrips() = testCase {
        val indicator = given {
            IconTileSchema(
                id = "spinner", events = null, style = style, searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE, icon = IconSchema(name = "refresh")
            )
        }

        val t = given { tile(false, 120, AlignmentSchema.TwoDimensional.Center, indicator) }

        val result = whenever { json.decodeFromString(PullToRefreshTileSchema.serializer(), encode(t)) }

        then { assertEquals(t, result) }
    }

    @Test
    fun aTileWithoutTheOptionalFieldsDecodes() = testCase {
        val before = given { """{"id":"ptr","tiles":[],"style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE"}""" }

        val decoded = whenever { json.decodeFromString(PullToRefreshTileSchema.serializer(), before) }

        then {
            assertNull(decoded.enabled)
            assertNull(decoded.threshold)
            assertNull(decoded.contentAlignment)
            assertNull(decoded.indicator)
        }
    }
}
