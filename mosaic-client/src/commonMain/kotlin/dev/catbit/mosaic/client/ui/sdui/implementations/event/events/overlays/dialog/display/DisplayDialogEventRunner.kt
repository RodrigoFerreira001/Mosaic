package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.overlays.dialog.display

import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventRunner
import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventRunningScope
import dev.catbit.mosaic.client.ui.sdui.foundation.events.OverlayDisplayCallbackHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.events.OverlayKey
import dev.catbit.mosaic.client.ui.sdui.foundation.events.OverlayKind
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.dialog.DisplayDialogEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers

object DisplayDialogEventRunner : EventRunner<DisplayDialogEventSchema> {
    override suspend fun EventRunningScope.runEvent(event: DisplayDialogEventSchema) {
        with(event) {
            get<OverlayDisplayCallbackHolder>().register(OverlayKey(OverlayKind.DIALOG, dialogId)) {
                onTrigger(EventTriggers.onDisplay())
            }
            tilesOverlaysEditor.addDialog(
                id = dialogId,
                isCancellable = isCancellable,
                usePlatformDefaultWidth = usePlatformDefaultWidth,
                tileSchemas = tiles,
                appearance = appearance
            )
                .onSuccess {
                    onTrigger(EventTriggers.onSuccess())
                }
                .onFailure {
                    get<OverlayDisplayCallbackHolder>().cancel(OverlayKey(OverlayKind.DIALOG, dialogId))
                    onTrigger(
                        eventTrigger = EventTriggers.onFailure(),
                        data = it
                    )
                }
        }
    }
}