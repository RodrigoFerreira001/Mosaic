package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.overlays.bottom_sheet.display

import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventRunner
import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventRunningScope
import dev.catbit.mosaic.client.ui.sdui.foundation.events.OverlayDisplayCallbackHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.events.OverlayKey
import dev.catbit.mosaic.client.ui.sdui.foundation.events.OverlayKind
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.bottom_sheet.DisplayBottomSheetEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers

object DisplayBottomSheetEventRunner : EventRunner<DisplayBottomSheetEventSchema> {
    override suspend fun EventRunningScope.runEvent(event: DisplayBottomSheetEventSchema) {
        with(event) {
            get<OverlayDisplayCallbackHolder>().register(OverlayKey(OverlayKind.BOTTOM_SHEET, bottomSheetId)) {
                onTrigger(EventTriggers.onDisplay())
            }
            tilesOverlaysEditor.addBottomSheet(
                id = bottomSheetId,
                isCancellable = isCancellable,
                fill = fill,
                allowsPartialExpansion = allowsPartialExpansion,
                tileSchemas = tiles,
                appearance = appearance
            )
                .onSuccess {
                    onTrigger(EventTriggers.onSuccess())
                }
                .onFailure {
                    get<OverlayDisplayCallbackHolder>().cancel(OverlayKey(OverlayKind.BOTTOM_SHEET, bottomSheetId))
                    onTrigger(
                        eventTrigger = EventTriggers.onFailure(),
                        data = it
                    )
                }
        }
    }
}
