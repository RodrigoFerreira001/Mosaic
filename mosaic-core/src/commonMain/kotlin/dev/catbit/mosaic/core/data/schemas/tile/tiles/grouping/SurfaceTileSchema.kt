package dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnCheckChangedEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnCheckEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnUncheckEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Renders a Material 3 `Surface` hosting [tiles]: a container that gives its content a [shape], a [color], a
 * [contentColor], an elevation and a [border], and that can be clickable, selectable or toggleable.
 *
 * **When to use it:** a `Box` stacks its children and `style` draws a background, a border and a shadow around
 * them, but it cannot set the color that text and icons without a color of their own draw with, nor tint the
 * surface by an elevation. A `Card` is a surface with the card look in a column. `Surface` is the bare Material 3
 * surface: stacked children like a `Box`, and the content color and tonal elevation that only it applies.
 *
 * **Appearance:** every field is optional and, when `null`, keeps the Compose default: a rectangular [shape], the
 * `surface` color of the theme for [color], no elevation and no [border]. [contentColor] is the color that
 * children using the ambient content color draw with; left `null`, it is the color that contrasts with [color], as
 * Compose picks it. [tonalElevation] tints [color] by the elevation's amount and [shadowElevation] draws a shadow
 * along the shape.
 *
 * **Modes:** the surface is plain when it declares no `OnClick` event and sets neither [selected] nor [checked];
 * clickable when it declares an `OnClick` event; selectable when [selected] is set; and toggleable when [checked]
 * is set. When both [selected] and [checked] are set, [checked] wins. A selectable surface does not change its
 * own look: the selection is state for the server to drive with `UpdateTiles`, and it reaches accessibility.
 * [enabled] (`true` when `null`) turns the reaction of a clickable, selectable or toggleable surface off; it has
 * no effect on a plain one.
 *
 * **Child scope:** the surface publishes its `BoxScope` as a CompositionLocal (the only parent scope its
 * children get), so children are stacked like in a `Box` and can use `align` and `matchParentSize`.
 *
 * **Triggers dispatched:**
 * - `OnClickEventTrigger` — fired when a clickable or selectable surface is tapped, but **only if** an `OnClick`
 *   event is declared.
 * - `OnCheckEventTrigger` and `OnUncheckEventTrigger` — fired when a toggleable surface becomes checked or unchecked.
 * - `OnCheckChangedEventTrigger` — fired on every change of a toggleable surface, after the trigger above.
 *
 * A toggleable surface flips [checked] by itself on a tap and a plain one fires no trigger.
 *
 * **Value production:** with [checked] set, the tile exposes it under the key a data read asks for; with it `null`,
 * it exposes nothing.
 */
@Immutable
@Triggers(
    [
        OnClickEventTrigger::class,
        OnCheckEventTrigger::class,
        OnUncheckEventTrigger::class,
        OnCheckChangedEventTrigger::class,
    ]
)
@Serializable
@SerialName("Surface")
data class SurfaceTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("tiles") val tiles: SerializableImmutableList<TileSchema>,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("shape") val shape: ShapeSchema? = null,
    @SerialName("color") val color: ColorSchema? = null,
    @SerialName("contentColor") val contentColor: ColorSchema? = null,
    @SerialName("tonalElevation") val tonalElevation: ElevationSchema? = null,
    @SerialName("shadowElevation") val shadowElevation: ElevationSchema? = null,
    @SerialName("border") val border: BorderStrokeSchema? = null,
    @SerialName("enabled") val enabled: Boolean? = null,
    @SerialName("selected") val selected: Boolean? = null,
    @SerialName("checked") val checked: Boolean? = null
) : TileSchema
