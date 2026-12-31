package dev.catbit.mosaic.core.data.schemas.tile.tiles.badges

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.IconButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.IconTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class BadgeAndBadgeSlotSerializationTest {

    private val json = MosaicSerializer().json

    private val style = StyleSchema(
        size = SizeSchema(SizeSchema.Behavior.Horizontal.Wrap, SizeSchema.Behavior.Vertical.Wrap)
    )

    private fun badge(container: ColorSchema? = null, content: ColorSchema? = null) = BadgeTileSchema(
        id = "badge", events = null, style = style, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, content = "3", containerColor = container, contentColor = content
    )

    private fun icon(badge: TileSchema? = null) = IconTileSchema(
        id = "icon", events = null, style = style, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, icon = IconSchema(name = "mail"), badge = badge
    )

    private fun button(badge: TileSchema? = null) = IconButtonTileSchema(
        id = "button", events = null, style = style, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, icon = IconSchema(name = "mail"), enabled = true, badge = badge
    )

    @Test
    fun untouchedTilesEncodeNoneOfTheNewKeys() = testCase {
        val b = given { json.encodeToString(BadgeTileSchema.serializer(), badge()) }
        val i = given { json.encodeToString(IconTileSchema.serializer(), icon()) }

        val ib = whenever { json.encodeToString(IconButtonTileSchema.serializer(), button()) }

        then {
            listOf("containerColor", "contentColor").forEach { assertFalse(b.contains("\"$it\""), b) }
            assertFalse(i.contains("\"badge\""), i)
            assertFalse(ib.contains("\"badge\""), ib)
        }
    }

    @Test
    fun theBadgeColorsRoundTrip() = testCase {
        val t = given { badge(ColorSchema.Hex("#112233"), ColorSchema.Hex("#445566")) }

        val result = whenever { json.decodeFromString(BadgeTileSchema.serializer(), json.encodeToString(BadgeTileSchema.serializer(), t)) }

        then { assertEquals(t, result) }
    }

    @Test
    fun anIconAndAnIconButtonCarryTheirBadgeThroughTheRoundTrip() = testCase {
        val i = given { icon(badge()) }

        val ib = given { button(badge(ColorSchema.Hex("#112233"))) }

        val results = whenever {
            listOf(
                json.decodeFromString(IconTileSchema.serializer(), json.encodeToString(IconTileSchema.serializer(), i)),
                json.decodeFromString(IconButtonTileSchema.serializer(), json.encodeToString(IconButtonTileSchema.serializer(), ib)),
                json.decodeFromString(IconTileSchema.serializer(), json.encodeToString(IconTileSchema.serializer(), i)).badge?.id
            )
        }

        then { assertEquals(listOf(i, ib, "badge"), results) }
    }

    @Test
    fun tilesWithoutTheOptionalFieldsDecode() = testCase {
        val common = given { """"style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE"""" }
        val b = given { json.decodeFromString(BadgeTileSchema.serializer(), """{"id":"b",$common}""") }
        val i = given { json.decodeFromString(IconTileSchema.serializer(), """{"id":"i",$common,"icon":{"name":"mail"}}""") }

        val ib = whenever { json.decodeFromString(IconButtonTileSchema.serializer(), """{"id":"ib",$common,"icon":{"name":"mail"},"enabled":true}""") }

        then { listOf(b.containerColor, b.contentColor, i.badge, ib.badge).forEach { assertNull(it) } }
    }
}
