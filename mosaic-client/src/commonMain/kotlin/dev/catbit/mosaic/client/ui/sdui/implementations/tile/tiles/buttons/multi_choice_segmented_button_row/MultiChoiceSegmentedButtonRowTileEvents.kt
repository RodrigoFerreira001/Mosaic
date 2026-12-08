package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.multi_choice_segmented_button_row

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent

sealed interface MultiChoiceSegmentedButtonRowTileEvents : TileEvent {
    data class OnSegmentCheckChanged(val itemId: String, val isChecked: Boolean) : MultiChoiceSegmentedButtonRowTileEvents
}
