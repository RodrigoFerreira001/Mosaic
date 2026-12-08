package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.single_choice_segmented_button_row

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent

sealed interface SingleChoiceSegmentedButtonRowTileEvents : TileEvent {
    data class OnSegmentSelected(val itemId: String) : SingleChoiceSegmentedButtonRowTileEvents
}
