package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.data.EvaluateData
import dev.catbit.mosaic.server.builder.event.builders.data.incomingData
import dev.catbit.mosaic.server.builder.event.builders.data.isEqualsTo
import dev.catbit.mosaic.server.builder.event.builders.data.isNotBlank
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.event.builders.time.StartCountdownTimer
import dev.catbit.mosaic.server.builder.event.builders.time.seconds
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.event.builders.tiles.mappedIncomingTileUpdateData

internal fun EventSchemaBuilderScope.setText(trigger: EventTrigger, tileId: String, text: String) {
    UpdateTiles(
        trigger = trigger,
        updates = {
            update(tileId = tileId, updateData = inlineTileUpdateData("text" to text))
        }
    )
}

internal fun EventSchemaBuilderScope.toast(trigger: EventTrigger, message: String) {
    DisplaySnackbar(trigger = trigger, message = message)
}

internal fun EventSchemaBuilderScope.setTextFromIncoming(trigger: EventTrigger, tileId: String, template: String) {
    UpdateTiles(
        trigger = trigger,
        updates = {
            update(tileId = tileId, updateData = mappedIncomingTileUpdateData("text" to template))
        }
    )
}

internal fun EventSchemaBuilderScope.setTileField(trigger: EventTrigger, tileId: String, field: String, value: Any) {
    UpdateTiles(
        trigger = trigger,
        updates = {
            update(tileId = tileId, updateData = inlineTileUpdateData(field to value))
        }
    )
}

internal class FieldUpdate(val tileId: String, val field: String, val value: Any)

internal fun EventSchemaBuilderScope.patch(
    trigger: EventTrigger,
    vararg changes: FieldUpdate,
    events: EventSchemaBuilderScope.() -> Unit = {},
) {
    UpdateTiles(
        trigger = trigger,
        events = events,
        updates = {
            changes.forEach { change ->
                update(tileId = change.tileId, updateData = inlineTileUpdateData(change.field to change.value))
            }
        }
    )
}

internal fun EventSchemaBuilderScope.afterSeconds(
    trigger: EventTrigger,
    seconds: Int,
    events: EventSchemaBuilderScope.() -> Unit,
) {
    StartCountdownTimer(
        trigger = trigger,
        timerData = seconds(initial = seconds, step = 1),
        events = events
    )
}

internal fun EventSchemaBuilderScope.mirrorText(
    trigger: EventTrigger,
    tileId: String,
    template: String,
    whenBlank: String,
) {
    EvaluateData(
        trigger = trigger,
        expression = incomingData().isNotBlank(),
        events = {
            UpdateTiles(
                trigger = EventTriggers.onSuccess(),
                updates = { update(tileId = tileId, updateData = mappedIncomingTileUpdateData("text" to template)) }
            )
            UpdateTiles(
                trigger = EventTriggers.onFailure(),
                updates = { update(tileId = tileId, updateData = inlineTileUpdateData("text" to whenBlank)) }
            )
        }
    )
}

internal fun shown(tileId: String) = FieldUpdate(tileId, "visibility", "VISIBLE")

internal fun hidden(tileId: String) = FieldUpdate(tileId, "visibility", "GONE")

internal fun EventSchemaBuilderScope.whenIncomingIs(
    trigger: EventTrigger,
    value: String,
    events: EventSchemaBuilderScope.() -> Unit,
) {
    EvaluateData(
        trigger = trigger,
        expression = incomingData().isEqualsTo(value),
        events = events
    )
}
