package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Appearance of the snackbar a `DisplaySnackbar` event shows. A property left `null` keeps the Material 3 default
 * (`SnackbarDefaults`): [containerColor], [contentColor] (the message), [actionContentColor] (the text of the action
 * button) and [shape]. [dismissActionContentColor] is the color of Material's close button, which the snackbar of
 * `DisplaySnackbar` does not have, so it changes nothing on screen.
 */
@Immutable
@Serializable
data class SnackbarAppearanceSchema(
    @SerialName("containerColor") val containerColor: ColorSchema? = null,
    @SerialName("contentColor") val contentColor: ColorSchema? = null,
    @SerialName("actionContentColor") val actionContentColor: ColorSchema? = null,
    @SerialName("dismissActionContentColor") val dismissActionContentColor: ColorSchema? = null,
    @SerialName("shape") val shape: ShapeSchema? = null
)
