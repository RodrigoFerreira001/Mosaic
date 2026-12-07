package dev.catbit.mosaic.client.ui.modifiers

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.catbit.mosaic.client.extensions.toAlignment
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalBoxScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalColumnScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalRowScope
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema

/**
 * Applies [StyleSchema.align] and [StyleSchema.matchParentSize], the Compose `Modifier.align` and
 * `BoxScope.matchParentSize`, which exist only inside the scope of the tile's direct parent.
 *
 * The alignment kind picks the scope: [AlignmentSchema.TwoDimensional] reads `LocalBoxScope`,
 * [AlignmentSchema.Horizontal] `LocalColumnScope` and [AlignmentSchema.Vertical] `LocalRowScope`.
 * When that scope is not provided by the parent, nothing is applied and nothing fails, like a `Weight`
 * outside a `Row` or `Column`. `matchParentSize` reads `LocalBoxScope` only.
 */
@Composable
fun Modifier.position(style: StyleSchema): Modifier {
    val boxScope = LocalBoxScope.current
    val columnScope = LocalColumnScope.current
    val rowScope = LocalRowScope.current

    val aligned = when (val align = style.align) {
        is AlignmentSchema.TwoDimensional -> boxScope?.let { with(it) { Modifier.align(align.toAlignment()) } }
        is AlignmentSchema.Horizontal -> columnScope?.let { with(it) { Modifier.align(align.toAlignment()) } }
        is AlignmentSchema.Vertical -> rowScope?.let { with(it) { Modifier.align(align.toAlignment()) } }
        null -> null
    }
    val matching = if (style.matchParentSize == true) boxScope?.let { with(it) { Modifier.matchParentSize() } } else null

    return this.then(aligned ?: Modifier).then(matching ?: Modifier)
}
