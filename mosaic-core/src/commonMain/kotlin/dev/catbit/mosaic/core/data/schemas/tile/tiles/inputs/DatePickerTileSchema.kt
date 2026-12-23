package dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnDatePickerCloseEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnDatePickerOpenEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnDateSelectedEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.DatePickerColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextFieldColorsSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Renders a read-only text field that opens a Material 3 `DatePickerDialog` when tapped.
 * [kind] picks the field composable: [Kind.FILLED] → `TextField`, [Kind.OUTLINED] →
 * `OutlinedTextField`. The field always shows a `calendar_month` leading icon, displays
 * [selectedDate] (empty when `null`), forwards [enabled] and [supportingText], and switches to
 * Material's error styling when [state] is [State.ERROR]. Typing is impossible — the field is
 * `readOnly` and its `onValueChange` is a no-op.
 *
 * **Dates are ISO strings.** [selectedDate] is an ISO date (`yyyy-MM-dd`); the renderer converts
 * it to/from epoch millis for the Compose `DatePickerState`.
 *
 * [iconStyle] picks the glyph style variant — [Style.OUTLINED] (default), [Style.ROUNDED], or
 * [Style.SHARP] — for the field's leading `calendar_month` icon.
 *
 * **Open state:** [expanded] drives the dialog. Pressing the field dispatches a local
 * `DatePickerTileEvents.OnDatePickerToggle` (holder flips [expanded]); confirming dispatches
 * `OnDateConfirmed` (holder stores the date and closes); cancelling or dismissing dispatches
 * `OnDatePickerDismissRequest` (holder closes). All of this is handled client-side, without a
 * round trip to the server. The dialog's buttons are labelled with [confirmLabel] and
 * [cancelLabel], and the confirm button stays disabled until a date is picked, so confirming
 * always yields a date.
 *
 * **Anchor field:** [label] and [placeholder] are rendered only when non-null, [shape] replaces the
 * shape of the anchor field (`null` keeps the default shape of the [kind]) and [colors] overrides the
 * anchor colors — each color set replaces the matching color of the default colors
 * (`TextFieldDefaults.colors()` / `OutlinedTextFieldDefaults.colors()`), every one left `null` keeps that
 * default. These four have the same names and meaning as on `TextField`.
 *
 * **Dialog:** [dialogShape] and [dialogTonalElevation] replace `DatePickerDefaults.shape` and
 * `DatePickerDefaults.TonalElevation` of the `DatePickerDialog`. [dialogDismissOnBackPress] and
 * [dialogDismissOnClickOutside] are the matching `DialogProperties` flags; each `null` is `true`, the
 * default of `DialogProperties`. The dialog keeps its platform-independent default width.
 *
 * **Picker:** [pickerColors] overrides the colors of the picker and of the dialog around it (both take the
 * same Compose `DatePickerColors`): each color set replaces the matching color of `DatePickerDefaults.colors()`,
 * every one left `null` keeps that default. [pickerTitle] and [pickerHeadline] replace the default title and
 * headline texts (`null` keeps the default of the current [DisplayMode]) and [pickerShowModeToggle] set to
 * `false` hides the button that switches between the calendar and the text input; `null` is `true`.
 *
 * **State:** [yearRange] limits the years that can be chosen (`null` keeps `DatePickerDefaults.YearRange`,
 * 1900 to 2100, and so does a range whose end is before its start) and [displayMode] picks the mode the opened picker starts in (`null` keeps [DisplayMode.PICKER],
 * the calendar). The Compose `selectableDates` predicate is not carried: it is a function and cannot be
 * serialized.
 *
 * **Triggers dispatched:**
 * - `OnDatePickerOpenEventTrigger` — when the field is pressed while closed.
 * - `OnDateSelectedEventTrigger` — when the confirm button is pressed; the ISO date string is
 *   passed as the event's incoming data.
 * - `OnDatePickerCloseEventTrigger` — when the field is pressed while open, when the dialog is
 *   dismissed, when cancel is pressed, and also right after a confirm.
 *
 * **Value production:** the holder exposes [selectedDate] under a caller-chosen key so
 * `GetData` / `EvaluateData` events can read this picker by its [id]. When no date is selected
 * it produces no entry at all.
 */
@Immutable
@Triggers(
    [
        OnDatePickerOpenEventTrigger::class,
        OnDatePickerCloseEventTrigger::class,
        OnDateSelectedEventTrigger::class,
    ]
)
@Serializable
@SerialName("DatePicker")
data class DatePickerTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("expanded") val expanded: Boolean,
    @SerialName("selectedDate") val selectedDate: String?,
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
    @SerialName("dialogTonalElevation") val dialogTonalElevation: ElevationSchema? = null,
    @SerialName("dialogDismissOnBackPress") val dialogDismissOnBackPress: Boolean? = null,
    @SerialName("dialogDismissOnClickOutside") val dialogDismissOnClickOutside: Boolean? = null,
    @SerialName("pickerColors") val pickerColors: DatePickerColorsSchema? = null,
    @SerialName("pickerTitle") val pickerTitle: String? = null,
    @SerialName("pickerHeadline") val pickerHeadline: String? = null,
    @SerialName("pickerShowModeToggle") val pickerShowModeToggle: Boolean? = null,
    @SerialName("yearRange") val yearRange: YearRange? = null,
    @SerialName("displayMode") val displayMode: DisplayMode? = null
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

    @Serializable
    data class YearRange(
        @SerialName("start") val start: Int,
        @SerialName("end") val end: Int
    )

    enum class DisplayMode {
        PICKER, INPUT
    }
}
