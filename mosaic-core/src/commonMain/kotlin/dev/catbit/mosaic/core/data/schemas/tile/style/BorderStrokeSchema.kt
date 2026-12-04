package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * The border a Material 3 component draws around its own container, mirroring Compose's
 * `BorderStroke`: a [thickness] in dp and a [color], and nothing else. It is the schema of every component
 * parameter that Compose types as `BorderStroke` (for example `Button.border`).
 *
 * The border is drawn by the component along the component's own shape, so this schema has no shape and no
 * radius: to change the corners, change the component's shape. A negative [thickness] resolves as `0`.
 *
 * It is not [BorderSchema]. `style.border` takes a [BorderSchema], is applied as a modifier around the whole
 * tile box and gets its corners from its own `radius`; a component border follows the shape of the component
 * and is what `OutlinedButton` uses for its default outline.
 *
 * - [color] — border color (any [ColorSchema] variant).
 * - [thickness] — border width in dp.
 *
 * **DSL helper (mosaic-server):**
 * ```kotlin
 * borderStroke(color = color(themeColorOutline()), thickness = 1)
 * ```
 */
@Immutable
@Serializable
data class BorderStrokeSchema(
    @SerialName("color") val color: ColorSchema,
    @SerialName("thickness") val thickness: Int
)
