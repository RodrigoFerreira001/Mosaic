package dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnTimePickerCloseEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnTimePickerOpenEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnTimeSelectedEventTrigger
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextFieldColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TimePickerColorsSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Renders a read-only text field that opens a Material 3 `TimePickerDialog` when tapped.
 * [kind] picks the field composable: [Kind.FILLED] → `TextField`, [Kind.OUTLINED] →
 * `OutlinedTextField`. The field always shows an `alarm` leading icon, displays [selectedTime]
 * (empty when `null`), forwards [enabled] and [supportingText], and switches to Material's error
 * styling when [state] is [State.ERROR]. Typing is impossible — the field is `readOnly` and its
 * `onValueChange` is a no-op.
 *
 * **Times are ISO strings.** [selectedTime] is an ISO time (`HH:mm`); the renderer converts it
 * to/from hour + minute for the Compose `TimePickerState`. The dialog is 24-hour and uses the vertical
 * layout unless [is24Hour] and [pickerLayoutType] say otherwise; when [selectedTime] is `null` or not a
 * time of the day it opens at `00:00`.
 *
 * [iconStyle] picks the glyph style variant — [Style.OUTLINED] (default), [Style.ROUNDED], or
 * [Style.SHARP] — for the field's leading `alarm` icon.
 *
 * **Anchor field:** [label] and [placeholder] are rendered only when non-null, [shape] replaces the
 * shape of the anchor field (`null` keeps the default shape of the [kind]) and [colors] overrides the
 * anchor colors — each color set replaces the matching color of the default colors
 * (`TextFieldDefaults.colors()` / `OutlinedTextFieldDefaults.colors()`), every one left `null` keeps that
 * default. These four have the same names and meaning as on `TextField`.
 *
 * **Dialog:** [dialogShape] and [dialogContainerColor] replace `TimePickerDialogDefaults.shape` and
 * `TimePickerDialogDefaults.containerColor` of the `TimePickerDialog`. [dialogTitle] is the text of its
 * title; `null` keeps the empty title the tile always had. [dialogDismissOnBackPress] and
 * [dialogDismissOnClickOutside] are the matching `DialogProperties` flags; each `null` is `true`, the
 * default of `DialogProperties`. The dialog keeps its platform-independent default width. The mode toggle
 * button of the dialog is not carried.
 *
 * **Picker:** [pickerColors] overrides the colors of the `TimePicker` — each color set replaces the matching
 * color of `TimePickerDefaults.colors()`, every one left `null` keeps that default. [pickerLayoutType]
 * picks [LayoutType.VERTICAL] or [LayoutType.HORIZONTAL]; `null` keeps [LayoutType.VERTICAL], which the tile
 * has always used (Compose's own default adapts to the screen).
 *
 * **State:** [is24Hour] set to `false` makes the picker a 12-hour clock with an AM and PM choice; `null`
 * keeps the 24-hour format the tile has always used (Compose's own default follows the locale). The
 * confirmed time is always the ISO `HH:mm` string, whatever the format shown.
 *
 * **Open state:** [expanded] drives the dialog. Pressing the field dispatches a local
 * `TimePickerTileEvents.OnTimePickerToggle` (holder flips [expanded]); confirming dispatches
 * `OnTimeConfirmed` (holder stores the time and closes); cancelling or dismissing dispatches
 * `OnTimePickerDismissRequest` (holder closes). All of this is handled client-side, without a
 * round trip to the server. The dialog's buttons are labelled with [confirmLabel] and
 * [cancelLabel].
 *
 * **Triggers dispatched:**
 * - `OnTimePickerOpenEventTrigger` — when the field is pressed while closed.
 * - `OnTimeSelectedEventTrigger` — when the confirm button is pressed; the ISO time string is
 *   passed as the event's incoming data.
 * - `OnTimePickerCloseEventTrigger` — when the field is pressed while open, when the dialog is
 *   dismissed, when cancel is pressed, and also right after a confirm.
 *
 * **Value production:** the holder exposes [selectedTime] under a caller-chosen key so
 * `GetData` / `EvaluateData` events can read this picker by its [id]. When no time is selected
 * it produces no entry at all.
 */
@Immutable
@Triggers(
    [
        OnTimePickerOpenEventTrigger::class,
        OnTimePickerCloseEventTrigger::class,
        OnTimeSelectedEventTrigger::class,
    ]
)
@Serializable
@SerialName("TimePicker")
data class TimePickerTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("expanded") val expanded: Boolean,
    @SerialName("selectedTime") val selectedTime: String?,
    @SerialName("enabled") val enabled: Boolean,
    @SerialName("kind") val kind: Kind,
    @SerialName("confirmLabel") val confirmLabel: String,
    @SerialName("cancelLabel") val cancelLabel: String,
    @SerialName("supportingText") val supportingText: String?,
    @SerialName("state") val state: State,
    @SerialName("iconStyle") val iconStyle: Style,
    @SerialName("label") val label: String? = null,
    @SerialName("placeholder") val placeholder: String? = null,
    @SerialName("shape") val shape: ShapeSchema? = null,
    @SerialName("colors") val colors: TextFieldColorsSchema? = null,
    @SerialName("dialogShape") val dialogShape: ShapeSchema? = null,
    @SerialName("dialogContainerColor") val dialogContainerColor: ColorSchema? = null,
    @SerialName("dialogTitle") val dialogTitle: String? = null,
    @SerialName("dialogDismissOnBackPress") val dialogDismissOnBackPress: Boolean? = null,
    @SerialName("dialogDismissOnClickOutside") val dialogDismissOnClickOutside: Boolean? = null,
    @SerialName("pickerColors") val pickerColors: TimePickerColorsSchema? = null,
    @SerialName("pickerLayoutType") val pickerLayoutType: LayoutType? = null,
    @SerialName("is24Hour") val is24Hour: Boolean? = null
) : TileSchema {

    enum class Kind {
        FILLED, OUTLINED
    }

    enum class State {
        NORMAL, ERROR
    }

    enum class Style {
        OUTLINED, ROUNDED, SHARP
    }

    enum class LayoutType {
        VERTICAL, HORIZONTAL
    }
}
