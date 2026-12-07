package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * What to draw in place of an image, the Compose `Painter` the placeholder, error and fallback of an
 * `AsyncImage` take.
 *
 * **Variants:**
 * - [Resource] — a drawable of the client application, looked up by [Resource.resourceName] in the client's
 *   `DrawableResourcesHolder`, the same lookup the `Image` tile does. A name the client does not know draws
 *   nothing and does not fail.
 * - [Color] — a solid [Color.color] filling the image area, the Compose `ColorPainter`.
 *
 * **DSL helpers (mosaic-server):**
 * ```kotlin
 * resourcePainter("avatar_placeholder")
 * colorPainter(color(themeColorSurfaceVariant()))
 * ```
 */
@Immutable
@Serializable
sealed interface PainterSchema {

    @Serializable
    @SerialName("resource")
    data class Resource(
        @SerialName("resourceName") val resourceName: String
    ) : PainterSchema

    @Serializable
    @SerialName("color")
    data class Color(
        @SerialName("color") val color: ColorSchema
    ) : PainterSchema
}
