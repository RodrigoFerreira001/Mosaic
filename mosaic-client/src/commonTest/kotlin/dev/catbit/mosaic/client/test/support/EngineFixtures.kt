package dev.catbit.mosaic.client.test.support

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.AddTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.ColumnTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.CheckboxTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.RadioButtonTileSchema
import kotlinx.collections.immutable.toPersistentList

/** A column [id] holding [tiles], with [events]. */
fun column(id: String, vararg tiles: TileSchema, events: List<EventSchema>? = null) = ColumnTileSchema(
    id = id,
    tiles = tiles.toList().toPersistentList(),
    events = events?.toPersistentList(),
    style = wrapStyle,
    searchableTerms = null,
    filterChildrenByTerm = null,
    visibility = TileSchema.Visibility.VISIBLE,
    arrangement = ArrangementSchema.Vertical.Top,
    alignment = AlignmentSchema.Horizontal.Start
)

/** An enabled checkbox [id], [checked] or not, with [events]. */
fun checkbox(id: String, checked: Boolean = false, events: List<EventSchema>? = null) = CheckboxTileSchema(
    id = id,
    events = events?.toPersistentList(),
    style = wrapStyle,
    searchableTerms = null,
    visibility = TileSchema.Visibility.VISIBLE,
    checked = checked,
    enabled = true
)

/** An enabled radio button [id] of [group], [selected] or not. */
fun radio(id: String, group: String, selected: Boolean = false) = RadioButtonTileSchema(
    id = id,
    events = null,
    style = wrapStyle,
    searchableTerms = null,
    visibility = TileSchema.Visibility.VISIBLE,
    selected = selected,
    enabled = true,
    groupId = group
)

/** A `TriggerEvent` [id] on [trigger] that fires the event [target]. */
fun triggerEvent(id: String, target: String, trigger: EventTrigger = EventTriggers.onClick()) =
    TriggerEventEventSchema(id = id, trigger = trigger, events = null, eventId = target)

/** An `AddTiles` [id] on [trigger] that appends [tiles] to [group]. */
fun addTilesEvent(id: String, group: String, vararg tiles: TileSchema, trigger: EventTrigger = EventTriggers.onClick()) =
    AddTilesEventSchema(
        id = id,
        trigger = trigger,
        events = null,
        groupingTileId = group,
        tiles = tiles.toList().toPersistentList(),
        position = AddTilesEventSchema.InsertionPosition.End
    )
