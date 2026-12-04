package dev.catbit.mosaic.core.data.schemas.tile.tiles.chips

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ChipColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ChipElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FilterChipColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.InputChipColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SelectableChipElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.IconTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull

class ChipTileSchemasSerializationTest {

    private val serializer = MosaicSerializer()
    private val json = serializer.json

    private val style = StyleSchema(
        size = SizeSchema(
            width = SizeSchema.Behavior.Horizontal.Wrap,
            height = SizeSchema.Behavior.Vertical.Wrap
        )
    )

    private val shape = ShapeSchema.Theme(ShapeSchema.Theme.Shape.SMALL)
    private val border = BorderStrokeSchema(ColorSchema.Hex("#FF0000"), 2)
    private val arrangement = ArrangementSchema.Horizontal.SpacedBy(8, AlignmentSchema.Horizontal.Start)
    private val padding = PaddingSchema(top = 4, end = 16, bottom = 4, start = 16)
    private val red = ColorSchema.Hex("#FF0000")
    private val newKeys = listOf("shape", "colors", "elevation", "border", "horizontalArrangement", "contentPadding", "avatar")

    private fun decodePolymorphic(raw: String) =
        serializer.decodeTileFromJsonElement(json.parseToJsonElement(raw))

    private fun assist(plain: Boolean) = AssistChipTileSchema(
        id = "a", events = null, style = style, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, text = "Assist", enabled = true,
        shape = shape.takeUnless { plain }, border = border.takeUnless { plain },
        colors = ChipColorsSchema(labelColor = red).takeUnless { plain },
        elevation = ChipElevationSchema(draggedElevation = ElevationSchema.Dp(9)).takeUnless { plain },
        horizontalArrangement = arrangement.takeUnless { plain }, contentPadding = padding.takeUnless { plain }
    )

    private fun suggestion(plain: Boolean) = SuggestionChipTileSchema(
        id = "s", events = null, style = style, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, text = "Suggestion", enabled = true,
        shape = shape.takeUnless { plain }, border = border.takeUnless { plain },
        colors = ChipColorsSchema(containerColor = red).takeUnless { plain },
        elevation = ChipElevationSchema(elevation = ElevationSchema.Dp(3)).takeUnless { plain },
        horizontalArrangement = arrangement.takeUnless { plain }, contentPadding = padding.takeUnless { plain }
    )

    private fun filter(plain: Boolean) = FilterChipTileSchema(
        id = "f", events = null, style = style, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, text = "Filter", selected = true, enabled = true,
        shape = shape.takeUnless { plain }, border = border.takeUnless { plain },
        colors = FilterChipColorsSchema(iconColor = red, selectedContainerColor = red).takeUnless { plain },
        elevation = SelectableChipElevationSchema(hoveredElevation = ElevationSchema.Dp(2)).takeUnless { plain },
        horizontalArrangement = arrangement.takeUnless { plain }, contentPadding = padding.takeUnless { plain }
    )

    private fun input(plain: Boolean) = InputChipTileSchema(
        id = "i", events = null, style = style, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, text = "Input", selected = false, enabled = true,
        shape = shape.takeUnless { plain }, border = border.takeUnless { plain },
        colors = InputChipColorsSchema(leadingIconColor = red, trailingIconColor = red).takeUnless { plain },
        elevation = SelectableChipElevationSchema(elevation = ElevationSchema.Dp(1)).takeUnless { plain },
        horizontalArrangement = arrangement.takeUnless { plain }, contentPadding = padding.takeUnless { plain },
        avatar = IconTileSchema(
            id = "avatar", events = null, style = style, searchableTerms = null,
            visibility = TileSchema.Visibility.VISIBLE, icon = IconSchema(name = "person")
        ).takeUnless { plain }
    )

    @Test
    fun untouchedChipsEncodeNoneOfTheNewKeys() {
        val encoded = listOf(
            json.encodeToString(AssistChipTileSchema.serializer(), assist(plain = true)),
            json.encodeToString(SuggestionChipTileSchema.serializer(), suggestion(plain = true)),
            json.encodeToString(FilterChipTileSchema.serializer(), filter(plain = true)),
            json.encodeToString(InputChipTileSchema.serializer(), input(plain = true))
        )

        encoded.forEach { raw -> newKeys.forEach { key -> assertFalse(raw.contains("\"$key\""), "$key in $raw") } }
    }

    @Test
    fun everyChipWithEveryNewFieldRoundTrips() {
        val assist = assist(plain = false)
        val suggestion = suggestion(plain = false)
        val filter = filter(plain = false)
        val input = input(plain = false)

        assertEquals(assist, json.decodeFromString(AssistChipTileSchema.serializer(), json.encodeToString(AssistChipTileSchema.serializer(), assist)))
        assertEquals(suggestion, json.decodeFromString(SuggestionChipTileSchema.serializer(), json.encodeToString(SuggestionChipTileSchema.serializer(), suggestion)))
        assertEquals(filter, json.decodeFromString(FilterChipTileSchema.serializer(), json.encodeToString(FilterChipTileSchema.serializer(), filter)))
        assertEquals(input, json.decodeFromString(InputChipTileSchema.serializer(), json.encodeToString(InputChipTileSchema.serializer(), input)))
    }

    @Test
    fun theInputChipAvatarKeepsItsTileType() {
        val encoded = json.encodeToString(InputChipTileSchema.serializer(), input(plain = false))
        val decoded = json.decodeFromString(InputChipTileSchema.serializer(), encoded)

        assertNotNull(decoded.avatar)
        assertEquals("avatar", decoded.avatar?.id)
        assertEquals(true, decoded.avatar is IconTileSchema)
    }

    @Test
    fun payloadsWrittenBeforeTheNewFieldsStillDecode() {
        val common = """"id":"x","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE","text":"T","enabled":true"""
        val payloads = mapOf(
            "AssistChip" to """{"type":"AssistChip",$common,"variant":"ELEVATED"}""",
            "SuggestionChip" to """{"type":"SuggestionChip",$common}""",
            "FilterChip" to """{"type":"FilterChip",$common,"selected":true}""",
            "InputChip" to """{"type":"InputChip",$common,"selected":false}"""
        )

        payloads.forEach { (name, raw) ->
            val decoded = decodePolymorphic(raw)

            assertEquals(name, decoded::class.simpleName?.removeSuffix("TileSchema"))
        }
        assertEquals(null, (decodePolymorphic(payloads.getValue("InputChip")) as InputChipTileSchema).avatar)
        assertEquals(AssistChipTileSchema.Variant.ELEVATED, (decodePolymorphic(payloads.getValue("AssistChip")) as AssistChipTileSchema).variant)
    }
}
