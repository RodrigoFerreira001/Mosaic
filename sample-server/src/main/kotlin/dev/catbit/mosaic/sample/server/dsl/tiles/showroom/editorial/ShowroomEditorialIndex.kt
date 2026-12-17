package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial

fun tilesEditorial(): Map<String, ShowroomEditorial> = buttonsEditorial() + textEditorial() + buttonControlsEditorial() + chipsAndInputsEditorial() + chipsEditorial() + selectionControlsEditorial() + inputControlsEditorial() + progressEditorial() + listsEditorial() + overlaysEditorial() + navigationEditorial() + barsAndImagesEditorial() + containersEditorial() + collectionsEditorial() + nestedGraphEditorial() + animationTilesEditorial()

fun eventsEditorial(): Map<String, ShowroomEditorial> = tileManagementEventsEditorial() + tilesEditingEventsEditorial() + tilesInspectionEventsEditorial() + dataMailerEventsEditorial() + getDataEventsEditorial() + dataWriteEventsEditorial() + dataTransformEventsEditorial() + orchestrationEventsEditorial() + snackbarEventsEditorial() + dialogEventsEditorial() + sheetEventsEditorial() + drawerEventsEditorial() + dataEventsEditorial() + navigationEventsEditorial() + networkingRequestEventsEditorial() + networkingTransferEventsEditorial() + fileSystemEventsEditorial() + imageEventsEditorial() + menuPopupEventsEditorial() + pullToRefreshEventsEditorial() + screenEventsEditorial() + scrollEventsEditorial() + securitySystemEventsEditorial() + themeEventsEditorial() + timeEventsEditorial() + animationEventsEditorial()

private fun buttonsEditorial() = mapOf(
    "Button" to buttonEditorial(),
)
