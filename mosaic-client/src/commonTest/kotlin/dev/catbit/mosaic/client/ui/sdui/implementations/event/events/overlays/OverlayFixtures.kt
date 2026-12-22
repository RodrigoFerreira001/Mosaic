package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.overlays

import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.bottom_sheet.DisplayBottomSheetEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.dialog.DisplayDialogEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.modal_bottom_sheet.DisplayModalBottomSheetEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.persistentListOf

/** Overlays with no listener, for tests about another kind of overlay. */
object OverlayFixtures {

    fun dialog(id: String) = DisplayDialogEventSchema(
        "dialog_$id", EventTriggers.onClick(), null, id, persistentListOf(checkbox("dialog_$id")), true, true
    )

    fun bottomSheet(id: String) = DisplayBottomSheetEventSchema(
        "sheet_$id", EventTriggers.onClick(), null, id, persistentListOf(checkbox("sheet_$id")), true, false, false
    )

    fun modalBottomSheet(id: String) = DisplayModalBottomSheetEventSchema(
        "modal_$id", EventTriggers.onClick(), null, id, persistentListOf(checkbox("modal_$id")), true, false, false
    )
}
