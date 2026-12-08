package dev.catbit.mosaic.core.data.schemas.tile.style

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Where the icon of an expressive navigation item sits relative to its label, mirroring Compose's
 * `NavigationItemIconPosition`: [TOP] stacks the icon above the label and [START] puts it before the label.
 */
@Serializable
enum class NavigationItemIconPositionSchema {
    @SerialName("top") TOP,
    @SerialName("start") START
}
