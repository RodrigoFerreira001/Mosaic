package dev.catbit.mosaic.client.extensions

import androidx.compose.ui.graphics.StrokeCap
import dev.catbit.mosaic.core.data.schemas.tile.style.StrokeCapSchema

/** Converts the wire-format [StrokeCapSchema] into Compose's [StrokeCap], used by the progress indicators. */
fun StrokeCapSchema.toStrokeCap(): StrokeCap = when (this) {
    StrokeCapSchema.BUTT -> StrokeCap.Butt
    StrokeCapSchema.ROUND -> StrokeCap.Round
    StrokeCapSchema.SQUARE -> StrokeCap.Square
}
