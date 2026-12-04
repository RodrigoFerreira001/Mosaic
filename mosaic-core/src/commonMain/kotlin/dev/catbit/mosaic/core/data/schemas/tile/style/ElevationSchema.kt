package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * A single elevation amount, used by the per-component elevation schemas
 * ([ButtonElevationSchema], [ChipElevationSchema], [SelectableChipElevationSchema],
 * [CardElevationSchema], [FloatingActionButtonElevationSchema]).
 *
 * **Variants:**
 * - [Dp] — an explicit amount in dp. A negative value resolves as `0`.
 * - [Level] — a Material 3 elevation level, which resolves to the amount the Material 3
 *   specification gives it: `LEVEL_0` = 0dp, `LEVEL_1` = 1dp, `LEVEL_2` = 3dp, `LEVEL_3` = 6dp,
 *   `LEVEL_4` = 8dp, `LEVEL_5` = 12dp.
 *
 * "No elevation" is `Dp(0)` or `Level(LEVEL_0)`.
 *
 * **DSL helpers (mosaic-server):**
 * ```kotlin
 * elevation(2)                       // Dp variant
 * elevation(elevationLevel1())       // Level variant
 * ```
 */
@Immutable
@Serializable
sealed interface ElevationSchema {

    @Serializable
    @SerialName("dp")
    data class Dp(
        @SerialName("value") val value: Int
    ) : ElevationSchema

    @Serializable
    @SerialName("level")
    data class Level(
        @SerialName("value") val value: Value
    ) : ElevationSchema {

        enum class Value {
            LEVEL_0,
            LEVEL_1,
            LEVEL_2,
            LEVEL_3,
            LEVEL_4,
            LEVEL_5
        }
    }
}
