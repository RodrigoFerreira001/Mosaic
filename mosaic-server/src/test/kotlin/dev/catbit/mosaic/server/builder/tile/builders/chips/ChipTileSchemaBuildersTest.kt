package dev.catbit.mosaic.server.builder.tile.builders.chips

import dev.catbit.mosaic.core.data.schemas.tile.style.ChipColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ChipElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FilterChipColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.InputChipColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SelectableChipElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.chips.AssistChipTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.chips.FilterChipTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.chips.InputChipTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.chips.SuggestionChipTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.SimpleTextTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.style.borderStroke
import dev.catbit.mosaic.server.builder.style.chipColors
import dev.catbit.mosaic.server.builder.style.chipElevation
import dev.catbit.mosaic.server.builder.style.cutCornerShape
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.filterChipColors
import dev.catbit.mosaic.server.builder.style.inputChipColors
import dev.catbit.mosaic.server.builder.style.paddingValues
import dev.catbit.mosaic.server.builder.style.selectableChipElevation
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ChipTileSchemaBuildersTest {

    private val json = MosaicSerializer().json
    private val primary = color(themeColorPrimary())
    private val shape = cutCornerShape(all = 8)
    private val border = borderStroke(primary, 2)
    private val arrangement = arrangeHorizontallySpacedBy(8)
    private val padding = paddingValues(horizontal = 16, vertical = 4)

    private inline fun <reified T> build(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as T

    @Test
    fun anAssistChipWithoutAppearanceHasNoOptionalFields() = testCase {
        val assist = whenever { build<AssistChipTileSchema> { AssistChip(text = "a") } }

        then {
            listOf(assist.shape, assist.colors, assist.elevation, assist.border, assist.horizontalArrangement, assist.contentPadding).forEach { assertNull(it) }
        }
    }

    @Test
    fun aSuggestionChipWithoutAppearanceHasNoOptionalFields() = testCase {
        val suggestion = whenever { build<SuggestionChipTileSchema> { SuggestionChip(text = "s") } }

        then { listOf(suggestion.shape, suggestion.colors, suggestion.elevation, suggestion.border).forEach { assertNull(it) } }
    }

    @Test
    fun aFilterChipWithoutAppearanceHasNoOptionalFields() = testCase {
        val filter = whenever { build<FilterChipTileSchema> { FilterChip(text = "f", selected = false) } }

        then { listOf(filter.shape, filter.colors, filter.elevation, filter.border).forEach { assertNull(it) } }
    }

    @Test
    fun anInputChipWithoutAppearanceHasNoOptionalFields() = testCase {
        val input = whenever { build<InputChipTileSchema> { InputChip(text = "i", selected = false) } }

        then {
            listOf(input.shape, input.colors, input.elevation, input.border, input.avatar).forEach { assertNull(it) }
            assertEquals(emptyList(), listOf("shape", "colors", "elevation", "border", "horizontalArrangement", "contentPadding", "avatar").filter { "\"$it\"" in json.encodeToString(InputChipTileSchema.serializer(), input) })
        }
    }

    @Test
    fun theAssistChipReceivesEveryParameter() = testCase {
        val chip = whenever {
            build<AssistChipTileSchema> {
                AssistChip(
                    text = "a", variant = elevatedAssistChip(), shape = shape,
                    colors = chipColors(labelColor = primary), elevation = chipElevation(elevation = elevation(3)),
                    border = border, horizontalArrangement = arrangement, contentPadding = padding
                )
            }
        }

        then {
            assertEquals(shape, chip.shape)
            assertEquals(ChipColorsSchema(labelColor = primary), chip.colors)
            assertEquals(ChipElevationSchema(elevation = elevation(3)), chip.elevation)
            assertEquals(border, chip.border)
            assertEquals(arrangement, chip.horizontalArrangement)
            assertEquals(PaddingSchema(top = 4, end = 16, bottom = 4, start = 16), chip.contentPadding)
            assertEquals(AssistChipTileSchema.Variant.ELEVATED, chip.variant)
        }
    }

    @Test
    fun theSuggestionChipReceivesEveryParameter() = testCase {
        val chip = whenever {
            build<SuggestionChipTileSchema> {
                SuggestionChip(
                    text = "s", shape = shape, colors = chipColors(containerColor = primary),
                    elevation = chipElevation(pressedElevation = elevation(2)), border = border,
                    horizontalArrangement = arrangement, contentPadding = padding
                )
            }
        }

        then {
            assertEquals(shape, chip.shape)
            assertEquals(ChipColorsSchema(containerColor = primary), chip.colors)
            assertEquals(ChipElevationSchema(pressedElevation = elevation(2)), chip.elevation)
            assertEquals(border, chip.border)
            assertEquals(arrangement, chip.horizontalArrangement)
            assertEquals(padding, chip.contentPadding)
        }
    }

    @Test
    fun theFilterChipReceivesItsOwnColorsAndElevationTypes() = testCase {
        val chip = whenever {
            build<FilterChipTileSchema> {
                FilterChip(
                    text = "f", selected = true, shape = shape, colors = filterChipColors(iconColor = primary),
                    elevation = selectableChipElevation(hoveredElevation = elevation(2)), border = border,
                    horizontalArrangement = arrangement, contentPadding = padding
                )
            }
        }

        then {
            assertEquals(FilterChipColorsSchema(iconColor = primary), chip.colors)
            assertEquals(SelectableChipElevationSchema(hoveredElevation = elevation(2)), chip.elevation)
            assertEquals(border, chip.border)
            assertEquals(padding, chip.contentPadding)
        }
    }

    @Test
    fun theInputChipReceivesItsOwnColorsAndTheAvatarTile() = testCase {
        val chip = whenever {
            build<InputChipTileSchema> {
                InputChip(
                    text = "i", selected = false, shape = shape,
                    colors = inputChipColors(leadingIconColor = primary, trailingIconColor = primary),
                    elevation = selectableChipElevation(elevation = elevation(1)), border = border,
                    horizontalArrangement = arrangement, contentPadding = padding,
                    avatar = { SimpleText(id = "avatar", text = "AB") }
                )
            }
        }

        then {
            assertEquals(InputChipColorsSchema(leadingIconColor = primary, trailingIconColor = primary), chip.colors)
            val avatar = chip.avatar
            assertTrue(avatar is SimpleTextTileSchema)
            assertEquals("avatar", avatar.id)
            assertEquals("AB", avatar.text)
        }
    }

    @Test
    fun onlyTheLastTileOfTheAvatarBlockIsUsed() = testCase {
        val chip = whenever {
            build<InputChipTileSchema> {
                InputChip(
                    text = "i", selected = false,
                    avatar = {
                        SimpleText(id = "first", text = "1")
                        SimpleText(id = "second", text = "2")
                    }
                )
            }
        }

        then { assertEquals("second", chip.avatar?.id) }
    }
}
