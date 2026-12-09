package dev.catbit.mosaic.server.builder.tile.builders.buttons

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FloatingActionButtonElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.FloatingActionButtonTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import kotlinx.collections.immutable.toImmutableList
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible

internal class FloatingActionButtonTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val icon: IconSchema,
    private val size: FloatingActionButtonTileSchema.Size,
    private val shape: ShapeSchema?,
    private val containerColor: ColorSchema?,
    private val contentColor: ColorSchema?,
    private val elevation: FloatingActionButtonElevationSchema?
) : TileSchemaBuilder<FloatingActionButtonTileSchema>() {

    override fun build() = FloatingActionButtonTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        icon = when(size) {
            FloatingActionButtonTileSchema.Size.DEFAULT,
            FloatingActionButtonTileSchema.Size.SMALL,
            FloatingActionButtonTileSchema.Size.STANDARD -> icon.copy(size = 24)
            FloatingActionButtonTileSchema.Size.MEDIUM,
            FloatingActionButtonTileSchema.Size.EXPRESSIVE_MEDIUM -> icon.copy(size = 28)
            FloatingActionButtonTileSchema.Size.LARGE -> icon.copy(size = 36)
        },
        size = size,
        shape = shape,
        containerColor = containerColor,
        contentColor = contentColor,
        elevation = elevation
    )
}

/**
 * Renders a Material 3 floating action button. Its size is picked by [size] ([smallFloatingActionButton],
 * [standardFloatingActionButton], [expressiveMediumFloatingActionButton] or [largeFloatingActionButton]), which also
 * scales [icon] accordingly (24dp, 24dp, 28dp or 36dp). Dispatches
 * `onClick` when tapped.
 *
 * There's no `enabled`/`loading` here — Material 3 FABs don't take an `enabled` parameter by
 * design, since a disabled FAB fights the emphasis it's meant to carry. Hide the FAB via
 * [visibility] instead when its action isn't currently available.
 *
 * @param id Unique identifier of the tile. Defaults to a random id.
 * @param events Events owned by this tile, wired to its triggers (e.g. `onClick`).
 * @param style Layout/appearance modifiers (size, padding, background, etc). Defaults to wrapping its content.
 * @param visibility Whether the tile is shown, hidden but occupies space, or removed from layout. Defaults to visible.
 * @param searchableTerms Terms used by an ancestor's search/filter to decide whether this tile matches. Defaults to none.
 * @param icon Icon rendered inside the FAB; its size is overridden based on [size].
 * @param size Size of the FAB — [smallFloatingActionButton] (40dp), [standardFloatingActionButton] (56dp), [expressiveMediumFloatingActionButton] (80dp, experimental) or [largeFloatingActionButton] (96dp). Defaults to the small one (serialized as `DEFAULT`, which renders the same as `SMALL`).
 * @param shape Shape of the FAB's container, any shape schema (`circleShape()`, `cutCornerShape(...)`, `themeShape(...)`, ...). Defaults to `null`, which keeps the default shape of the selected size.
 * @param containerColor Container color, any `color(...)`. Defaults to `null`, which keeps the FAB's default container color.
 * @param contentColor Content color, any `color(...)`. Defaults to `null`, which is the color Compose picks to contrast with the container color in use.
 * @param elevation Elevation overrides built with `floatingActionButtonElevation(...)`; each state left out keeps the default. Defaults to none.
 */
fun TileSchemaBuilderScope.FloatingActionButton(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {
        size(
            width = wrapHorizontally(),
            height = wrapVertically()
        )
    },
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    icon: IconSchema,
    size: FloatingActionButtonTileSchema.Size = FloatingActionButtonTileSchema.Size.DEFAULT,
    shape: ShapeSchema? = null,
    containerColor: ColorSchema? = null,
    contentColor: ColorSchema? = null,
    elevation: FloatingActionButtonElevationSchema? = null
) {
    addBuilder(
        FloatingActionButtonTileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            icon = icon,
            size = size,
            shape = shape,
            containerColor = containerColor,
            contentColor = contentColor,
            elevation = elevation
        )
    )
}

/** Small FAB size (40dp) — icon scaled to 24dp. */
fun smallFloatingActionButton() = FloatingActionButtonTileSchema.Size.SMALL

/** Standard FAB size (56dp) — icon scaled to 24dp. */
fun standardFloatingActionButton() = FloatingActionButtonTileSchema.Size.STANDARD

/** Medium FAB size from the Material 3 Expressive set (80dp, experimental) — icon scaled to 28dp. */
fun expressiveMediumFloatingActionButton() = FloatingActionButtonTileSchema.Size.EXPRESSIVE_MEDIUM

/** Large FAB size (96dp) — icon scaled to 36dp. */
fun largeFloatingActionButton() = FloatingActionButtonTileSchema.Size.LARGE

/** Default (small, 40dp) FAB size, with the original misspelled name. */
@Deprecated("The name is misspelled.", ReplaceWith("smallFloatingActionButton()"))
fun defaultFloatingActionButon() = FloatingActionButtonTileSchema.Size.DEFAULT

/** Medium FAB size as it was named originally: 56dp, which Material 3 calls standard — icon scaled to 28dp. Same visual size as [standardFloatingActionButton]. */
@Deprecated("The name is misspelled and 'medium' is 56dp here, which Material 3 calls standard.", ReplaceWith("standardFloatingActionButton()"))
fun mediumFloatingActionButon() = FloatingActionButtonTileSchema.Size.MEDIUM

/** Large FAB size, with the original misspelled name. */
@Deprecated("The name is misspelled.", ReplaceWith("largeFloatingActionButton()"))
fun largeFloatingActionButon() = FloatingActionButtonTileSchema.Size.LARGE
