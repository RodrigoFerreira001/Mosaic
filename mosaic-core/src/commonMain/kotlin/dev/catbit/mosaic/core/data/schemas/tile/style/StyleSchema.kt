package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Container for all visual layout and decoration properties applied to a tile.
 *
 * The client applies these properties in the following order (via `Modifier.styledWith()`):
 * 1. [windowInsets] — padding to avoid overlapping system UI (status bar, nav bar, IME…)
 * 2. [margin] — outer spacing around the tile (applied as `Modifier.padding` outside the size)
 * 3. [size] — width and height constraints
 * 4. [align] and [matchParentSize] — how the tile sits in its parent (see below)
 * 5. [clip] — shape clip applied before background, so the background respects the shape
 * 6. [background] — fill: solid color or gradient, with an optional alpha
 * 7. onClick (injected by tile, not part of this schema)
 * 8. [border] — drawn over the background, after clip
 * 9. [padding] — inner spacing between the border and content
 *
 * **Position in the parent:** [align] and [matchParentSize] are the Compose `Modifier.align` and
 * `BoxScope.matchParentSize`, and like [SizeSchema.Behavior.Horizontal.Weight] they depend on the tile's
 * direct parent.
 * - [align] is resolved by its kind: an [AlignmentSchema.TwoDimensional] positions the tile inside a `Box`
 *   (and inside a tile that is a `Box` under the hood: `PullToRefresh`, `Shimmer`, `AdaptiveVisibility`,
 *   `Popup`), an [AlignmentSchema.Horizontal] positions it across a `Column`, an [AlignmentSchema.Vertical]
 *   across a `Row`. A kind that does not fit the parent, a parent of another kind and `null` leave the tile
 *   placed as its parent places it; nothing fails.
 * - [matchParentSize] set to `true` gives the tile the size of the `Box` it is in, measured after the other
 *   children, so it never enlarges the box (a scrim over an image, for example); [size] is not applied then.
 *   In any other parent, and when `null` or `false`, [size] decides.
 *
 * **Notes:**
 * - [size] is the only mandatory field; all others are optional.
 * - `StyleSchema.default()` fills both width and height.
 * - The order of `clip` before `background` means the background is already clipped —
 *   no need to set both `clip` and a rounded `border.radius` to get rounded corners;
 *   `clip` alone is sufficient for a rounded background.
 * - `background` supports solid colors and linear/horizontal/vertical/radial/sweep gradients
 *   (see [BackgroundSchema]); blur is not implemented yet.
 */
@Immutable
@Serializable
data class StyleSchema(
    @SerialName("size") val size: SizeSchema,
    @SerialName("margin") val margin: MarginSchema? = null,
    @SerialName("padding") val padding: PaddingSchema? = null,
    @SerialName("background") val background: BackgroundSchema? = null,
    @SerialName("border") val border: BorderSchema? = null,
    @SerialName("clip") val clip: ClipSchema? = null,
    @SerialName("windowInsets") val windowInsets: WindowInsetsSchema? = null,
    @SerialName("align") val align: AlignmentSchema? = null,
    @SerialName("matchParentSize") val matchParentSize: Boolean? = null
) {
    companion object {
        fun default() = StyleSchema(
            size = SizeSchema (
                width = SizeSchema.Behavior.Horizontal.Fill(),
                height = SizeSchema.Behavior.Vertical.Fill()
            )
        )
    }
}















