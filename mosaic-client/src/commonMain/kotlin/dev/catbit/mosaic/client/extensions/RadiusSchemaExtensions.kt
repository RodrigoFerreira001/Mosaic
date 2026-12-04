package dev.catbit.mosaic.client.extensions

import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema

/** Converts a [RadiusSchema] into a Compose [RoundedCornerShape] — used for `style.border`'s own
 * corner radius, and (via [ShapeSchema.toShape]) for `style.clip`'s `RoundedCornerRectangle`
 * variant. A negative radius resolves as `0`. */
fun RadiusSchema.toShape() = RoundedCornerShape(
    topStart = topStart.coerceAtLeast(0).dp,
    topEnd = topEnd.coerceAtLeast(0).dp,
    bottomStart = bottomStart.coerceAtLeast(0).dp,
    bottomEnd = bottomEnd.coerceAtLeast(0).dp
)

/** Converts a [RadiusSchema] into a Compose [CutCornerShape], reading each value as the size of the
 * cut on that corner — used by `ShapeSchema.CutCornerRectangle`. A negative size resolves as `0`. */
fun RadiusSchema.toCutCornerShape() = CutCornerShape(
    topStart = topStart.coerceAtLeast(0).dp,
    topEnd = topEnd.coerceAtLeast(0).dp,
    bottomStart = bottomStart.coerceAtLeast(0).dp,
    bottomEnd = bottomEnd.coerceAtLeast(0).dp
)
