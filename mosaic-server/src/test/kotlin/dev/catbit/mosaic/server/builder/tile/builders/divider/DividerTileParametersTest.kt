package dev.catbit.mosaic.server.builder.tile.builders.divider

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.divider.HorizontalDividerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.divider.VerticalDividerTileSchema
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.event.TriggerEvent
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.gone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf

class DividerTileParametersTest {

    private val events: EventSchemaBuilderScope.() -> Unit = {
        TriggerEvent(id = "tap", trigger = EventTriggers.onClick(), eventId = "save")
    }

    private val style: StyleSchemaBuilderScope.() -> Unit = { alpha(0.5f) }

    private val terms = persistentListOf("find", "me")

    private fun single(block: TileSchemaBuilderScope.() -> Unit) = TileSchemaBuilderScope().apply(block).build().single()

    @Test
    fun horizontalDividerPutsEveryParameterInItsField() {
        val thicknessValue = 360
        val colorValue = ColorSchema.Hex("#000169")
        assertEquals(
            HorizontalDividerTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                thickness = thicknessValue,
                color = colorValue
            ),
            single {
                HorizontalDivider(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    thickness = thicknessValue,
                    color = colorValue
                )
            }
        )
    }

    @Test
    fun horizontalDividerWithOnlyTheRequiredParametersTakesItsDefaults() {
        assertEquals(
            HorizontalDividerTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                thickness = null,
                color = null
            ),
            single { HorizontalDivider(id = "t") }
        )
    }

    @Test
    fun verticalDividerPutsEveryParameterInItsField() {
        val thicknessValue = 367
        val colorValue = ColorSchema.Hex("#000170")
        assertEquals(
            VerticalDividerTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                thickness = thicknessValue,
                color = colorValue
            ),
            single {
                VerticalDivider(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    thickness = thicknessValue,
                    color = colorValue
                )
            }
        )
    }

    @Test
    fun verticalDividerWithOnlyTheRequiredParametersTakesItsDefaults() {
        assertEquals(
            VerticalDividerTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                thickness = null,
                color = null
            ),
            single { VerticalDivider(id = "t") }
        )
    }
}
