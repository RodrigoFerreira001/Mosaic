package dev.catbit.mosaic.client.extensions

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.painter.Painter
import dev.catbit.mosaic.client.ui.sdui.foundation.resources.DrawableResourcesHolder
import dev.catbit.mosaic.core.data.schemas.tile.style.PainterSchema
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject

/**
 * Converts this [PainterSchema] into a Compose [Painter]: [PainterSchema.Resource] looks the name up in
 * [drawables] (the client's `DrawableResourcesHolder`, as the `Image` tile does) and is `null` when nothing is
 * registered under it, and [PainterSchema.Color] is a `ColorPainter` of the resolved color.
 */
@Composable
fun PainterSchema.toPainter(drawables: DrawableResourcesHolder = koinInject()): Painter? = when (this) {
    is PainterSchema.Resource -> drawables[resourceName]?.let { painterResource(it) }
    is PainterSchema.Color -> ColorPainter(color.toComposeColor())
}
