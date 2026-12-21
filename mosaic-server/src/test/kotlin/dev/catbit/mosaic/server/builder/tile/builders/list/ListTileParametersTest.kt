package dev.catbit.mosaic.server.builder.tile.builders.list

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemShapesSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.list.ListItemTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.list.SegmentedListItemTileSchema
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.event.TriggerEvent
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.gone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf

class ListTileParametersTest {

    private val events: EventSchemaBuilderScope.() -> Unit = {
        TriggerEvent(id = "tap", trigger = EventTriggers.onClick(), eventId = "save")
    }

    private val style: StyleSchemaBuilderScope.() -> Unit = { alpha(0.5f) }

    private val terms = persistentListOf("find", "me")

    private fun single(block: TileSchemaBuilderScope.() -> Unit) = TileSchemaBuilderScope().apply(block).build().single()

    @Test
    fun listItemPutsEveryParameterInItsField() {
        val colorsValue = ListItemColorsSchema(containerColor = ColorSchema.Hex("#00035B"))
        val tonalElevationValue = ElevationSchema.Dp(860)
        val shadowElevationValue = ElevationSchema.Dp(861)
        val elevationValue = ListItemElevationSchema(elevation = ElevationSchema.Dp(862))
        val shapesValue = ListItemShapesSchema(shape = ShapeSchema.RoundedCornerRectangle(RadiusSchema(863, 863, 863, 863)))
        val enabledValue = false
        val selectedValue = true
        val checkedValue = false
        val verticalAlignmentValue = AlignmentSchema.Vertical.Bottom
        val contentPaddingValue = PaddingSchema(top = 868, end = 1868, bottom = 2868, start = 3868)
        val onLongClickLabelValue = "onLongClickLabel"
        val overline: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "overline", text = "overline") }
        val supporting: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "supporting", text = "supporting") }
        val leading: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "leading", text = "leading") }
        val trailing: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "trailing", text = "trailing") }
        val headline: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "headline", text = "headline") }
        assertEquals(
            ListItemTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                headline = TileSchemaBuilderScope().apply(headline).build().single(),
                overline = TileSchemaBuilderScope().apply(overline).build().single(),
                supporting = TileSchemaBuilderScope().apply(supporting).build().single(),
                leading = TileSchemaBuilderScope().apply(leading).build().single(),
                trailing = TileSchemaBuilderScope().apply(trailing).build().single(),
                colors = colorsValue,
                tonalElevation = tonalElevationValue,
                shadowElevation = shadowElevationValue,
                elevation = elevationValue,
                shapes = shapesValue,
                enabled = enabledValue,
                selected = selectedValue,
                checked = checkedValue,
                verticalAlignment = verticalAlignmentValue,
                contentPadding = contentPaddingValue,
                onLongClickLabel = onLongClickLabelValue
            ),
            single {
                ListItem(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    colors = colorsValue,
                    tonalElevation = tonalElevationValue,
                    shadowElevation = shadowElevationValue,
                    elevation = elevationValue,
                    shapes = shapesValue,
                    enabled = enabledValue,
                    selected = selectedValue,
                    checked = checkedValue,
                    verticalAlignment = verticalAlignmentValue,
                    contentPadding = contentPaddingValue,
                    onLongClickLabel = onLongClickLabelValue,
                    overline = overline,
                    supporting = supporting,
                    leading = leading,
                    trailing = trailing,
                    headline = headline
                )
            }
        )
    }

    @Test
    fun listItemWithOnlyTheRequiredParametersTakesItsDefaults() {
        val headline: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "headline", text = "headline") }
        assertEquals(
            ListItemTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                headline = TileSchemaBuilderScope().apply(headline).build().single(),
                overline = null,
                supporting = null,
                leading = null,
                trailing = null,
                colors = null,
                tonalElevation = null,
                shadowElevation = null,
                elevation = null,
                shapes = null,
                enabled = null,
                selected = null,
                checked = null,
                verticalAlignment = null,
                contentPadding = null,
                onLongClickLabel = null
            ),
            single { ListItem(id = "t", headline = headline) }
        )
    }

    @Test
    fun segmentedListItemPutsEveryParameterInItsField() {
        val shapesValue = ListItemShapesSchema(shape = ShapeSchema.RoundedCornerRectangle(RadiusSchema(880, 880, 880, 880)))
        val colorsValue = ListItemColorsSchema(containerColor = ColorSchema.Hex("#000371"))
        val elevationValue = ListItemElevationSchema(elevation = ElevationSchema.Dp(882))
        val enabledValue = true
        val selectedValue = false
        val checkedValue = true
        val verticalAlignmentValue = AlignmentSchema.Vertical.Bottom
        val contentPaddingValue = PaddingSchema(top = 887, end = 1887, bottom = 2887, start = 3887)
        val onLongClickLabelValue = "onLongClickLabel"
        val overline: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "overline", text = "overline") }
        val supporting: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "supporting", text = "supporting") }
        val leading: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "leading", text = "leading") }
        val trailing: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "trailing", text = "trailing") }
        val headline: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "headline", text = "headline") }
        assertEquals(
            SegmentedListItemTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                headline = TileSchemaBuilderScope().apply(headline).build().single(),
                overline = TileSchemaBuilderScope().apply(overline).build().single(),
                supporting = TileSchemaBuilderScope().apply(supporting).build().single(),
                leading = TileSchemaBuilderScope().apply(leading).build().single(),
                trailing = TileSchemaBuilderScope().apply(trailing).build().single(),
                shapes = shapesValue,
                colors = colorsValue,
                elevation = elevationValue,
                enabled = enabledValue,
                selected = selectedValue,
                checked = checkedValue,
                verticalAlignment = verticalAlignmentValue,
                contentPadding = contentPaddingValue,
                onLongClickLabel = onLongClickLabelValue
            ),
            single {
                SegmentedListItem(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    shapes = shapesValue,
                    colors = colorsValue,
                    elevation = elevationValue,
                    enabled = enabledValue,
                    selected = selectedValue,
                    checked = checkedValue,
                    verticalAlignment = verticalAlignmentValue,
                    contentPadding = contentPaddingValue,
                    onLongClickLabel = onLongClickLabelValue,
                    overline = overline,
                    supporting = supporting,
                    leading = leading,
                    trailing = trailing,
                    headline = headline
                )
            }
        )
    }

    @Test
    fun segmentedListItemWithOnlyTheRequiredParametersTakesItsDefaults() {
        val shapesValue = ListItemShapesSchema(shape = ShapeSchema.RoundedCornerRectangle(RadiusSchema(880, 880, 880, 880)))
        val headline: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "headline", text = "headline") }
        assertEquals(
            SegmentedListItemTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                headline = TileSchemaBuilderScope().apply(headline).build().single(),
                overline = null,
                supporting = null,
                leading = null,
                trailing = null,
                shapes = shapesValue,
                colors = null,
                elevation = null,
                enabled = null,
                selected = null,
                checked = null,
                verticalAlignment = null,
                contentPadding = null,
                onLongClickLabel = null
            ),
            single { SegmentedListItem(id = "t", shapes = shapesValue, headline = headline) }
        )
    }
}
