package dev.catbit.mosaic.core.data.schemas.tile.tiles.image

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnLongPressEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnAsyncImageLoadFailureEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnAsyncImageLoadStartEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnAsyncImageLoadSuccessEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ColorFilterSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FilterQualitySchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PainterSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList

/**
 * Renders a Coil `AsyncImage` that loads its content from [model], which can be a remote
 * [Model.Url], raw [Model.ArrayOfBytes], or a [Model.Base64] string (decoded on the client
 * before being handed to Coil). [contentScale] maps onto the Compose `ContentScale` of the same
 * name, and [contentDescription], [alpha], [clipToBounds] and [alignment] are forwarded as-is.
 *
 * **Appearance:** [colorFilter] tints or recolors the pixels the image draws; `null` draws the image
 * unchanged. [filterQuality] is the resampling quality when the image is drawn at another size; `null` keeps
 * the Coil default, [FilterQualitySchema.LOW].
 *
 * **Painters:** [placeholder] is drawn while the image loads, [error] when loading fails and [fallback] when
 * the [model] is empty (a blank URL, no bytes or a blank base64 string, which the client hands to Coil as no
 * data). An absent [fallback] uses [error], as Coil does; an absent [placeholder] or [error]
 * draws nothing in its place. A [PainterSchema.Resource] naming a drawable the client does not have draws
 * nothing and does not fail. A painter that changes while it is shown, by an update or because the browser had
 * not loaded the drawable yet, is drawn again without another load. The load triggers below still fire whatever
 * the painters.
 *
 * A [Model.Base64] that is not valid base64 (a `data:` prefix or a line break included) is a load that fails:
 * [error] is drawn and `OnAsyncImageLoadFailure` fires.
 *
 * **Triggers dispatched:**
 * - `OnAsyncImageLoadStartEventTrigger` — when Coil enters its loading state.
 * - `OnAsyncImageLoadSuccessEventTrigger` — when the image has been decoded and drawn.
 * - `OnAsyncImageLoadFailureEventTrigger` — when the load fails.
 * - `OnClickEventTrigger` — when tapped, only if an event for it is declared.
 * - `OnLongPressEventTrigger` — when long pressed, only if an event for it is declared.
 *
 * The load triggers fire on every load state change, including reloads after the [model] changes, so they
 * may fire more than once over the tile's lifetime.
 *
 * **Interaction:** the tile becomes tappable when it declares an event for the matching trigger — `OnClick`
 * on a tap, `OnLongPress` on a long press — and only then, so a tile with neither renders exactly as it always
 * did, with no click target. Set a content description when a tile is made tappable, so a screen reader can name it.
 *
 * **Notes:** the tile fires no display trigger.
 */
@Immutable
@Triggers(
    [
        OnAsyncImageLoadStartEventTrigger::class,
        OnAsyncImageLoadSuccessEventTrigger::class,
        OnAsyncImageLoadFailureEventTrigger::class,
        OnClickEventTrigger::class,
        OnLongPressEventTrigger::class,
    ]
)
@Serializable
@SerialName("AsyncImage")
data class AsyncImageTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("model") val model: Model,
    @SerialName("contentDescription") val contentDescription: String?,
    @SerialName("contentScale") val contentScale: ContentScale,
    @SerialName("alpha") val alpha: Float,
    @SerialName("clipToBounds") val clipToBounds: Boolean,
    @SerialName("alignment") val alignment: AlignmentSchema.TwoDimensional,
    @SerialName("colorFilter") val colorFilter: ColorFilterSchema? = null,
    @SerialName("filterQuality") val filterQuality: FilterQualitySchema? = null,
    @SerialName("placeholder") val placeholder: PainterSchema? = null,
    @SerialName("error") val error: PainterSchema? = null,
    @SerialName("fallback") val fallback: PainterSchema? = null
) : TileSchema {

    enum class ContentScale {
        CROP,
        FIT,
        FILL_HEIGHT,
        FILL_WIDTH,
        INSIDE,
        FILL_BOUNDS,
    }

    @Serializable
    sealed interface Model {
        @Serializable
        @SerialName("Url")
        data class Url(@SerialName("url") val url: String) : Model

        @Serializable
        @SerialName("ArrayOfBytes")
        data class ArrayOfBytes(@SerialName("byteArray") val byteArray: ByteArray) : Model {
            override fun equals(other: Any?): Boolean =
                this === other || (other is ArrayOfBytes && byteArray.contentEquals(other.byteArray))

            override fun hashCode(): Int = byteArray.contentHashCode()
        }

        @Serializable
        @SerialName("Base64")
        data class Base64(@SerialName("base64") val base64: String) : Model
    }
}

