package dev.catbit.mosaic.server.builder.tile.builders.chips

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema.Style
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ChipColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ChipElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FilterChipColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.InputChipColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SelectableChipElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.chips.AssistChipTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.chips.FilterChipTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.chips.InputChipTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.chips.SuggestionChipTileSchema
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.event.TriggerEvent
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.gone
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf

class ChipsTileParametersTest {

    private val events: EventSchemaBuilderScope.() -> Unit = {
        TriggerEvent(id = "tap", trigger = EventTriggers.onClick(), eventId = "save")
    }

    private val style: StyleSchemaBuilderScope.() -> Unit = { alpha(0.5f) }

    private val terms = persistentListOf("find", "me")

    private fun single(block: TileSchemaBuilderScope.() -> Unit) = TileSchemaBuilderScope().apply(block).build().single()

    @Test
    fun assistChipPutsEveryParameterInItsField() = testCase {
        val textValue = given { "text" }
        val leadingIconValue = given { IconSchema(name = "leadingIcon", color = null, size = 296, style = IconSchema.Style.SHARP) }
        val trailingIconValue = given { IconSchema(name = "trailingIcon", color = null, size = 297, style = IconSchema.Style.SHARP) }
        val enabledValue = given { false }
        val variantValue = given { AssistChipTileSchema.Variant.ELEVATED }
        val shapeValue = given { ShapeSchema.RoundedCornerRectangle(RadiusSchema(300, 300, 300, 300)) }
        val colorsValue = given { ChipColorsSchema(containerColor = ColorSchema.Hex("#00012D")) }
        val elevationValue = given { ChipElevationSchema(elevation = ElevationSchema.Dp(302)) }
        val borderValue = given { BorderStrokeSchema(color = ColorSchema.Hex("#00012F"), thickness = 303) }
        val horizontalArrangementValue = given { ArrangementSchema.HorizontalOrVertical.SpaceAround }
        val contentPaddingValue = given { PaddingSchema(top = 305, end = 1305, bottom = 2305, start = 3305) }

        val result = whenever {
            single {
                    AssistChip(
                        id = "t",
                        events = events,
                        style = style,
                        visibility = gone(),
                        searchableTerms = terms,
                        text = textValue,
                        leadingIcon = leadingIconValue,
                        trailingIcon = trailingIconValue,
                        enabled = enabledValue,
                        variant = variantValue,
                        shape = shapeValue,
                        colors = colorsValue,
                        elevation = elevationValue,
                        border = borderValue,
                        horizontalArrangement = horizontalArrangementValue,
                        contentPadding = contentPaddingValue
                    )
                }
        }

        then {
            assertEquals(AssistChipTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    text = textValue,
                    leadingIcon = leadingIconValue,
                    trailingIcon = trailingIconValue,
                    enabled = enabledValue,
                    variant = variantValue,
                    shape = shapeValue,
                    colors = colorsValue,
                    elevation = elevationValue,
                    border = borderValue,
                    horizontalArrangement = horizontalArrangementValue,
                    contentPadding = contentPaddingValue
                ), result)
        }
    }

    @Test
    fun assistChipWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val textValue = given { "text" }

        val result = whenever { single { AssistChip(id = "t", text = textValue) } }

        then {
            assertEquals(AssistChipTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().apply { size(width = wrapHorizontally(), height = wrapVertically()) }.buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    text = textValue,
                    leadingIcon = null,
                    trailingIcon = null,
                    enabled = true,
                    variant = defaultAssistChip(),
                    shape = null,
                    colors = null,
                    elevation = null,
                    border = null,
                    horizontalArrangement = null,
                    contentPadding = null
                ), result)
        }
    }

    @Test
    fun filterChipPutsEveryParameterInItsField() = testCase {
        val textValue = given { "text" }
        val selectedValue = given { true }
        val leadingIconValue = given { IconSchema(name = "leadingIcon", color = null, size = 313, style = IconSchema.Style.SHARP) }
        val trailingIconValue = given { IconSchema(name = "trailingIcon", color = null, size = 314, style = IconSchema.Style.SHARP) }
        val enabledValue = given { false }
        val variantValue = given { FilterChipTileSchema.Variant.ELEVATED }
        val shapeValue = given { ShapeSchema.RoundedCornerRectangle(RadiusSchema(317, 317, 317, 317)) }
        val colorsValue = given { FilterChipColorsSchema(containerColor = ColorSchema.Hex("#00013E")) }
        val elevationValue = given { SelectableChipElevationSchema(elevation = ElevationSchema.Dp(319)) }
        val borderValue = given { BorderStrokeSchema(color = ColorSchema.Hex("#000140"), thickness = 320) }
        val horizontalArrangementValue = given { ArrangementSchema.HorizontalOrVertical.SpaceAround }
        val contentPaddingValue = given { PaddingSchema(top = 322, end = 1322, bottom = 2322, start = 3322) }

        val result = whenever {
            single {
                    FilterChip(
                        id = "t",
                        events = events,
                        style = style,
                        visibility = gone(),
                        searchableTerms = terms,
                        text = textValue,
                        selected = selectedValue,
                        leadingIcon = leadingIconValue,
                        trailingIcon = trailingIconValue,
                        enabled = enabledValue,
                        variant = variantValue,
                        shape = shapeValue,
                        colors = colorsValue,
                        elevation = elevationValue,
                        border = borderValue,
                        horizontalArrangement = horizontalArrangementValue,
                        contentPadding = contentPaddingValue
                    )
                }
        }

        then {
            assertEquals(FilterChipTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    text = textValue,
                    selected = selectedValue,
                    leadingIcon = leadingIconValue,
                    trailingIcon = trailingIconValue,
                    enabled = enabledValue,
                    variant = variantValue,
                    shape = shapeValue,
                    colors = colorsValue,
                    elevation = elevationValue,
                    border = borderValue,
                    horizontalArrangement = horizontalArrangementValue,
                    contentPadding = contentPaddingValue
                ), result)
        }
    }

    @Test
    fun filterChipWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val textValue = given { "text" }

        val result = whenever { single { FilterChip(id = "t", text = textValue) } }

        then {
            assertEquals(FilterChipTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().apply { size(width = wrapHorizontally(), height = wrapVertically()) }.buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    text = textValue,
                    selected = false,
                    leadingIcon = null,
                    trailingIcon = null,
                    enabled = true,
                    variant = defaultFilterChip(),
                    shape = null,
                    colors = null,
                    elevation = null,
                    border = null,
                    horizontalArrangement = null,
                    contentPadding = null
                ), result)
        }
    }

    @Test
    fun inputChipPutsEveryParameterInItsField() = testCase {
        val textValue = given { "text" }
        val selectedValue = given { true }
        val leadingIconValue = given { IconSchema(name = "leadingIcon", color = null, size = 330, style = IconSchema.Style.SHARP) }
        val trailingIconValue = given { IconSchema(name = "trailingIcon", color = null, size = 331, style = IconSchema.Style.SHARP) }
        val enabledValue = given { false }
        val shapeValue = given { ShapeSchema.RoundedCornerRectangle(RadiusSchema(333, 333, 333, 333)) }
        val colorsValue = given { InputChipColorsSchema(containerColor = ColorSchema.Hex("#00014E")) }
        val elevationValue = given { SelectableChipElevationSchema(elevation = ElevationSchema.Dp(335)) }
        val borderValue = given { BorderStrokeSchema(color = ColorSchema.Hex("#000150"), thickness = 336) }
        val horizontalArrangementValue = given { ArrangementSchema.HorizontalOrVertical.SpaceAround }
        val contentPaddingValue = given { PaddingSchema(top = 338, end = 1338, bottom = 2338, start = 3338) }
        val avatar: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "avatar", text = "avatar") } }

        val result = whenever {
            single {
                    InputChip(
                        id = "t",
                        events = events,
                        style = style,
                        visibility = gone(),
                        searchableTerms = terms,
                        text = textValue,
                        selected = selectedValue,
                        leadingIcon = leadingIconValue,
                        trailingIcon = trailingIconValue,
                        enabled = enabledValue,
                        shape = shapeValue,
                        colors = colorsValue,
                        elevation = elevationValue,
                        border = borderValue,
                        horizontalArrangement = horizontalArrangementValue,
                        contentPadding = contentPaddingValue,
                        avatar = avatar
                    )
                }
        }

        then {
            assertEquals(InputChipTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    text = textValue,
                    selected = selectedValue,
                    leadingIcon = leadingIconValue,
                    trailingIcon = trailingIconValue,
                    enabled = enabledValue,
                    shape = shapeValue,
                    colors = colorsValue,
                    elevation = elevationValue,
                    border = borderValue,
                    horizontalArrangement = horizontalArrangementValue,
                    contentPadding = contentPaddingValue,
                    avatar = TileSchemaBuilderScope().apply(avatar).build().single()
                ), result)
        }
    }

    @Test
    fun inputChipWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val textValue = given { "text" }

        val result = whenever { single { InputChip(id = "t", text = textValue) } }

        then {
            assertEquals(InputChipTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().apply { size(width = wrapHorizontally(), height = wrapVertically()) }.buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    text = textValue,
                    selected = false,
                    leadingIcon = null,
                    trailingIcon = null,
                    enabled = true,
                    shape = null,
                    colors = null,
                    elevation = null,
                    border = null,
                    horizontalArrangement = null,
                    contentPadding = null,
                    avatar = null
                ), result)
        }
    }

    @Test
    fun suggestionChipPutsEveryParameterInItsField() = testCase {
        val textValue = given { "text" }
        val iconValue = given { IconSchema(name = "icon", color = null, size = 346, style = IconSchema.Style.SHARP) }
        val enabledValue = given { false }
        val variantValue = given { SuggestionChipTileSchema.Variant.ELEVATED }
        val shapeValue = given { ShapeSchema.RoundedCornerRectangle(RadiusSchema(349, 349, 349, 349)) }
        val colorsValue = given { ChipColorsSchema(containerColor = ColorSchema.Hex("#00015E")) }
        val elevationValue = given { ChipElevationSchema(elevation = ElevationSchema.Dp(351)) }
        val borderValue = given { BorderStrokeSchema(color = ColorSchema.Hex("#000160"), thickness = 352) }
        val horizontalArrangementValue = given { ArrangementSchema.HorizontalOrVertical.SpaceAround }
        val contentPaddingValue = given { PaddingSchema(top = 354, end = 1354, bottom = 2354, start = 3354) }

        val result = whenever {
            single {
                    SuggestionChip(
                        id = "t",
                        events = events,
                        style = style,
                        visibility = gone(),
                        searchableTerms = terms,
                        text = textValue,
                        icon = iconValue,
                        enabled = enabledValue,
                        variant = variantValue,
                        shape = shapeValue,
                        colors = colorsValue,
                        elevation = elevationValue,
                        border = borderValue,
                        horizontalArrangement = horizontalArrangementValue,
                        contentPadding = contentPaddingValue
                    )
                }
        }

        then {
            assertEquals(SuggestionChipTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    text = textValue,
                    icon = iconValue,
                    enabled = enabledValue,
                    variant = variantValue,
                    shape = shapeValue,
                    colors = colorsValue,
                    elevation = elevationValue,
                    border = borderValue,
                    horizontalArrangement = horizontalArrangementValue,
                    contentPadding = contentPaddingValue
                ), result)
        }
    }

    @Test
    fun suggestionChipWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val textValue = given { "text" }

        val result = whenever { single { SuggestionChip(id = "t", text = textValue) } }

        then {
            assertEquals(SuggestionChipTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().apply { size(width = wrapHorizontally(), height = wrapVertically()) }.buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    text = textValue,
                    icon = null,
                    enabled = true,
                    variant = defaultSuggestionChip(),
                    shape = null,
                    colors = null,
                    elevation = null,
                    border = null,
                    horizontalArrangement = null,
                    contentPadding = null
                ), result)
        }
    }
}
