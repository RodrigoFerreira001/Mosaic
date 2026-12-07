package dev.catbit.mosaic.core.data.schemas.tile.tiles.badges

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.IconButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.IconTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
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
    fun untouchedTilesEncodeNoneOfTheNewKeys() {
        val b = json.encodeToString(BadgeTileSchema.serializer(), badge())
        val i = json.encodeToString(IconTileSchema.serializer(), icon())
        val ib = json.encodeToString(IconButtonTileSchema.serializer(), button())

        listOf("containerColor", "contentColor").forEach { assertFalse(b.contains("\"$it\""), b) }
        assertFalse(i.contains("\"badge\""), i)
        assertFalse(ib.contains("\"badge\""), ib)
    }

    @Test
    fun theBadgeColorsRoundTrip() {
        val t = badge(ColorSchema.Hex("#112233"), ColorSchema.Hex("#445566"))

        assertEquals(t, json.decodeFromString(BadgeTileSchema.serializer(), json.encodeToString(BadgeTileSchema.serializer(), t)))
    }

    @Test
    fun anIconAndAnIconButtonCarryTheirBadgeThroughTheRoundTrip() {
        val i = icon(badge())
        val ib = button(badge(ColorSchema.Hex("#112233")))

        assertEquals(i, json.decodeFromString(IconTileSchema.serializer(), json.encodeToString(IconTileSchema.serializer(), i)))
        assertEquals(ib, json.decodeFromString(IconButtonTileSchema.serializer(), json.encodeToString(IconButtonTileSchema.serializer(), ib)))
        assertEquals("badge", json.decodeFromString(IconTileSchema.serializer(), json.encodeToString(IconTileSchema.serializer(), i)).badge?.id)
    }

    @Test
    fun tilesWrittenBeforeTheFieldsStillDecode() {
        val common = """"style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE""""

        val b = json.decodeFromString(BadgeTileSchema.serializer(), """{"id":"b",$common}""")
        val i = json.decodeFromString(IconTileSchema.serializer(), """{"id":"i",$common,"icon":{"name":"mail"}}""")
        val ib = json.decodeFromString(IconButtonTileSchema.serializer(), """{"id":"ib",$common,"icon":{"name":"mail"},"enabled":true}""")

        listOf(b.containerColor, b.contentColor, i.badge, ib.badge).forEach { assertNull(it) }
    }
}
