package dev.catbit.mosaic.server.builder.tile.builders.progress

import dev.catbit.mosaic.core.data.schemas.tile.style.StrokeCapSchema
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.CircularProgressIndicatorTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import kotlinx.collections.immutable.toImmutableList
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible

internal class CircularProgressIndicatorTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val progress: Float?,
    private val color: ColorSchema?,
    private val trackColor: ColorSchema?,
    private val strokeWidth: Int?,
    private val strokeCap: StrokeCapSchema?
) : TileSchemaBuilder<CircularProgressIndicatorTileSchema>() {

    override fun build() = CircularProgressIndicatorTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        progress = progress,
        color = color,
        trackColor = trackColor,
        strokeWidth = strokeWidth,
        strokeCap = strokeCap
    )
}

/**
 * Renders a Material 3 circular progress indicator. When [progress] is `null` the indicator is
 * indeterminate (endless spinner); when set, it is determinate and shows that fraction, where
 * `0f` is empty and `1f` is complete. [color], [trackColor], [strokeWidth] and [strokeCap] override
 * the Material defaults of the form in use. Dispatches no triggers and is not clickable. Drive a determinate indicator by pushing
 * new [progress] values with `UpdateTiles`.
 *
 * @param id Unique identifier of the tile. Defaults to a random id.
 * @param events Events owned by this tile. Never fired, since the tile dispatches no triggers.
 * @param style Layout/appearance modifiers (size, padding, background, etc). Defaults to a fixed 48dp square.
 * @param visibility Whether the tile is shown, hidden but occupies space, or removed from layout. Defaults to visible.
 * @param searchableTerms Terms used by an ancestor's search/filter to decide whether this tile matches. Defaults to none.
 * @param progress Determinate progress fraction, from 0f to 1f. Defaults to none (indeterminate).
 * @param color Color of the moving part. Defaults to `null`, which keeps the Material 3 default.
 * @param trackColor Color of the track behind it. Defaults to `null`, which keeps the Material 3 default of the determinate or indeterminate form.
 * @param strokeWidth Thickness of the ring in dp. Defaults to `null`, which keeps the Material 3 default.
 * @param strokeCap How the ends of the stroke are drawn, [strokeCapButt], [strokeCapRound] or [strokeCapSquare]. Defaults to `null`, which keeps the default of the form.
 */
fun TileSchemaBuilderScope.CircularProgressIndicator(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {
        size(
            width = fixedHorizontally(48),
            height = fixedVertically(48)
        )
    },
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    progress: Float? = null,
    color: ColorSchema? = null,
    trackColor: ColorSchema? = null,
    strokeWidth: Int? = null,
    strokeCap: StrokeCapSchema? = null
) {
    addBuilder(
        CircularProgressIndicatorTileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            progress = progress,
            color = color,
            trackColor = trackColor,
            strokeWidth = strokeWidth,
            strokeCap = strokeCap
        )
    )
}

/** Stroke ends drawn flat at the end point. */
fun strokeCapButt() = StrokeCapSchema.BUTT

/** Stroke ends drawn with a semicircle past the end point. */
fun strokeCapRound() = StrokeCapSchema.ROUND

/** Stroke ends drawn with a square past the end point. */
fun strokeCapSquare() = StrokeCapSchema.SQUARE
