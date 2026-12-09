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
 * 4. [aspectRatio] — the tile's proportion, resolved after [size]
 * 5. [align] and [matchParentSize] — how the tile sits in its parent (see below)
 * 6. [zIndex] — drawing order among the siblings
 * 7. [alpha], [rotate], [scale] and [translate] — one graphics layer around the tile's box (see below)
 * 8. [blur] — blurs everything that follows, so the shadow, clip, background, border and content of the tile
 * 9. [shadow] — drawn before the clip and the background, so they stay inside its shape
 * 10. [clip] — shape clip applied before background, so the background respects the shape
 * 11. [background] — fill: solid color or gradient, with an optional alpha
 * 12. onClick (injected by tile, not part of this schema) — with the hand pointer on platforms that have a pointer
 * 13. [border] — drawn over the background, after clip
 * 14. [padding] — inner spacing between the border and content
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
 * **Effects:** [alpha], [rotate], [scale] and [translate] mirror `Modifier.alpha`, `Modifier.rotate`,
 * `Modifier.scale` and `graphicsLayer.translationX/Y`, and all four apply around the center of the tile's own box,
 * after its margin and size, so the margin never moves and a click lands where the tile is drawn. None changes the
 * space the tile takes in its parent. [alpha] fades the whole tile and its children; it is separate from the `alpha`
 * of a [BackgroundSchema], which only fades the fill, and when both are set the two multiply. [shadow] mirrors
 * `Modifier.shadow` (see [ShadowSchema]); [aspectRatio] mirrors `Modifier.aspectRatio` (see [AspectRatioSchema]) and
 * [zIndex] mirrors `Modifier.zIndex`: a higher value is drawn over a lower one among the children of the same parent,
 * with no effect on layout. [blur] mirrors `Modifier.blur` (see [BlurSchema]): a surface blur of the tile's own content,
 * uniform or progressive, not a blur of what is behind it. An unset field changes nothing.
 *
 * **Notes:**
 * - [size] is the only mandatory field; all others are optional.
 * - `StyleSchema.default()` fills both width and height.
 * - The order of `clip` before `background` means the background is already clipped —
 *   no need to set both `clip` and a rounded `border.radius` to get rounded corners;
 *   `clip` alone is sufficient for a rounded background.
 * - `background` supports solid colors and linear/horizontal/vertical/radial/sweep gradients
 *   (see [BackgroundSchema]).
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
    @SerialName("matchParentSize") val matchParentSize: Boolean? = null,
    @SerialName("alpha") val alpha: Float? = null,
    @SerialName("rotate") val rotate: Float? = null,
    @SerialName("scale") val scale: ScaleSchema? = null,
    @SerialName("translate") val translate: TranslateSchema? = null,
    @SerialName("shadow") val shadow: ShadowSchema? = null,
    @SerialName("aspectRatio") val aspectRatio: AspectRatioSchema? = null,
    @SerialName("zIndex") val zIndex: Float? = null,
    @SerialName("blur") val blur: BlurSchema? = null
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















